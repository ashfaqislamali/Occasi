# Requirements Document

## Introduction

This feature introduces a complete Artist Dashboard panel with an independent artist authentication system. Artists and Users (customers) are entirely separate entities with no shared auth, no linking, and no role fields connecting them. The HennaArtist entity gains a passwordHash field and its own JWT-based email+password authentication via dedicated `/artist-auth` endpoints. The customer auth system (OTP + Google Sign-In via the User entity) remains completely untouched. The app gains new screens for artist login, updated onboarding with email/phone verification and password setup, an artist dashboard with booking management, an artist profile screen, and session-aware routing that checks for both customer and artist sessions independently.

## Glossary

- **Artist_Auth_System**: The independent authentication system for artists, using email + password credentials against the HennaArtist entity, producing artist-specific JWT tokens via `/artist-auth` endpoints
- **Artist_Login_Screen**: The new screen where returning artists enter their email and password to authenticate, with a link to register as a new artist
- **Artist_Dashboard**: The dedicated panel shown to authenticated artists, containing a top bar with artist name, profile icon, and "Switch to User Account" button, plus tab-based booking sections
- **Artist_Profile_Screen**: The screen accessible from the dashboard showing the artist's name, email, phone, city, and portfolio images
- **Artist_Token_Store**: A separate token storage mechanism (distinct from the customer TokenStore) that persists artist JWT tokens and artist metadata (artistId, name, email)
- **Booking_Manager**: The component within the Artist_Dashboard responsible for fetching, categorizing, and displaying bookings where the authenticated artist is the service provider
- **Customer_Auth_Screen**: The existing authentication screen for customers (OTP + Google Sign-In), which gains a "Continue as Artist" navigation button
- **HennaArtist**: The backend entity representing a registered artist with id, name, email, mobileNumber, cityName, location, passwordHash, portfolioImages, and designs — completely independent from the User entity
- **User**: The existing backend entity representing an authenticated customer with id, name, email, mobileNumber, role, and googleId — remains completely untouched by this feature
- **Backend_API**: The Spring Boot REST API serving all endpoints
- **Onboarding_System**: The KMP Compose frontend onboarding flow that registers new artists, now including email verification, phone verification, and password setup
- **Splash_Router**: The logic in the splash screen that checks for active artist sessions and customer sessions independently to determine navigation target
- **Booking**: The existing backend entity representing a service booking with a user (customer), artist, design, status, scheduled date, and payment info
- **BookingStatus**: The existing enum of booking states: PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED

## Requirements

### Requirement 1: Customer Auth Screen — Artist Entry Point

**User Story:** As an artist, I want a "Continue as Artist" button on the customer login screen, so that I can navigate to the artist login flow without confusion.

#### Acceptance Criteria

1. THE Customer_Auth_Screen SHALL display a "Continue as Artist" button below the existing customer login options
2. WHEN the artist taps "Continue as Artist", THE Customer_Auth_Screen SHALL navigate to the Artist_Login_Screen
3. THE Customer_Auth_Screen SHALL retain all existing customer authentication functionality (OTP and Google Sign-In) without any modifications

### Requirement 2: Artist Login Screen

**User Story:** As a returning artist, I want to log in with my email and password, so that I can access my dashboard securely.

#### Acceptance Criteria

1. THE Artist_Login_Screen SHALL display an email input field, a password input field, and a "Login" button
2. THE Artist_Login_Screen SHALL display a "Register as Artist" or "New Artist? Register here" link below the login form
3. WHEN the artist taps "Login" with valid email and password, THE Artist_Auth_System SHALL send a POST request to /artist-auth/login with the email and password
4. WHEN the Backend_API returns a successful authentication response with artist JWT tokens, THE Artist_Login_Screen SHALL persist the tokens in the Artist_Token_Store and navigate to the Artist_Dashboard
5. IF the Backend_API returns an authentication error (invalid email or wrong password), THEN THE Artist_Login_Screen SHALL display the error message inline without navigating away
6. WHEN the artist taps "Register as Artist", THE Artist_Login_Screen SHALL navigate to the Onboarding_System registration screen
7. THE Artist_Login_Screen SHALL validate that the email field is non-empty and the password field is non-empty before sending the login request

### Requirement 3: Artist Authentication Backend Endpoints

**User Story:** As a developer, I want dedicated artist auth endpoints separate from customer auth, so that the two authentication systems remain independent.

#### Acceptance Criteria

1. THE Backend_API SHALL expose a POST /artist-auth/login endpoint that accepts email and password, validates credentials against the HennaArtist entity's passwordHash, and returns artist JWT tokens (accessToken and refreshToken)
2. THE Backend_API SHALL expose a POST /artist-auth/refresh endpoint that accepts a refresh token and returns a new artist access token
3. THE Backend_API SHALL expose a POST /artist-auth/logout endpoint that invalidates the artist's refresh token
4. THE Backend_API SHALL add a passwordHash field to the HennaArtist entity for storing bcrypt-hashed passwords
5. WHEN the POST /artist-auth/login endpoint receives an email that does not match any HennaArtist record, THE Backend_API SHALL return a 401 status code with a descriptive error message
6. WHEN the POST /artist-auth/login endpoint receives a correct email but incorrect password, THE Backend_API SHALL return a 401 status code with a descriptive error message
7. THE Backend_API SHALL generate artist JWT tokens with the artistId in the claims (not a userId), using the same HMAC-SHA256 signing key as the customer JwtService
8. THE Backend_API SHALL permit /artist-auth/** endpoints without requiring authentication in the SecurityConfig
9. THE Backend_API SHALL store artist refresh tokens in a dedicated ArtistRefreshToken entity (separate from the customer RefreshToken entity)

### Requirement 4: Artist Registration (Updated Onboarding)

**User Story:** As a new artist, I want to register with my details, verify my email and phone, and set a password, so that I can create a secure account and start using the dashboard.

#### Acceptance Criteria

1. THE Onboarding_System SHALL retain the existing registration fields: full name, phone number, email, and portfolio images
2. THE Onboarding_System SHALL add a password input field (with confirmation) to the registration form
3. THE Onboarding_System SHALL add an email verification step that sends an OTP to the provided email address and requires the artist to enter the OTP before proceeding
4. THE Onboarding_System SHALL add a phone number verification step that sends an OTP to the provided phone number and requires the artist to enter the OTP before proceeding
5. THE Backend_API SHALL expose a POST /artist-auth/send-email-otp endpoint that generates and sends a 6-digit OTP to the provided email address
6. THE Backend_API SHALL expose a POST /artist-auth/verify-email-otp endpoint that validates the submitted OTP against the stored OTP for that email
7. THE Backend_API SHALL expose a POST /artist-auth/send-phone-otp endpoint that generates and sends a 6-digit OTP to the provided phone number
8. THE Backend_API SHALL expose a POST /artist-auth/verify-phone-otp endpoint that validates the submitted OTP against the stored OTP for that phone
9. WHEN the artist completes all verification steps and submits the registration form, THE Backend_API SHALL hash the password using bcrypt and store it in the HennaArtist entity's passwordHash field
10. WHEN artist registration succeeds, THE Backend_API SHALL return artist JWT tokens (accessToken and refreshToken) along with the artist profile data
11. WHEN the Onboarding_System receives a successful registration response with tokens, THE Onboarding_System SHALL persist the tokens in the Artist_Token_Store and navigate directly to the Artist_Dashboard
12. THE Onboarding_System SHALL clear the navigation back stack when navigating to the Artist_Dashboard so the artist cannot navigate back to onboarding screens
13. IF an artist registers with an email that already belongs to an existing HennaArtist, THEN THE Backend_API SHALL return a 409 status code with a descriptive error message
14. THE Onboarding_System SHALL validate that the password is at least 8 characters long before submitting the registration

### Requirement 5: App Startup Routing

**User Story:** As a returning artist, I want the app to route me directly to my dashboard on startup, so that I do not need to log in every time.

#### Acceptance Criteria

1. WHEN the app launches, THE Splash_Router SHALL first check the Artist_Token_Store for an active artist session (valid artist JWT)
2. WHEN the Artist_Token_Store contains a valid artist access token or a valid artist refresh token, THE Splash_Router SHALL navigate to the Artist_Dashboard
3. WHEN the Artist_Token_Store has no valid artist session, THE Splash_Router SHALL check the customer TokenStore for an active customer session
4. WHEN the customer TokenStore contains a valid customer session, THE Splash_Router SHALL navigate to the customer Home screen
5. WHEN neither the Artist_Token_Store nor the customer TokenStore contains a valid session, THE Splash_Router SHALL navigate to the Customer_Auth_Screen (which has the "Continue as Artist" button)
6. IF the artist's access token has expired but a valid artist refresh token exists, THEN THE Splash_Router SHALL attempt to refresh the artist token via POST /artist-auth/refresh before navigating to the Artist_Dashboard

### Requirement 6: Artist Dashboard Layout

**User Story:** As an artist, I want a dedicated dashboard with a top bar and booking sections, so that I can manage my appointments efficiently.

#### Acceptance Criteria

1. THE Artist_Dashboard SHALL display a top bar containing the artist's name, a profile icon, and a "Switch to User Account" button
2. WHEN the artist taps the profile icon in the top bar, THE Artist_Dashboard SHALL navigate to the Artist_Profile_Screen
3. WHEN the artist taps "Switch to User Account", THE Artist_Dashboard SHALL clear the Artist_Token_Store and navigate to the Customer_Auth_Screen
4. THE Artist_Dashboard SHALL organize bookings into three tab-based categories: Today's/Ongoing, Upcoming, and Past/Completed
5. THE Artist_Dashboard SHALL use a tab-based layout to switch between the three booking categories
6. THE Artist_Dashboard SHALL fetch the artist's name from the Artist_Token_Store for display in the top bar

### Requirement 7: Artist Booking Retrieval

**User Story:** As an artist, I want to see all bookings where I am the service provider, so that I can track my appointments.

#### Acceptance Criteria

1. THE Backend_API SHALL provide a GET /bookings/artist/{artistId} endpoint that returns all bookings where the specified artist is the service provider
2. THE Backend_API SHALL require a valid artist JWT token to access the GET /bookings/artist/{artistId} endpoint
3. WHEN the Artist_Dashboard loads, THE Booking_Manager SHALL fetch bookings using the authenticated artist's artistId from the Artist_Token_Store
4. THE Booking_Manager SHALL categorize fetched bookings into three groups based on scheduledDateTime and bookingStatus:
   - Today's/Ongoing: bookings with scheduledDateTime on the current date, or bookingStatus of IN_PROGRESS
   - Upcoming: bookings with scheduledDateTime after the current date and bookingStatus of PENDING or CONFIRMED
   - Past/Completed: bookings with bookingStatus of COMPLETED or CANCELLED, or scheduledDateTime before the current date with a terminal status
5. THE Backend_API SHALL return bookings sorted by scheduledDateTime in descending order
6. IF the artist has zero bookings, THEN THE Booking_Manager SHALL display an empty state message for each category
7. IF the artistId does not correspond to an existing HennaArtist, THEN THE Backend_API SHALL return a 404 status code with a descriptive error message

### Requirement 8: Booking Card Display

**User Story:** As an artist, I want each booking to show relevant details at a glance, so that I can quickly understand my schedule.

#### Acceptance Criteria

1. THE Artist_Dashboard SHALL display each booking as a card showing: customer name, design name, scheduled date and time, booking status, and price
2. THE Artist_Dashboard SHALL display a color-coded status indicator on each booking card matching the existing BookingStatusIndicator component style
3. WHEN the artist taps a booking card, THE Artist_Dashboard SHALL navigate to the existing BookingDetailView screen for that booking

### Requirement 9: Artist Profile Screen

**User Story:** As an artist, I want to view my profile information and portfolio from the dashboard, so that I can see what customers see about me.

#### Acceptance Criteria

1. THE Artist_Profile_Screen SHALL display the artist's name, email, phone number, and city
2. THE Artist_Profile_Screen SHALL display the artist's portfolio images in a grid layout
3. WHEN the artist has zero portfolio images, THE Artist_Profile_Screen SHALL display a placeholder message indicating no portfolio images have been uploaded
4. THE Artist_Profile_Screen SHALL provide a back navigation button to return to the Artist_Dashboard
5. THE Artist_Profile_Screen SHALL fetch the artist's data from GET /henna-artists/{artistId} using the artistId stored in the Artist_Token_Store

### Requirement 10: Artist Token Storage

**User Story:** As a developer, I want artist tokens stored separately from customer tokens, so that the two auth systems remain independent and switching between them is clean.

#### Acceptance Criteria

1. THE Artist_Token_Store SHALL persist artist access tokens, artist refresh tokens, artistId, artist name, and artist email independently from the customer TokenStore
2. THE Artist_Token_Store SHALL provide methods to save, retrieve, and clear artist tokens without affecting customer tokens in the TokenStore
3. WHEN the artist logs out or taps "Switch to User Account", THE Artist_Token_Store SHALL clear all artist-specific data without affecting any customer session data in the TokenStore
4. THE Artist_Token_Store SHALL use the same platform storage mechanism as the customer TokenStore (SharedPreferences on Android, NSUserDefaults on iOS) but with distinct storage keys

### Requirement 11: Navigation Screen Entries

**User Story:** As a developer, I want new screen entries in the navigation system for artist-specific screens, so that the app can route to them correctly.

#### Acceptance Criteria

1. THE Screen sealed class SHALL include new entries for: ArtistLogin, ArtistDashboard, and ArtistProfile
2. THE AppNavigator SHALL support navigation to and from all new artist screens using the existing navigateTo and goBack mechanisms
3. WHEN navigating from the Artist_Dashboard to the Customer_Auth_Screen via "Switch to User Account", THE AppNavigator SHALL clear the back stack so the artist cannot navigate back to the dashboard without re-authenticating
