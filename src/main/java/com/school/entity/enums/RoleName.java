package com.school.entity.enums;

/** Application roles. Stored in the roles table with the ROLE_ prefix used by Spring Security. */
public enum RoleName {
    ADMIN, PRINCIPAL, TEACHER, STUDENT, PARENT, ACCOUNTANT, LIBRARIAN;

    public String authority() {
        return "ROLE_" + name();
    }
}
