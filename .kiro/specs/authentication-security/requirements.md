# Requirements Document

## Introduction

This document defines the requirements for adding real authentication and security to the Occasi application — a mehndi/henna and invitation cards marketplace. The current app has a placeholder auth flow that creates user records without any verification, token management, or session persistence. This feature introduces phone-based OTP login, Google Sign-In, JWT token management, role-based access control, Spring Security on the backend, CORS configuration, session persistence on the frontend, logout, and fixes to existing auth screen compilation errors.

## Glossary

- **Auth_Service**: The backend Spring Boot service responsible for handling authentication requests (OTP send/verify, Google token validation, JWT issuance)
- **OTP_Provider**: An external SMS gateway service used to send one-time passwords to phone numbers
- **JWT_Manager**: The backend component that creates, validates, and refreshes JSON Web Tokens (access and refresh tokens)
- **Security_Filter**: The Spring Security filter chain that intercepts HTTP requests and enforces authentication/authorization rules
- **Token_Store**: The client-side persistent storage (platform-specific: SharedPreferences on Android, UserDefaults on iOS) that holds JWT tokens across app sessions
- **Auth_Screen**: The Compose Multiplatform screen where users enter their phone number or tap Google Sign-In
- **OTP_Screen**: The Compose Multiplatform screen where users enter the OTP code sent to their phone
- **Splash_Screen**: The initial screen shown on app launch that checks for an existing session and routes accordingly
- **Auth_ViewModel**: The ViewModel managing authentication UI state and coordinating use cases on the frontend
- **CORS_Config**: The backend configuration that defines allowed origins, methods, and headers for cross-origin requests
- **User_Role**: An enum value assigned to each user — either CUSTOMER or ARTIST
- **Access_Token**: A short-lived JWT used to authenticate API requests
- **Refresh_Token**: A long-lived JWT used to obtain a new Access_Token without re-authentication

## Requirements

### Requirement 1: Phone Number OTP Request

**User Story:** As a customer, I want to receive an OTP on my phone number, so that I can verify my identity and log in securely.

#### Acceptance Criteria

1. WHEN a user submits a valid 10-digit Indian phone number, THE Auth_Service SHALL send a 6-digit OTP to that phone number via the OTP_Provider
2. WHEN a user submits a phone number with fewer or more than 10 digits, THE Auth_Screen SHALL display a validation error message without making a network request
3. IF the OTP_Provider fails to deliver the OTP, THEN THE Auth_Service SHALL return an error response with a descriptive message
4. WHEN an OTP is sent, THE Auth_Service SHALL set an expiry of 5 minutes on that OTP
5. THE Auth_Screen SHALL display a loading indicator while the OTP request is in progress

### Requirement 2: OTP Verification and Login

**User Story:** As a customer, I want to verify the OTP I received, so that I can complete login and access the app.

#### Acceptance Criteria

1. WHEN a user submits a valid 6-digit OTP that matches the sent OTP and has not expired, THE Auth_Service SHALL authenticate the user and return an Access_Token and a Refresh_Token
2. WHEN a user submits an incorrect OTP, THE Auth_Service SHALL return an error indicating the OTP is invalid
3. WHEN a user submits an OTP after the 5-minute expiry window, THE Auth_Service SHALL return an error indicating the OTP has expired
4. WHEN the OTP is verified for a phone number that does not have an existing user record, THE Auth_Service SHALL create a new user with the CUSTOMER role
5. WHEN the OTP is verified for a phone number that already has a user record, THE Auth_Service SHALL return tokens for the existing user without creating a duplicate
6. THE OTP_Screen SHALL allow the user to request a new OTP after a 30-second cooldown period
7. THE OTP_Screen SHALL display a countdown timer showing the remaining cooldown time

### Requirement 3: Google Sign-In

**User Story:** As a customer, I want to sign in with my Google account, so that I can log in without entering a phone number.

#### Acceptance Criteria

1. WHEN a user taps the Google Sign-In button, THE Auth_Screen SHALL initiate the platform-native Google Sign-In flow
2. WHEN the Google Sign-In flow completes with a valid ID token, THE Auth_Screen SHALL send the Google ID token to the Auth_Service
3. WHEN the Auth_Service receives a valid Google ID token, THE Auth_Service SHALL verify the token with Google's servers and return an Access_Token and a Refresh_Token
4. IF the Google ID token is invalid or expired, THEN THE Auth_Service SHALL return an error response
5. WHEN the Google ID token is verified for an email that does not have an existing user record, THE Auth_Service SHALL create a new user with the CUSTOMER role, populating name and email from the Google profile
6. WHEN the Google ID token is verified for an email that already has a user record, THE Auth_Service SHALL return tokens for the existing user

### Requirement 4: JWT Token Management

**User Story:** As a developer, I want the system to use JWT access and refresh tokens, so that API requests are authenticated statelessly.

#### Acceptance Criteria

1. THE JWT_Manager SHALL generate Access_Tokens with a 15-minute expiry
2. THE JWT_Manager SHALL generate Refresh_Tokens with a 7-day expiry
3. THE JWT_Manager SHALL include the user ID and User_Role in the Access_Token claims
4. WHEN a valid Refresh_Token is submitted to the token refresh endpoint, THE Auth_Service SHALL return a new Access_Token
5. WHEN an expired or invalid Refresh_Token is submitted, THE Auth_Service SHALL return a 401 Unauthorized response
6. THE Access_Token SHALL be signed using HMAC-SHA256 with a server-side secret key

### Requirement 5: Session Persistence

**User Story:** As a customer, I want to stay logged in across app restarts, so that I do not have to re-authenticate every time I open the app.

#### Acceptance Criteria

1. WHEN authentication succeeds (via OTP or Google Sign-In), THE Token_Store SHALL persist the Access_Token and Refresh_Token to platform-specific secure storage
2. WHEN the app launches, THE Splash_Screen SHALL check the Token_Store for an existing valid session
3. WHEN a valid Access_Token or Refresh_Token exists in the Token_Store, THE Splash_Screen SHALL navigate directly to the Home screen
4. WHEN no tokens exist in the Token_Store, THE Splash_Screen SHALL navigate to the Auth_Screen
5. WHEN the stored Access_Token has expired but a valid Refresh_Token exists, THE Token_Store SHALL silently refresh the Access_Token before navigating to the Home screen

### Requirement 6: Authenticated API Requests

**User Story:** As a developer, I want all protected API requests to include the access token, so that the backend can verify the caller's identity.

#### Acceptance Criteria

1. THE ApiClient SHALL attach the Access_Token as a Bearer token in the Authorization header of every request to protected endpoints
2. WHEN the ApiClient receives a 401 response, THE ApiClient SHALL attempt to refresh the Access_Token using the Refresh_Token and retry the original request once
3. IF the token refresh also fails with a 401, THEN THE ApiClient SHALL clear the Token_Store and navigate the user to the Auth_Screen

### Requirement 7: Spring Security Configuration

**User Story:** As a developer, I want the backend to enforce authentication on protected endpoints, so that unauthenticated requests are rejected.

#### Acceptance Criteria

1. THE Security_Filter SHALL permit unauthenticated access to the authentication endpoints (/auth/send-otp, /auth/verify-otp, /auth/google, /auth/refresh)
2. THE Security_Filter SHALL permit unauthenticated access to the H2 console path (/h2-console/**)
3. THE Security_Filter SHALL require a valid Access_Token for all other API endpoints
4. WHEN a request to a protected endpoint lacks a valid Access_Token, THE Security_Filter SHALL return a 401 Unauthorized response
5. THE Security_Filter SHALL extract the user ID and User_Role from the Access_Token and make them available to controllers

### Requirement 8: CORS Configuration

**User Story:** As a developer, I want the backend to have proper CORS configuration, so that the frontend can make API requests without being blocked by browser policies.

#### Acceptance Criteria

1. THE CORS_Config SHALL allow requests from configured frontend origins
2. THE CORS_Config SHALL allow GET, POST, PUT, DELETE, and OPTIONS HTTP methods
3. THE CORS_Config SHALL allow Authorization, Content-Type, and Accept headers
4. THE CORS_Config SHALL allow credentials in cross-origin requests

### Requirement 9: Role-Based Access Control

**User Story:** As a developer, I want the system to distinguish between Customer and Artist roles, so that role-specific features can be gated appropriately.

#### Acceptance Criteria

1. THE Auth_Service SHALL assign the CUSTOMER role to users who register via phone OTP or Google Sign-In through the Auth_Screen
2. THE Auth_Service SHALL assign the ARTIST role to users who complete the artist onboarding flow
3. THE Security_Filter SHALL support restricting specific endpoints to users with a particular User_Role
4. THE Access_Token SHALL contain the User_Role claim so that both backend and frontend can determine the user's role

### Requirement 10: Logout

**User Story:** As a customer, I want to log out of the app, so that my session is terminated and my tokens are invalidated.

#### Acceptance Criteria

1. WHEN a user triggers logout, THE Token_Store SHALL remove all stored tokens from the device
2. WHEN a user triggers logout, THE Auth_ViewModel SHALL navigate the user to the Auth_Screen
3. WHEN a user triggers logout, THE Auth_Service SHALL invalidate the user's Refresh_Token on the server side

### Requirement 11: Auth Screen Compilation Error Fix

**User Story:** As a developer, I want the auth screen to compile without errors, so that the app builds and runs correctly.

#### Acceptance Criteria

1. THE Auth_Screen SHALL resolve the Res.drawable.india_flag_icon resource access error so that the flag icon renders correctly
2. THE Auth_Screen SHALL resolve the Res.drawable.ic_google resource access error so that the Google icon renders correctly
3. THE Auth_Screen SHALL replace deprecated Divider composable calls with HorizontalDivider
