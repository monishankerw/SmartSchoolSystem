package com.school.api;

import com.school.dto.auth.LoginRequest;
import com.school.dto.auth.RefreshRequest;
import com.school.dto.auth.RegistrationForm;
import com.school.dto.auth.SetupForm;
import com.school.dto.auth.TokenResponse;
import com.school.dto.auth.UserInfoResponse;
import com.school.entity.Role;
import com.school.entity.User;
import com.school.repository.UserRepository;
import com.school.security.CurrentUserService;
import com.school.security.JwtTokenService;
import com.school.security.SecurityUser;
import com.school.service.AuditService;
import com.school.service.RegistrationService;
import com.school.service.SetupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * JWT authentication API.
 * <pre>
 * POST /api/auth/setup     first run only: create the first administrator (setup code from the server log)
 * POST /api/auth/register  create a parent/student portal account (verified against admission records)
 * POST /api/auth/login     username + password -> access token (Bearer) + refresh token
 * POST /api/auth/refresh   refresh token -> new token pair (rotation)
 * GET  /api/auth/me        current user (requires Authorization: Bearer &lt;access token&gt;)
 * </pre>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService tokenService;
    private final RegistrationService registrationService;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;
    private final SetupService setupService;

    public AuthApiController(AuthenticationConfiguration authenticationConfiguration, JwtTokenService tokenService,
                             RegistrationService registrationService, UserRepository userRepository,
                             CurrentUserService currentUserService, AuditService auditService,
                             SetupService setupService) throws Exception {
        this.authenticationManager = authenticationConfiguration.getAuthenticationManager();
        this.tokenService = tokenService;
        this.registrationService = registrationService;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
        this.setupService = setupService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserInfoResponse register(@Valid @RequestBody RegistrationForm form) {
        return toInfo(registrationService.register(form));
    }

    /** First-run only: create the initial administrator with the setup code from the server log. */
    @PostMapping("/setup")
    @ResponseStatus(HttpStatus.CREATED)
    public UserInfoResponse setup(@Valid @RequestBody SetupForm form) {
        return toInfo(setupService.createFirstAdmin(form));
    }

    @PostMapping("/login")
    @Transactional
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication auth;
        try {
            auth = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username().trim(), request.password()));
        } catch (AuthenticationException e) {
            auditService.log("LOGIN_FAILED", "User", null, "API login failed for '" + request.username().trim() + "'");
            throw e;
        }
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        userRepository.updateLastLogin(user.getId(), LocalDateTime.now());
        auditService.log("LOGIN", "User", user.getId(), "API login (JWT) by " + user.getUsername());
        return tokenService.issue(user);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return tokenService.refresh(request.refreshToken());
    }

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public UserInfoResponse me(@AuthenticationPrincipal SecurityUser principal) {
        return toInfo(currentUserService.requireCurrentUser());
    }

    private static UserInfoResponse toInfo(User u) {
        return new UserInfoResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(),
                u.getRoles().stream().map(Role::getName).sorted().toList(), u.getLastLoginAt());
    }
}
