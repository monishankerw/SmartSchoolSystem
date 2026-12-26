package com.school.service;

import com.school.tenancy.SchoolDirectory;
import com.school.tenancy.SchoolScope;
import com.school.dto.auth.SetupForm;
import com.school.entity.User;
import com.school.entity.enums.RoleName;
import com.school.exception.BusinessException;
import com.school.utility.ReferenceGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * First-run setup. When the database has no users at all (and APP_ADMIN_PASSWORD was not set), the first
 * administrator can be created from the browser or the API. A one-time setup code is printed to the server log at
 * startup, so only someone with access to the server can claim the administrator account, even if the site is
 * already reachable from the internet. Once any user exists, setup is permanently unavailable.
 * The Owner account, which adds schools, is created the same way with its own code.
 */
@Service
public class SetupService {

    private static final Logger log = LoggerFactory.getLogger(SetupService.class);

    private final SchoolDirectory schools;
    private final UserService userService;
    private final AuditService auditService;

    private final TransactionTemplate tx;

    private volatile String setupCode;
    private volatile String ownerCode;

    public SetupService(SchoolDirectory schools, UserService userService, AuditService auditService,
                        PlatformTransactionManager transactionManager) {
        this.tx = new TransactionTemplate(transactionManager);
        this.schools = schools;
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
        if (isOwnerSetupRequired()) {
            ensureOwnerCode();
        }
    }

    public boolean isSetupRequired() {
        return !schools.anySchoolUser();
    }

    /** The current one-time code (generated on first use while setup is required). */
    public synchronized String ensureSetupCode() {
        if (setupCode == null) {
            setupCode = newCode();
        }
        return setupCode;
    }

    private static String newCode() {
        String raw = ReferenceGenerator.randomPassword(12).replaceAll("[^A-Za-z0-9]", "X").toUpperCase();
        return raw.substring(0, 4) + "-" + raw.substring(4, 8) + "-" + raw.substring(8, 12);
    }

    public boolean isOwnerSetupRequired() {
        return !schools.ownerExists();
    }

    /** The one-time code for the Owner account; written to the server log when it is made. */
    public synchronized String ensureOwnerCode() {
        if (ownerCode == null) {
            ownerCode = newCode();
            log.warn("\n\n  No Owner account exists yet (it adds schools).\n  Open /setup/owner in the browser and enter "
                    + "this one-time setup code to create it:\n\n      {}\n", ownerCode);
        }
        return ownerCode;
    }

    /**
     * Creates the Owner account in the platform's own scope. Not transactional itself: the school must be chosen
     * before the transaction starts, and the lock must be held until it has committed.
     */
    public synchronized User createOwner(SetupForm form) {
        if (!isOwnerSetupRequired()) {
            throw new BusinessException("The Owner account already exists. Sign in with it.");
        }
        if (ownerCode == null || !constantTimeEquals(normalize(form.getSetupCode()), normalize(ownerCode))) {
            log.warn("Rejected an attempt to create the Owner account with a wrong setup code");
            throw new BusinessException("The setup code is not correct. Copy it from the server log.");
        }
        if (!form.isPasswordConfirmed()) {
            throw new BusinessException("Passwords do not match.");
        }
        User owner = SchoolScope.call(schools.platform().id(), () -> tx.execute(status -> {
            User u = userService.createSelfRegisteredAccount(form.getUsername(), form.getFullName().trim(),
                    form.getEmail(), RoleName.OWNER, form.getPassword());
            auditService.log("SETUP", "User", u.getId(), "Owner account '" + u.getUsername() + "' created");
            return u;
        }));
        ownerCode = null;
        log.info("Owner account '{}' created; owner setup is now closed", owner.getUsername());
        return owner;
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
