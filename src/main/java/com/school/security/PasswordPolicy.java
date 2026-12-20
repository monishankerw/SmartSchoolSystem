package com.school.security;

import com.school.exception.BusinessException;

/** Single password rule for every way an account gets a password (admin form, self-registration, password change). */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 72;   // BCrypt ignores bytes beyond 72

    private PasswordPolicy() {
    }

    public static boolean isStrong(String password) {
        return password != null && password.length() >= MIN_LENGTH && password.length() <= MAX_LENGTH
                && password.chars().anyMatch(Character::isLetter) && password.chars().anyMatch(Character::isDigit);
    }

    public static void require(String password) {
        if (!isStrong(password)) {
            throw new BusinessException("Password must be 8 to 72 characters and contain letters and digits.");
        }
    }
}
