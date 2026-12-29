package com.school.api;

import com.school.dto.auth.LoginRequest;
import com.school.dto.auth.RefreshRequest;
import com.school.dto.auth.RegistrationForm;
import com.school.dto.auth.FirstAccountForm;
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
import com.school.service.FirstAccountService;
import com.school.service.FirstAccountService.Kind;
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
 * POST /api/auth/setup     first run only: create the first administrator (then /setup/verify with the emailed code)
 * POST /api/auth/forgot-password  {"usernameOrEmail"} emails a reset link (same answer for unknown users)
 * POST /api/auth/reset-password   {"token","newPassword","confirmPassword"}
 * POST /api/auth/otp/send         email verification code to the signed-in user
 * POST /api/auth/otp/verify       {"code"} marks the email address verified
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
    private final FirstAccountService setupService;
    private final com.school.service.PasswordResetService passwordResetService;
    private final com.school.service.OtpService otpService;
    private final com.school.subscription.SubscriptionService subscriptionService;

    public AuthApiController(AuthenticationConfiguration authenticationConfiguration, JwtTokenService tokenService,
                             RegistrationService registrationService, UserRepository userRepository,
                             CurrentUserService currentUserService, AuditService auditService,
                             FirstAccountService setupService, com.school.service.PasswordResetService passwordResetService,
                             com.school.service.OtpService otpService,
                             com.school.subscription.SubscriptionService subscriptionService) throws Exception {
        this.authenticationManager = authenticationConfiguration.getAuthenticationManager();
        this.tokenService = tokenService;
        this.registrationService = registrationService;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
        this.setupService = setupService;
        this.passwordResetService = passwordResetService;
        this.otpService = otpService;
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserInfoResponse register(@Valid @RequestBody RegistrationForm form) {
        return toInfo(registrationService.register(form));
    }

    public record SetupStarted(String setupId, String message) {
    }

    public record SetupCode(@jakarta.validation.constraints.NotBlank String setupId,
                            @jakarta.validation.constraints.NotBlank String code) {
    }

    /** First run only: sends a code to the email address; the account is saved when the code is confirmed. */
    @PostMapping("/setup")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SetupStarted setupAdmin(@Valid @RequestBody FirstAccountForm form, jakarta.servlet.http.HttpServletRequest http) {
        return begin(Kind.ADMIN, form, http);
    }

    @PostMapping("/setup/verify")
    @ResponseStatus(HttpStatus.CREATED)
    public UserInfoResponse verifyAdmin(@Valid @RequestBody SetupCode body) {
        return toInfo(setupService.finish(Kind.ADMIN, body.setupId(), body.code()));
    }

    /** The same for the Owner, while there is none. */
    @PostMapping("/setup/owner")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SetupStarted setupOwner(@Valid @RequestBody FirstAccountForm form, jakarta.servlet.http.HttpServletRequest http) {
        return begin(Kind.OWNER, form, http);
    }

    @PostMapping("/setup/owner/verify")
    @ResponseStatus(HttpStatus.CREATED)
    public UserInfoResponse verifyOwner(@Valid @RequestBody SetupCode body) {
        return toInfo(setupService.finish(Kind.OWNER, body.setupId(), body.code()));
    }

    private SetupStarted begin(Kind kind, FirstAccountForm form, jakarta.servlet.http.HttpServletRequest http) {
        String id = setupService.begin(kind, form, http);
        return new SetupStarted(id, setupService.status(kind, id).isEmailed() ? "The code has been emailed."
                : "Email is not set up: the code is in the server log.");
    }

    /** Always 202 with the same message, whether or not the account exists (no user enumeration). */
    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public java.util.Map<String, String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request,
                                                        jakarta.servlet.http.HttpServletRequest http) {
        passwordResetService.requestReset(request.usernameOrEmail(), http.getRemoteAddr());
        return java.util.Map.of("message", "If an account with an email address matches, a reset link has been sent.");
    }

    @PostMapping("/reset-password")
    public java.util.Map<String, String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request.token(), request.newPassword(), request.confirmPassword());
        return java.util.Map.of("message", "Password changed. You can sign in now.");
    }

    @PostMapping("/otp/send")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public java.util.Map<String, String> sendOtp() {
        otpService.sendEmailVerification();
        return java.util.Map.of("message", "A verification code has been sent to your email address.");
    }

    @PostMapping("/otp/verify")
    public UserInfoResponse verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        otpService.verifyEmail(request.code());
        return toInfo(currentUserService.requireCurrentUser());
    }

    public record ForgotPasswordRequest(@jakarta.validation.constraints.NotBlank
                                        @jakarta.validation.constraints.Size(max = 150) String usernameOrEmail) {
    }

    public record ResetPasswordRequest(@jakarta.validation.constraints.NotBlank String token,
                                       @jakarta.validation.constraints.NotBlank String newPassword,
                                       @jakarta.validation.constraints.NotBlank String confirmPassword) {
    }

    public record OtpVerifyRequest(@jakarta.validation.constraints.NotBlank
                                   @jakarta.validation.constraints.Pattern(regexp = "^\\s*\\d{6}\\s*$",
                                           message = "Enter the 6-digit code") String code) {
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
        if (subscriptionService.recordLogin(user) != com.school.subscription.SubscriptionService.LoginDecision.ALLOWED) {
            throw new com.school.exception.SubscriptionRequiredException(user.hasRole("ADMIN")
                    ? "The free trial has ended. Sign in on the website and activate a subscription on the Subscription page."
                    : "The free trial has ended. Ask your school administrator to activate a subscription.");
        }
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
        return new UserInfoResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.isEmailVerified(),
                u.getRoles().stream().map(Role::getName).sorted().toList(), u.getLastLoginAt());
    }
}
