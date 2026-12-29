package com.school.service;

import com.school.email.EmailSettingsService;
import com.school.email.MailSenderFactory;
import com.school.entity.EmailSettings;
import com.school.entity.enums.MailProvider;
import com.school.email.EmailEvents;
import com.school.entity.OtpCode;
import com.school.entity.User;
import com.school.entity.enums.OtpPurpose;
import com.school.exception.BusinessException;
import com.school.repository.OtpCodeRepository;
import com.school.repository.UserRepository;
import com.school.security.CurrentUserService;
import com.school.security.RateLimiter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HexFormat;

/**
 * Email OTP verification: a 6-digit code (salted SHA-256 stored), valid 10 minutes, at most 5 guesses, a new code
 * replaces the previous one, and sending is limited to 3 codes per 10 minutes per user.
 */
@Service
public class OtpService {

    public static final int EXPIRY_MINUTES = 10;
    public static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final OtpCodeRepository otpRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final EmailEvents emailEvents;
    private final RateLimiter rateLimiter;
    private final AuditService auditService;
    private final EmailSettingsService emailSettings;
    private final MailSenderFactory mailSenders;

    public OtpService(OtpCodeRepository otpRepository, UserRepository userRepository, CurrentUserService currentUserService,
                      EmailEvents emailEvents, RateLimiter rateLimiter, AuditService auditService,
                      EmailSettingsService emailSettings, MailSenderFactory mailSenders) {
        this.emailSettings = emailSettings;
        this.mailSenders = mailSenders;
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.emailEvents = emailEvents;
        this.rateLimiter = rateLimiter;
        this.auditService = auditService;
    }

    /** Whether this school can really send emails; with the LOG provider a code would never arrive. */
    @Transactional(readOnly = true)
    public boolean canSendEmail() {
        EmailSettings s = emailSettings.current();
        return s.isEnabled() && s.getProvider() != MailProvider.LOG && mailSenders.isConfigured(s.getProvider())
                && (StringUtils.hasText(s.getFromEmail()) || StringUtils.hasText(mailSenders.defaultFrom(s.getProvider())));
    }

    /** True when the user should be asked to confirm the address after signing in. */
    @Transactional(readOnly = true)
    public boolean isVerificationDue(Long userId) {
        return userRepository.findById(userId)
                .filter(u -> StringUtils.hasText(u.getEmail()) && !u.isEmailVerified()).isPresent() && canSendEmail();
    }

    /** Sends an email-verification code to the signed-in user's email address. */
    @Transactional
    public void sendEmailVerification() {
        User user = currentUserService.requireCurrentUser();
        if (!StringUtils.hasText(user.getEmail())) {
            throw new BusinessException("Add an email address to your account first (ask the school office).");
        }
        if (user.isEmailVerified()) {
            throw new BusinessException("Your email address is already verified.");
        }
        if (!canSendEmail()) {
            throw new BusinessException("The school has not set up email sending yet, so no code can be sent.");
        }
        rateLimiter.check("otp:send:" + user.getId(), 3, Duration.ofMinutes(10),
                "Too many codes requested. Please wait a few minutes before asking for another code.");
        otpRepository.invalidate(user.getId(), OtpPurpose.EMAIL_VERIFICATION, LocalDateTime.now());
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        String salt = HexFormat.of().formatHex(saltBytes);
        OtpCode otp = new OtpCode();
        otp.setUser(user);
        otp.setPurpose(OtpPurpose.EMAIL_VERIFICATION);
        otp.setSalt(salt);
        otp.setCodeHash(hash(salt, code));
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(EXPIRY_MINUTES));
        otp.setAttempts(0);
        otp = otpRepository.save(otp);
        emailEvents.otp(user, code, otp.getId(), EXPIRY_MINUTES);
        auditService.log("OTP_SENT", "User", user.getId(), "Email verification code sent");
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public void verifyEmail(String code) {
        User user = currentUserService.requireCurrentUser();
        rateLimiter.check("otp:verify:" + user.getId(), 10, Duration.ofMinutes(10),
                "Too many attempts. Please wait a few minutes.");
        OtpCode otp = otpRepository.findFirstByUserIdAndPurposeAndConsumedAtIsNullOrderByIdDesc(
                user.getId(), OtpPurpose.EMAIL_VERIFICATION).orElse(null);
        if (otp == null || otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("The code has expired. Request a new code.");
        }
        if (otp.getAttempts() >= MAX_ATTEMPTS) {
            otp.setConsumedAt(LocalDateTime.now());
            throw new BusinessException("Too many wrong attempts. Request a new code.");
        }
        String normalized = code == null ? "" : code.replaceAll("\\s", "");
        if (!MessageDigest.isEqual(hash(otp.getSalt(), normalized).getBytes(StandardCharsets.UTF_8),
                otp.getCodeHash().getBytes(StandardCharsets.UTF_8))) {
            otp.setAttempts(otp.getAttempts() + 1);
            int left = MAX_ATTEMPTS - otp.getAttempts();
            throw new BusinessException(left > 0 ? "Incorrect code. " + left + " attempt(s) left."
                    : "Too many wrong attempts. Request a new code.");
        }
        otp.setConsumedAt(LocalDateTime.now());
        user.setEmailVerified(true);
        userRepository.save(user);
        auditService.log("EMAIL_VERIFIED", "User", user.getId(), "Email address verified with OTP");
    }

    static String hash(String salt, String code) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest((salt + ":" + code).getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
