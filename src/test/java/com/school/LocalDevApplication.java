package com.school;

import org.springframework.boot.SpringApplication;

/**
 * Runs the application against an in-memory H2 database with demo data, for UI development without MySQL:
 * {@code mvn spring-boot:test-run -Dspring-boot.run.main-class=com.school.LocalDevApplication}
 */
public final class LocalDevApplication {

    private LocalDevApplication() {
    }

    public static void main(String[] args) {
        SpringApplication.from(SchoolApplication::main).withAdditionalProfiles("test").run(args);
    }
}
