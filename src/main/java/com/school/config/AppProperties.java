package com.school.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/** Application-specific settings bound from {@code app.*} properties (backed by environment variables). */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Bootstrap bootstrap = new Bootstrap();
    private final Library library = new Library();
    private final Jwt jwt = new Jwt();
    private final Registration registration = new Registration();

    public Jwt getJwt() {
        return jwt;
    }

    public Registration getRegistration() {
        return registration;
    }

    /** JSON Web Token settings for the REST API. */
    public static class Jwt {
        /** HMAC-SHA256 key, at least 32 bytes (env JWT_SECRET). A random key is generated when empty. */
        private String secret;
        private String issuer = "smartschool-erp";
        private long accessTokenMinutes = 30;
        private long refreshTokenDays = 7;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public String getIssuer() {
            return issuer;
        }

        public void setIssuer(String issuer) {
            this.issuer = issuer;
        }

        public long getAccessTokenMinutes() {
            return accessTokenMinutes;
        }

        public void setAccessTokenMinutes(long accessTokenMinutes) {
            this.accessTokenMinutes = accessTokenMinutes;
        }

        public long getRefreshTokenDays() {
            return refreshTokenDays;
        }

        public void setRefreshTokenDays(long refreshTokenDays) {
            this.refreshTokenDays = refreshTokenDays;
        }
    }

    /** Self-registration of parent and student portal accounts. */
    public static class Registration {
        private boolean enabled = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public Bootstrap getBootstrap() {
        return bootstrap;
    }

    public Library getLibrary() {
        return library;
    }

    /** First-run administrator account and optional demo logins. */
    public static class Bootstrap {
        private String adminUsername = "admin";
        private String adminPassword;
        private String adminEmail;
        private boolean demoUsers;
        private String demoPassword;

        public String getAdminUsername() {
            return adminUsername;
        }

        public void setAdminUsername(String adminUsername) {
            this.adminUsername = adminUsername;
        }

        public String getAdminPassword() {
            return adminPassword;
        }

        public void setAdminPassword(String adminPassword) {
            this.adminPassword = adminPassword;
        }

        public String getAdminEmail() {
            return adminEmail;
        }

        public void setAdminEmail(String adminEmail) {
            this.adminEmail = adminEmail;
        }

        public boolean isDemoUsers() {
            return demoUsers;
        }

        public void setDemoUsers(boolean demoUsers) {
            this.demoUsers = demoUsers;
        }

        public String getDemoPassword() {
            return demoPassword;
        }

        public void setDemoPassword(String demoPassword) {
            this.demoPassword = demoPassword;
        }
    }

    /** Library rules. */
    public static class Library {
        private int loanDays = 14;
        private BigDecimal finePerDay = new BigDecimal("2.00");
        private int maxBooksPerBorrower = 3;

        public int getLoanDays() {
            return loanDays;
        }

        public void setLoanDays(int loanDays) {
            this.loanDays = loanDays;
        }

        public BigDecimal getFinePerDay() {
            return finePerDay;
        }

        public void setFinePerDay(BigDecimal finePerDay) {
            this.finePerDay = finePerDay;
        }

        public int getMaxBooksPerBorrower() {
            return maxBooksPerBorrower;
        }

        public void setMaxBooksPerBorrower(int maxBooksPerBorrower) {
            this.maxBooksPerBorrower = maxBooksPerBorrower;
        }
    }
}
