# Requirements: Production Readiness (Gap #11)

## Overview

Prepare the Occasi backend for production deployment on AWS (EC2 + RDS PostgreSQL). This gap is split into two phases:

- **Phase A (no AWS needed):** Spring profiles, Flyway migrations, rate limiting, security headers
- **Phase B (AWS required):** GitHub Actions CI/CD, EC2 systemd setup, RDS connection

This spec covers Phase A only. Phase B will be tackled when the AWS account and infrastructure are ready.

---

## Requirements

### 1. Spring Environment Profiles

**1.1** The application must support two active profiles: `dev` and `prod`.

**1.2** `application.properties` must contain only config that is identical across all environments (app name, JWT expiry durations, OTP length, multipart limits, CORS, cache settings).

**1.3** `application-dev.properties` must contain:
- H2 file-based datasource (current config)
- `ddl-auto=update` (Hibernate manages schema locally)
- H2 console enabled
- Flyway disabled
- DataSeeder active
- Logging OTP providers active (OTPs printed to console)
- All dev-only secrets hardcoded (acceptable for local dev)

**1.4** `application-prod.properties` must contain:
- PostgreSQL datasource with all credentials read from environment variables (`${DB_URL}`, `${DB_USERNAME}`, `${DB_PASSWORD}`)
- `ddl-auto=validate` (Hibernate only validates, never alters)
- H2 console disabled
- Flyway enabled
- DataSeeder inactive
- All secrets read from environment variables: JWT secret, Razorpay keys, Google client ID, AWS S3 keys

**1.5** The active profile must be controlled by the `SPRING_PROFILES_ACTIVE` environment variable. No profile-switching logic in code.

**1.6** The app must fail to start in prod if any required environment variable is missing (Spring's default behaviour with `${VAR}` — no default values for secrets).

**1.7** `DataSeeder` must only run when the `dev` profile is active (`@Profile("dev")`).

---

### 2. Flyway Database Migrations

**2.1** Flyway must only be active in the `prod` profile. Dev continues using `ddl-auto=update`.

**2.2** Migration scripts must be placed in `src/main/resources/db/migration/` and follow the naming convention `V{n}__{description}.sql`.

**2.3** The initial migration set must create all tables that currently exist as JPA entities:
- `app_users`
- `henna_artist`
- `artist_portfolio_image`
- `artist_pricing`
- `artist_refresh_token`
- `henna_design`
- `invitation_card`
- `booking`
- `card_order`
- `card_review`
- `otp_record`
- `refresh_token`
- `user_favourites`

**2.4** All migrations must be idempotent-safe — written so they can be applied to a fresh empty database and produce the correct schema.

**2.5** Column types, constraints, and indexes must match exactly what Hibernate would generate from the JPA entities (same names, same nullability, same foreign keys).

**2.6** `ddl-auto=validate` in prod means Hibernate will verify the schema matches entities on every startup. If a migration is wrong or missing, the app refuses to start. This is intentional.

**2.7** Once a migration file is applied, it must never be edited. Future schema changes always go in a new versioned file.

---

### 3. Rate Limiting

**3.1** Rate limiting must be implemented using Bucket4j (in-memory, no Redis required).

**3.2** Rate limits must be enforced per IP address AND per authenticated user (user ID from JWT) where applicable.

**3.3** The following limits must apply:

| Endpoint group | Limit |
|---|---|
| OTP send (phone + email) | 5 requests / minute / IP |
| Auth endpoints (login, register, refresh token) | 10 requests / minute / IP |
| All other API endpoints | 100 requests / minute / IP |
| All other API endpoints (authenticated) | 100 requests / minute / user |

**3.4** When a rate limit is exceeded, the API must return HTTP `429 Too Many Requests` with a structured error response matching the existing `ErrorResponse` format and a new `RATE_LIMIT_EXCEEDED` error code.

**3.5** Rate limit headers must be included in responses: `X-RateLimit-Remaining`, `X-RateLimit-Retry-After`.

**3.6** Rate limiting must be implemented as a Spring `HandlerInterceptor` or `Filter` — not per-controller.

---

### 4. Security Headers

**4.1** The following HTTP response headers must be added to all responses via Spring Security configuration:

| Header | Value |
|---|---|
| `X-Content-Type-Options` | `nosniff` |
| `X-Frame-Options` | `DENY` |
| `Strict-Transport-Security` | `max-age=31536000; includeSubDomains` |
| `Content-Security-Policy` | `default-src 'self'` |
| `Referrer-Policy` | `no-referrer` |

**4.2** These headers must be added in the existing `SecurityConfig` — no new config class needed.

**4.3** `Strict-Transport-Security` is safe to include even before HTTPS is fully configured — browsers only enforce it over HTTPS connections.

---

### 5. Error Code Addition

**5.1** A new `RATE_LIMIT_EXCEEDED` error code must be added to the existing `ErrorCode` enum.

**5.2** The `GlobalExceptionHandler` must handle the rate limit exception and return HTTP 429 with the new error code.
