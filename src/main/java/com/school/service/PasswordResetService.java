package com.school.service;

import com.school.tenancy.CurrentSchool;
import com.school.email.EmailEvents;
import com.school.entity.PasswordResetToken;
import com.school.entity.User;
import com.school.exception.BusinessException;
import com.school.repository.PasswordResetTokenRepository;
import com.school.repository.UserRepository;
import com.school.security.PasswordPolicy;
import com.school.security.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Forgot-password flow. A random 256-bit token is emailed as a link; only its SHA-256 hash is stored. Tokens expire
 * after 30 minutes, work once, and requesting a new one invalidates older ones. Responses never reveal whether an
 * account exists, and requests are rate limited per IP and per identifier.
 */
@Service
public class PasswordResetService {

    public static final int TOKEN_MINUTES = 30;
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailEvents emailEvents;
    private final RateLimiter rateLimiter;
    private final AuditService auditService;
    private final CurrentSchool currentSchool;

    public PasswordResetService(UserRepository userRepository, PasswordResetTokenRepository tokenRepository,
                                PasswordEncoder passwordEncoder, EmailEvents emailEvents, RateLimiter rateLimiter,
                                AuditService auditService, CurrentSchool currentSchool) {
        this.currentSchool = currentSchool;
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailEvents = emailEvents;
        this.rateLimiter = rateLimiter;
        this.auditService = auditService;
    }

    /** Always completes silently for unknown users (no account enumeration). */
    @Transactional
    public void requestReset(String usernameOrEmail, String clientIp) {
        String id = usernameOrEmail == null ? "" : usernameOrEmail.trim().toLowerCase();
        rateLimiter.check("pwreset:ip:" + clientIp, 10, Duration.ofMinutes(15),
                "Too many password reset requests. Please try again later.");
        rateLimiter.check("pwreset:id:" + currentSchool.idOrNull() + ":" + id, 3, Duration.ofMinutes(15),
                "Too many password reset requests for this account. Please try again later.");
        if (id.isEmpty()) {
            return;
        }
        User user = userRepository.findByUsernameIgnoreCase(id)
                .or(() -> userRepository.findByEmailIgnoreCase(id))
                .orElse(null);
        if (user == null || !user.isEnabled() || !StringUtils.hasText(user.getEmail())) {
            log.info("Password reset requested for '{}': no enabled account with an email address", id);
            return;
        }
        tokenRepository.invalidateForUser(user.getId(), LocalDateTime.now());
        byte[] raw = new byte[32];
        RANDOM.nextBytes(raw);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        PasswordResetToken t = new PasswordResetToken();
        t.setUser(user);
        t.setTokenHash(sha256(token));
        t.setExpiresAt(LocalDateTime.now().plusMinutes(TOKEN_MINUTES));
        t.setRequestedIp(clientIp);
        t = tokenRepository.save(t);
        emailEvents.passwordReset(user, token, t.getId(), TOKEN_MINUTES);
        auditService.log("PASSWORD_RESET_REQUEST", "User", user.getId(), "Reset link emailed");
    }

    @Transactional(readOnly = true)
    public boolean isValid(String token) {
        return findUsable(token) != null;
    }

    @Transactional
    public void resetPassword(String token, String newPassword, String confirmPassword) {
        PasswordResetToken t = findUsable(token);
        if (t == null) {
            throw new BusinessException("This reset link is invalid or has expired. Request a new one.");
        }
        if (newPassword == null || !newPassword.equals(confirmPassword)) {
            throw new BusinessException("Passwords do not match.");
        }
        PasswordPolicy.require(newPassword);
        User user = t.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        tokenRepository.invalidateForUser(user.getId(), LocalDateTime.now());
        auditService.log("PASSWORD_RESET", "User", user.getId(), "Password reset with emailed link");
    }

    private PasswordResetToken findUsable(String token) {
        if (!StringUtils.hasText(token) || token.length() > 100) {
            return null;
        }
        return tokenRepository.findByTokenHash(sha256(token.trim()))
                .filter(t -> t.getUsedAt() == null && t.getExpiresAt().isAfter(LocalDateTime.now()))
                .filter(t -> t.getUser().isEnabled())
                .orElse(null);
    }

    static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
