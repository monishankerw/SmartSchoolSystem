package com.school.security;

import com.school.repository.UserRepository;
import com.school.service.AuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;

/** Records the login time, writes an audit entry and sends portal users to the portal. */
@Component
public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final AuditService auditService;

    public LoginSuccessHandler(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
        setDefaultTargetUrl("/dashboard");
    }

    @Override
    @Transactional
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {
        if (authentication.getPrincipal() instanceof SecurityUser user) {
            userRepository.updateLastLogin(user.getId(), LocalDateTime.now());
            auditService.log("LOGIN", "User", user.getId(), "Successful login");
            if (user.isPortalUser()) {
                getRedirectStrategy().sendRedirect(request, response, "/portal");
                return;
            }
        }
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
