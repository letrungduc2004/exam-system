---
last_mapped_commit: 65a5e72b2ef507f35ce0c1dab2de993f3070ef72
last_mapped_at: 2026-09-18
---
# Technical Debt & Codebase Concerns

**Analysis Date:** 2026-09-18

## Critical Security Risks

### 1. Hardcoded Secrets in Source Code (`application.properties`)

- **Issue:** Sensitive API keys, JWT secret keys, database credentials, and email SMTP passwords are saved as plain text inside `src/main/resources/application.properties`:
  - `jwt.sign-key`
  - `sepay.webhook.api-key`, `sepay.bank-account`, `sepay.bank-code`
  - `cloudinary.cloud_name`, `cloudinary.api_key`, `cloudinary.api_secret`
  - `spring.mail.username`, `spring.mail.password`
  - `spring.datasource.username`, `spring.datasource.password`
- **Impact:** High risk of credential exposure if committed to version control.
- **Remediation:** Externalize all secrets into environment variables (e.g. `${JWT_SIGN_KEY}`, `${SPRING_MAIL_PASSWORD}`) or an environment secrets manager (`.env` ignored by git).

## Database & Persistence Risks

### 1. Hibernate DDL Auto Schema Management (`ddl-auto=update`)

- **Issue:** `spring.jpa.hibernate.ddl-auto=update` is active in `application.properties`.
- **Impact:** Automatic DDL updates in production can cause accidental schema locks, column type mismatches, or unexpected table alterations.
- **Remediation:** Transition to version-controlled database migrations using Flyway or Liquibase, setting `ddl-auto=none` for staging and production profiles.

## Code Quality & Technical Debt

### 1. Test Coverage Deficit

- **Issue:** Minimal test suite present in `src/test/java`.
- **Impact:** High risk of regression when refactoring core domain services (exam grading strategy, JWT authentication, payment webhooks).
- **Remediation:** Introduce unit tests for core services (`AccountService`, `ExamAttemptService`, `NewsService`) and integration tests for controllers.

### 2. Commented-out Code & Draft Configs

- **Issue:** Commented-out dependencies in `pom.xml` (`spring-security-crypto`) and commented JWT expiration presets in `application.properties`.
- **Impact:** Code clutter and potential developer confusion regarding active token lifetimes.
- **Remediation:** Clean up commented configuration blocks and establish distinct profile properties (`application-dev.properties`, `application-prod.properties`).

*Document refreshed: 2026-09-18*
