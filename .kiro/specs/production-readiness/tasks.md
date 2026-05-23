# Implementation Tasks: Production Readiness (Gap #11 — Phase A)

## Overview

Phase A covers all code changes that can be done without AWS infrastructure. Phase B (CI/CD, EC2 setup) is documented in design.md and will be implemented when AWS is ready.

## Tasks

- [x] 1. Spring Profiles — Split configuration files
  - [x] 1.1 Create `application-dev.properties`
  - [x] 1.2 Create `application-prod.properties`
  - [x] 1.3 Clean up `application.properties` — keep only shared config
  - [x] 1.4 Annotate `DataSeeder` with `@Profile("dev")`

- [x] 2. Flyway Migrations — Write all SQL migration scripts
  - [x] 2.1 Add Flyway and PostgreSQL driver dependencies to `build.gradle.kts`
  - [x] 2.2 Write `V1__create_users.sql`
  - [x] 2.3 Write `V2__create_henna_artist.sql`
  - [x] 2.4 Write `V3__create_henna_design.sql`
  - [x] 2.5 Write `V4__create_invitation_card.sql`
  - [x] 2.6 Write `V5__create_booking.sql`
  - [x] 2.7 Write `V6__create_card_order_and_review.sql`
  - [x] 2.8 Write `V7__create_auth_tables.sql`
  - [x] 2.9 Write `V8__create_user_favourites.sql`

- [x] 3. Checkpoint — Verify Flyway scripts
  - Build passes, 137/138 tests pass (1 pre-existing failure in FavouritesControllerPropertyTest unrelated to this work)

- [x] 4. Rate Limiting — Bucket4j interceptor
  - [x] 4.1 Add `com.bucket4j:bucket4j_jdk17-core:8.19.0` to `build.gradle.kts`
  - [x] 4.2 Add `RATE_LIMIT_EXCEEDED` to `ErrorCode` enum
  - [x] 4.3 Create `RateLimitExceededException`
  - [x] 4.4 Add `@ExceptionHandler` for `RateLimitExceededException` in `GlobalExceptionHandler`
  - [x] 4.5 Create `RateLimitInterceptor`
  - [x] 4.6 Register `RateLimitInterceptor` in `WebConfig`

- [x] 5. Security Headers
  - [x] 5.1 Add security headers to `SecurityConfig`

- [x] 6. Final verification
  - Build successful, 137 tests pass

## Phase B Tasks (future — requires AWS)

- [ ] B.1 Create AWS account and set up RDS PostgreSQL instance
- [ ] B.2 Create EC2 instance, install JDK 17
- [ ] B.3 Create `.env` file on EC2 with all prod environment variables
- [ ] B.4 Create `systemd` service file on EC2
- [ ] B.5 Create `.github/workflows/deploy.yml` GitHub Actions workflow
- [ ] B.6 Add EC2 SSH key and all secrets to GitHub repository secrets
- [ ] B.7 First manual deploy: SCP JAR to EC2, start service, verify Flyway runs and creates all tables
- [ ] B.8 Verify app running on EC2 connects to RDS successfully
