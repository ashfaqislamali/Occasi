# Implementation Tasks: Production Readiness (Gap #11 — Phase A)

## Overview

Phase A covers all code changes that can be done without AWS infrastructure. Phase B (CI/CD, EC2 setup) is documented in design.md and will be implemented when AWS is ready.

## Tasks

- [ ] 1. Spring Profiles — Split configuration files
  - [ ] 1.1 Create `application-dev.properties`
    - Move all H2 datasource config from `application.properties`
    - Move all dev-only secrets (JWT secret, Razorpay test keys, Google client ID, AWS dev keys)
    - Set `spring.flyway.enabled=false`
    - Set `spring.jpa.hibernate.ddl-auto=update`
    - Set `spring.h2.console.enabled=true`
    - _Requirements: 1.3_

  - [ ] 1.2 Create `application-prod.properties`
    - PostgreSQL datasource with `${DB_URL}`, `${DB_USERNAME}`, `${DB_PASSWORD}`
    - All secrets as `${ENV_VAR}` references (JWT, Razorpay, Google, AWS S3)
    - Set `spring.flyway.enabled=true`
    - Set `spring.jpa.hibernate.ddl-auto=validate`
    - Set `spring.h2.console.enabled=false`
    - _Requirements: 1.4_

  - [ ] 1.3 Clean up `application.properties` — keep only shared config
    - Retain: app name, JWT expiry durations, OTP config, multipart limits, logging config
    - Remove everything moved to profile files
    - _Requirements: 1.2_

  - [ ] 1.4 Annotate `DataSeeder` with `@Profile("dev")`
    - _Requirements: 1.7_

- [ ] 2. Flyway Migrations — Write all SQL migration scripts
  - [ ] 2.1 Add Flyway and PostgreSQL driver dependencies to `build.gradle.kts`
    - `implementation("org.flywaydb:flyway-core")`
    - `runtimeOnly("org.postgresql:postgresql")`
    - _Requirements: 2.1_

  - [ ] 2.2 Write `V1__create_users.sql`
    - `app_users` table matching `User` entity
    - _Requirements: 2.3, 2.5_

  - [ ] 2.3 Write `V2__create_henna_artist.sql`
    - `henna_artist`, `artist_portfolio_image`, `artist_pricing`, `artist_refresh_token` tables
    - _Requirements: 2.3, 2.5_

  - [ ] 2.4 Write `V3__create_henna_design.sql`
    - `henna_design` table matching `HennaDesign` entity
    - _Requirements: 2.3, 2.5_

  - [ ] 2.5 Write `V4__create_invitation_card.sql`
    - `invitation_card` table matching `InvitationCard` entity
    - _Requirements: 2.3, 2.5_

  - [ ] 2.6 Write `V5__create_booking.sql`
    - `booking` table matching `Booking` entity with all FK references
    - _Requirements: 2.3, 2.5_

  - [ ] 2.7 Write `V6__create_card_order_and_review.sql`
    - `card_order` and `card_review` tables
    - _Requirements: 2.3, 2.5_

  - [ ] 2.8 Write `V7__create_auth_tables.sql`
    - `otp_record` and `refresh_token` tables
    - _Requirements: 2.3, 2.5_

  - [ ] 2.9 Write `V8__create_user_favourites.sql`
    - `user_favourites` table with unique constraint
    - _Requirements: 2.3, 2.5_

- [ ] 3. Checkpoint — Verify Flyway scripts
  - Start the app locally with `SPRING_PROFILES_ACTIVE=dev` — must start normally with H2
  - Flyway must be skipped in dev (no errors)
  - All existing functionality must work unchanged

- [ ] 4. Rate Limiting — Bucket4j interceptor
  - [ ] 4.1 Add Bucket4j dependency to `build.gradle.kts`
    - `implementation("com.bucket4j:bucket4j-core:8.10.1")`
    - _Requirements: 3.1_

  - [ ] 4.2 Add `RATE_LIMIT_EXCEEDED` to `ErrorCode` enum
    - _Requirements: 5.1_

  - [ ] 4.3 Create `RateLimitExceededException`
    - Simple `RuntimeException` subclass
    - _Requirements: 5.2_

  - [ ] 4.4 Add `@ExceptionHandler` for `RateLimitExceededException` in `GlobalExceptionHandler`
    - Return HTTP 429 with `RATE_LIMIT_EXCEEDED` error code
    - _Requirements: 5.2_

  - [ ] 4.5 Create `RateLimitInterceptor`
    - In-memory `ConcurrentHashMap<String, Bucket>` for IP-based buckets
    - In-memory `ConcurrentHashMap<String, Bucket>` for user-based buckets
    - Resolve client IP from `X-Forwarded-For` header (falls back to `remoteAddr`)
    - Resolve user ID from JWT in `Authorization` header (if present)
    - Match endpoint group: `otp` → 5/min, `auth` → 10/min, `api` → 100/min
    - On limit exceeded: throw `RateLimitExceededException`, add `X-RateLimit-Remaining` and `X-RateLimit-Retry-After` headers
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6_

  - [ ] 4.6 Register `RateLimitInterceptor` in `WebConfig`
    - Apply to all `/api/**` paths
    - _Requirements: 3.6_

- [ ] 5. Security Headers
  - [ ] 5.1 Add security headers to `SecurityConfig`
    - `X-Content-Type-Options: nosniff`
    - `X-Frame-Options: DENY`
    - `Strict-Transport-Security: max-age=31536000; includeSubDomains`
    - `Content-Security-Policy: default-src 'self'`
    - `Referrer-Policy: no-referrer`
    - _Requirements: 4.1, 4.2_

- [ ] 6. Final verification
  - Start app with `SPRING_PROFILES_ACTIVE=dev` — must start, H2 console accessible, DataSeeder runs
  - Verify rate limiting: hit OTP endpoint 6 times rapidly → 6th returns 429
  - Verify security headers present in any API response
  - All existing tests must pass

## Phase B Tasks (future — requires AWS)

- [ ] B.1 Create AWS account and set up RDS PostgreSQL instance
- [ ] B.2 Create EC2 instance, install JDK 17
- [ ] B.3 Create `.env` file on EC2 with all prod environment variables
- [ ] B.4 Create `systemd` service file on EC2
- [ ] B.5 Create `.github/workflows/deploy.yml` GitHub Actions workflow
- [ ] B.6 Add EC2 SSH key and all secrets to GitHub repository secrets
- [ ] B.7 First manual deploy: SCP JAR to EC2, start service, verify Flyway runs and creates all tables
- [ ] B.8 Verify app running on EC2 connects to RDS successfully
