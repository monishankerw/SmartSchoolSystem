package com.school.security;

import org.springframework.security.web.context.SecurityContextHolderFilter;
import com.school.tenancy.SchoolScopeFilter;
import com.school.tenancy.SchoolDirectory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import jakarta.servlet.DispatcherType;

/**
 * Two filter chains:
 * <ul>
 *   <li>{@code /api/**}: REST API. External clients use JWT bearer tokens (stateless, no CSRF). The JSP pages call
 *   the same API with the user's existing session cookie, and then a CSRF token is required
 *   ({@link SessionCookieCsrfMatcher}). The API never creates sessions.</li>
 *   <li>everything else: the JSP web application with session-based form login and CSRF protection.</li>
 * </ul>
 * URL-level authorization. Fine-grained rules are also enforced with {@code @PreAuthorize} on controllers
 * and with ownership checks in the portal service (parents only see their own children).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] STAFF = {"ADMIN", "PRINCIPAL", "TEACHER", "ACCOUNTANT", "LIBRARIAN"};

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http, JwtUserAuthenticationConverter jwtConverter,
                                                      ApiAuthenticationEntryPoint apiErrors,
                                                      SchoolDirectory schools) throws Exception {
        http
            // The pages' own sign-in needs a session, so the chain below handles it.
            .securityMatchers(m -> m.requestMatchers(new AndRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher("/api/**"),
                    new NegatedRequestMatcher(ApiSignIn::matches))))
            .addFilterAfter(new SchoolScopeFilter(schools), SecurityContextHolderFilter.class)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register", "/api/auth/refresh",
                        "/api/auth/setup", "/api/auth/setup/owner",
                        "/api/auth/setup/verify", "/api/auth/setup/owner/verify", "/api/auth/forgot-password", "/api/auth/reset-password",
                        "/api/registration-requests").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/branding").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/vendor/licenses").permitAll()   // checked by vendor token
                .anyRequest().authenticated())
            // Browser pages call the API with their session cookie (CSRF token required); JWT clients send a bearer
            // token (no CSRF). The API never creates a session itself.
            .csrf(csrf -> csrf.requireCsrfProtectionMatcher(new SessionCookieCsrfMatcher("JSESSIONID")))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.NEVER))
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter))
                .authenticationEntryPoint(apiErrors)
                .accessDeniedHandler(apiErrors))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(apiErrors).accessDeniedHandler(apiErrors))
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'")));
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http, LoginSuccessHandler successHandler,
                                                   SchoolDirectory schools) throws Exception {
        http
            .addFilterAfter(new SchoolScopeFilter(schools), SecurityContextHolderFilter.class)
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR, DispatcherType.INCLUDE).permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico", "/login", "/register", "/register/request", "/setup", "/setup/owner",
                        "/setup/verify", "/setup/resend", "/setup/owner/verify", "/setup/owner/resend", "/forgot-password", "/reset-password", "/error", "/media/**",
                        "/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/logout", "/guide/getting-started.pdf",
                        "/guide/about.pdf").permitAll()
                .requestMatchers("/owner/**").hasRole("OWNER")
                .requestMatchers("/portal/**").hasAnyRole("STUDENT", "PARENT")
                .requestMatchers("/admin/**", "/users/**", "/settings/**", "/audit/**", "/email/**", "/subscription/**").hasRole("ADMIN")
                .requestMatchers("/fees/**").hasAnyRole("ADMIN", "PRINCIPAL", "ACCOUNTANT")
                .requestMatchers("/salary/**").hasAnyRole("ADMIN", "ACCOUNTANT")
                .requestMatchers("/library/**").hasAnyRole("ADMIN", "PRINCIPAL", "LIBRARIAN")
                .requestMatchers("/transport/**").hasAnyRole("ADMIN", "PRINCIPAL", "ACCOUNTANT")
                .requestMatchers("/employees/**").hasAnyRole("ADMIN", "PRINCIPAL", "ACCOUNTANT")
                .requestMatchers("/teachers/**", "/students/**", "/academics/**", "/attendance/**",
                        "/exams/**", "/timetable/**", "/reports/**")
                    .hasAnyRole("ADMIN", "PRINCIPAL", "TEACHER", "ACCOUNTANT")
                .requestMatchers("/dashboard").hasAnyRole(STAFF)
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(successHandler)
                .failureHandler(new ApiSignIn.Failure())
                .withObjectPostProcessor(new ObjectPostProcessor<UsernamePasswordAuthenticationFilter>() {
                    @Override
                    public <F extends UsernamePasswordAuthenticationFilter> F postProcess(F filter) {
                        filter.setRequiresAuthenticationRequestMatcher(new OrRequestMatcher(
                                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/login"), ApiSignIn::matches));
                        return filter;
                    }
                })
                .permitAll())
            .addFilterBefore(new ApiSignIn.BodyFilter(), UsernamePasswordAuthenticationFilter.class)
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .deleteCookies("JSESSIONID")
                .invalidateHttpSession(true))
            .exceptionHandling(ex -> ex.accessDeniedHandler(new ApiSignIn.Denied()))
            .sessionManagement(session -> session
                .sessionFixation(fix -> fix.changeSessionId())
                .maximumSessions(3))
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
                .contentTypeOptions(c -> { })
                .referrerPolicy(r -> r.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; "
                    + "script-src 'self' https://cdn.jsdelivr.net; "
                    + "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net; "
                    + "font-src 'self' https://cdn.jsdelivr.net; "
                    + "img-src 'self' data: https:; "
                    + "connect-src 'self'; object-src 'none'; base-uri 'self'; "
                    + "frame-ancestors 'self'; form-action 'self'")));
        return http.build();
    }
}
