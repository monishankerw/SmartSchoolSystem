package com.school.service;

import com.school.dto.auth.SetupForm;
import com.school.entity.User;
import com.school.entity.enums.RoleName;
import com.school.exception.BusinessException;
import com.school.repository.UserRepository;
import com.school.utility.ReferenceGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * First-run setup. When the database has no users at all (and APP_ADMIN_PASSWORD was not set), the first
 * administrator can be created from the browser or the API. A one-time setup code is printed to the server log at
 * startup, so only someone with access to the server can claim the administrator account, even if the site is
 * already reachable from the internet. Once any user exists, setup is permanently unavailable.
 */
@Service
public class SetupService {

    private static final Logger log = LoggerFactory.getLogger(SetupService.class);

    private final UserRepository userRepository;
    private final UserService userService;
    private final AuditService auditService;

    private volatile String setupCode;

    public SetupService(UserRepository userRepository, UserService userService, AuditService auditService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.auditService = auditService;
    }

    /** Runs after DataInitializer, so a bootstrap admin from APP_ADMIN_PASSWORD disables setup. */
    @EventListener(ApplicationReadyEvent.class)
    public void announceSetup() {
        if (isSetupRequired()) {
            String code = ensureSetupCode();
            log.warn("\n\n  No user accounts exist yet.\n  Open /setup in the browser (or POST /api/setup) and enter "
                    + "this one-time setup code to create the first administrator:\n\n      {}\n", code);
        }
    }

    public boolean isSetupRequired() {
        return userRepository.count() == 0;
    }

    /** The current one-time code (generated on first use while setup is required). */
    public synchronized String ensureSetupCode() {
        if (setupCode == null) {
            String raw = ReferenceGenerator.randomPassword(12).replaceAll("[^A-Za-z0-9]", "X").toUpperCase();
            setupCode = raw.substring(0, 4) + "-" + raw.substring(4, 8) + "-" + raw.substring(8, 12);
        }
        return setupCode;
    }

    /** Creates the first administrator. Synchronized so two simultaneous submissions cannot both succeed. */
    @Transactional
    public synchronized User createFirstAdmin(SetupForm form) {
        if (!isSetupRequired()) {
            throw new BusinessException("Setup is already complete. Sign in with an existing account.");
        }
        if (setupCode == null || !constantTimeEquals(normalize(form.getSetupCode()), normalize(setupCode))) {
            log.warn("Rejected first-run setup attempt with a wrong setup code");
            throw new BusinessException("The setup code is not correct. Copy it from the server log.");
        }
        if (!form.isPasswordConfirmed()) {
            throw new BusinessException("Passwords do not match.");
        }
        User admin = userService.createSelfRegisteredAccount(form.getUsername(), form.getFullName().trim(),
                form.getEmail(), RoleName.ADMIN, form.getPassword());
        setupCode = null;
        auditService.log("SETUP", "User", admin.getId(), "First administrator '" + admin.getUsername() + "' created");
        log.info("First administrator '{}' created; setup is now closed", admin.getUsername());
        return admin;
    }

    private static String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase().replace(" ", "");
    }

    private static boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
