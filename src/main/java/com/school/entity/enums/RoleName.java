package com.school.entity.enums;

/** Application roles. Stored in the roles table with the ROLE_ prefix used by Spring Security. */
public enum RoleName {
    ADMIN, PRINCIPAL, TEACHER, STUDENT, PARENT, ACCOUNTANT, LIBRARIAN,
    /** Runs the platform: adds and pauses schools. Never available inside a school. */
    OWNER;

    public String authority() {
        return "ROLE_" + name();
    }
}
