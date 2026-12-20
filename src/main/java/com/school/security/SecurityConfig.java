package com.school.security;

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
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import jakarta.servlet.DispatcherType;

/**
 * Two filter chains:
 * <ul>
 *   <li>{@code /api/**}: stateless REST API secured with JWT bearer tokens (no session, no CSRF because no cookies
 *   are used for authentication).</li>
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
                                                      ApiAuthenticationEntryPoint apiErrors) throws Exception {
        http
            .securityMatcher("/api/**")
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register", "/api/auth/refresh",
                        "/api/auth/setup").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/branding").permitAll()
                .anyRequest().authenticated())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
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
    public SecurityFilterChain securityFilterChain(HttpSecurity http, LoginSuccessHandler successHandler) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR, DispatcherType.INCLUDE).permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico", "/login", "/register", "/setup", "/error", "/media/**",
                        "/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/logout").permitAll()
                .requestMatchers("/portal/**").hasAnyRole("STUDENT", "PARENT")
                .requestMatchers("/admin/**", "/users/**", "/settings/**", "/audit/**").hasRole("ADMIN")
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
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .deleteCookies("JSESSIONID")
                .invalidateHttpSession(true))
            .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"))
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
