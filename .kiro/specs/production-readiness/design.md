# Design: Production Readiness (Gap #11)

## Overview

This document describes the technical design for Phase A of production readiness. All changes are backend-only. No frontend changes required.

---

## 1. Spring Profiles Design

### File Structure

```
src/main/resources/
  application.properties          ← shared, non-sensitive config
  application-dev.properties      ← dev overrides
  application-prod.properties     ← prod overrides (secrets via env vars)
```

### application.properties (shared)
```properties
spring.application.name=Occasi

# JWT (durations only — secret moves to profile files)
jwt.access-token-expiry=86400000
jwt.refresh-token-expiry=604800000

# OTP behaviour
otp.expiry-minutes=5
otp.length=6

# Multipart
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB

# Request logging
logging.http.enabled=true
logging.http.include-headers=false
```

### application-dev.properties
```properties
# H2 database
spring.datasource.url=jdbc:h2:file:./data/occasi-db;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
spring.h2.console.settings.web-allow-others=true

# Flyway off in dev
spring.flyway.enabled=false

# Dev secrets (hardcoded, acceptable for local)
jwt.secret=dGhpcyBpcyBhIHNlY3VyZSBiYXNlNjQgZW5jb2RlZCAyNTYgYml0IHNlY3JldCBrZXkh
cors.allowed-origins=http://localhost:3000,http://10.0.2.2:8080
google.client-id=your-google-client-id.apps.googleusercontent.com
razorpay.key-id=rzp_test_xxxxxxxxxxxx
razorpay.key-secret=your_razorpay_key_secret
aws.s3.enabled=false
aws.s3.bucket=occasi-images
aws.s3.region=ap-south-1
aws.s3.access-key=your-access-key
aws.s3.secret-key=your-secret-key
```

### application-prod.properties
```properties
# PostgreSQL via RDS — all values from environment variables
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=validate

# H2 console off
spring.h2.console.enabled=false

# Flyway on
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

# Prod secrets from environment variables
jwt.secret=${JWT_SECRET}
cors.allowed-origins=${CORS_ALLOWED_ORIGINS}
google.client-id=${GOOGLE_CLIENT_ID}
razorpay.key-id=${RAZORPAY_KEY_ID}
razorpay.key-secret=${RAZORPAY_KEY_SECRET}
aws.s3.enabled=${AWS_S3_ENABLED:false}
aws.s3.bucket=${AWS_S3_BUCKET}
aws.s3.region=${AWS_S3_REGION}
aws.s3.access-key=${AWS_S3_ACCESS_KEY}
aws.s3.secret-key=${AWS_S3_SECRET_KEY}
```

### DataSeeder — dev only
Add `@Profile("dev")` to the `DataSeeder` class:
```kotlin
@Configuration
@Profile("dev")
class DataSeeder { ... }
```

---

## 2. Flyway Migrations Design

### Dependency
```kotlin
// build.gradle.kts
implementation("org.flywaydb:flyway-core")
runtimeOnly("org.postgresql:postgresql")  // add PostgreSQL driver
```

### Migration Files

All files go in `src/main/resources/db/migration/`.

#### V1__create_users.sql
```sql
CREATE TABLE app_users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    mobile_number VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    google_id VARCHAR(255)
);
```

#### V2__create_henna_artist.sql
```sql
CREATE TABLE henna_artist (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    mobile_number VARCHAR(255) NOT NULL,
    city_name VARCHAR(255) NOT NULL,
    location VARCHAR(255) NOT NULL,
    rating SMALLINT NOT NULL DEFAULT 0,
    reviews INTEGER NOT NULL DEFAULT 0,
    cover_image TEXT,
    starting_price INTEGER NOT NULL DEFAULT 0,
    password_hash VARCHAR(255),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE artist_portfolio_image (
    id BIGSERIAL PRIMARY KEY,
    artist_id BIGINT NOT NULL REFERENCES henna_artist(id),
    image_url TEXT NOT NULL
);

CREATE TABLE artist_pricing (
    id BIGSERIAL PRIMARY KEY,
    artist_id BIGINT NOT NULL REFERENCES henna_artist(id),
    complexity_tier VARCHAR(50) NOT NULL,
    price INTEGER NOT NULL
);

CREATE TABLE artist_refresh_token (
    id BIGSERIAL PRIMARY KEY,
    artist_id BIGINT NOT NULL REFERENCES henna_artist(id),
    token VARCHAR(512) NOT NULL,
    expires_at TIMESTAMP NOT NULL
);
```

#### V3__create_henna_design.sql
```sql
CREATE TABLE henna_design (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    image_url TEXT NOT NULL,
    complexity_tier VARCHAR(50) NOT NULL,
    tags VARCHAR(500),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);
```

#### V4__create_invitation_card.sql
```sql
CREATE TABLE invitation_card (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    image_url TEXT NOT NULL,
    price INTEGER NOT NULL,
    finish VARCHAR(50) NOT NULL,
    print_type VARCHAR(50) NOT NULL,
    size VARCHAR(255) NOT NULL,
    material VARCHAR(50) NOT NULL,
    paper_weight INTEGER NOT NULL,
    min_order_quantity INTEGER NOT NULL DEFAULT 1,
    tags VARCHAR(500) NOT NULL DEFAULT '',
    number_of_orders INTEGER NOT NULL DEFAULT 0,
    average_rating DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    review_count INTEGER NOT NULL DEFAULT 0,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);
```

#### V5__create_booking.sql
```sql
CREATE TABLE booking (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES app_users(id),
    artist_id BIGINT NOT NULL REFERENCES henna_artist(id),
    design_id BIGINT NOT NULL REFERENCES henna_design(id),
    price INTEGER NOT NULL,
    booking_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    payment_status VARCHAR(50) NOT NULL DEFAULT 'UNPAID',
    payment_method VARCHAR(50) NOT NULL DEFAULT 'ONLINE',
    scheduled_date_time TIMESTAMP NOT NULL,
    booking_date TIMESTAMP NOT NULL DEFAULT NOW(),
    customer_name VARCHAR(255) NOT NULL,
    customer_phone VARCHAR(255) NOT NULL,
    customer_email VARCHAR(255) NOT NULL DEFAULT '',
    service_address VARCHAR(500) NOT NULL,
    razorpay_order_id VARCHAR(255),
    razorpay_payment_id VARCHAR(255),
    refund_amount INTEGER,
    refund_id VARCHAR(255),
    cancellation_reason VARCHAR(500),
    cancelled_by VARCHAR(50)
);
```

#### V6__create_card_order_and_review.sql
```sql
CREATE TABLE card_order (
    id BIGSERIAL PRIMARY KEY,
    card_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    is_sample BOOLEAN NOT NULL DEFAULT FALSE,
    total_price INTEGER NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    delivery_address VARCHAR(500) NOT NULL,
    selected_size VARCHAR(100) NOT NULL DEFAULT '',
    order_date TIMESTAMP NOT NULL DEFAULT NOW(),
    razorpay_order_id VARCHAR(255),
    razorpay_payment_id VARCHAR(255)
);

CREATE TABLE card_review (
    id BIGSERIAL PRIMARY KEY,
    card_id BIGINT NOT NULL REFERENCES invitation_card(id),
    customer_id BIGINT NOT NULL REFERENCES app_users(id),
    order_id BIGINT NOT NULL REFERENCES card_order(id),
    overall_rating INTEGER NOT NULL,
    print_quality_rating INTEGER NOT NULL,
    design_rating INTEGER NOT NULL,
    delivery_rating INTEGER NOT NULL,
    comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
```

#### V7__create_auth_tables.sql
```sql
CREATE TABLE otp_record (
    id BIGSERIAL PRIMARY KEY,
    phone VARCHAR(255) NOT NULL,
    otp VARCHAR(10) NOT NULL,
    expires_at TIMESTAMP NOT NULL
);

CREATE TABLE refresh_token (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES app_users(id),
    token VARCHAR(512) NOT NULL,
    expires_at TIMESTAMP NOT NULL
);
```

#### V8__create_user_favourites.sql
```sql
CREATE TABLE user_favourites (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    item_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_user_item UNIQUE (user_id, item_id, item_type)
);
```

---

## 3. Rate Limiting Design

### Dependency
```kotlin
implementation("com.bucket4j:bucket4j-core:8.10.1")
```

### RateLimitInterceptor

A single `HandlerInterceptor` applied globally. It maintains an in-memory `ConcurrentHashMap<String, Bucket>` keyed by a composite key of `IP:endpoint-group`.

```
Key format:
  IP-based:   "ip:{clientIp}:{group}"
  User-based: "user:{userId}:{group}"
```

Endpoint groups and their bucket configs:

| Group | Endpoints matched | Capacity | Refill |
|---|---|---|---|
| `otp` | `/api/auth/send-otp`, `/api/auth/send-email-otp` | 5 tokens | 5 / 60s |
| `auth` | `/api/auth/**`, `/api/artist-auth/**` | 10 tokens | 10 / 60s |
| `api` | everything else under `/api/**` | 100 tokens | 100 / 60s |

### Response on limit exceeded
```json
HTTP 429
{
  "error": "Too many requests. Please try again later.",
  "code": "RATE_LIMIT_EXCEEDED"
}
```

Headers added:
```
X-RateLimit-Remaining: 0
X-RateLimit-Retry-After: 42  (seconds until bucket refills)
```

---

## 4. Security Headers Design

Added to `SecurityConfig` via Spring Security's `headers()` DSL:

```kotlin
http.headers { headers ->
    headers.contentTypeOptions { }                          // X-Content-Type-Options: nosniff
    headers.frameOptions { it.deny() }                     // X-Frame-Options: DENY
    headers.httpStrictTransportSecurity {                  // HSTS
        it.includeSubDomains(true)
        it.maxAgeInSeconds(31536000)
    }
    headers.contentSecurityPolicy {                        // CSP
        it.policyDirectives("default-src 'self'")
    }
    headers.referrerPolicy {                               // Referrer-Policy
        it.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)
    }
}
```

---

## 5. Error Code Addition

Add to `ErrorCode.kt`:
```kotlin
RATE_LIMIT_EXCEEDED
```

Add to `GlobalExceptionHandler`:
```kotlin
@ExceptionHandler(RateLimitExceededException::class)
fun handleRateLimit(ex: RateLimitExceededException): ResponseEntity<ErrorResponse> =
    ResponseEntity.status(429).body(ErrorResponse("Too many requests. Please try again later.", ErrorCode.RATE_LIMIT_EXCEEDED.name))
```

---

## Phase B (Future — requires AWS)

When AWS is ready, the following will be added:

### GitHub Actions Workflow (`.github/workflows/deploy.yml`)
```
Trigger: push to main
Steps:
  1. Checkout code
  2. Set up JDK 17
  3. Run tests (./gradlew test)
  4. Build fat JAR (./gradlew bootJar)
  5. SCP JAR to EC2 (using SSH key stored in GitHub Secrets)
  6. SSH into EC2: sudo systemctl restart occasi
```

### EC2 systemd Service (`/etc/systemd/system/occasi.service`)
```ini
[Unit]
Description=Occasi Spring Boot App
After=network.target

[Service]
User=ec2-user
ExecStart=/usr/bin/java -jar /home/ec2-user/occasi.jar
EnvironmentFile=/home/ec2-user/.env
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

### Environment Variables on EC2 (`/home/ec2-user/.env`)
```
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:postgresql://<rds-endpoint>:5432/occasi
DB_USERNAME=...
DB_PASSWORD=...
JWT_SECRET=...
RAZORPAY_KEY_ID=...
RAZORPAY_KEY_SECRET=...
GOOGLE_CLIENT_ID=...
CORS_ALLOWED_ORIGINS=https://...
AWS_S3_ENABLED=true
AWS_S3_BUCKET=...
AWS_S3_REGION=ap-south-1
AWS_S3_ACCESS_KEY=...
AWS_S3_SECRET_KEY=...
```
