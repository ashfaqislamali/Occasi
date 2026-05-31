# Requirements Document

## Introduction

Restructure the artist onboarding flow into a secure 3-step process, add portfolio management to the artist dashboard, and create a shared full-screen image viewer used across the application. The key changes are:

1. Onboarding is split into 3 steps: info → image selection → verification + registration
2. Image uploads happen AFTER registration with JWT authentication
3. Portfolio images are capped at 6 per artist (enforced on frontend and backend)
4. Artists can manage their portfolio and cover image from the dashboard
5. A shared image viewer is available throughout the app for viewing any image full-screen

## Glossary

- **Onboarding_Flow**: The multi-step UI wizard that guides a new henna artist through registration
- **Step_1_Info**: "Your Information" screen — collects personal and business details
- **Step_2_Images**: "Upload Portfolio Images" screen — artist selects portfolio images (actual upload happens after registration)
- **Step_3_Verify**: "Verify" screen — email/phone OTP verification, then registration with progress indicator
- **Image_Upload_Endpoint**: Backend REST endpoint at `/api/images/upload` — authenticated, stores files in S3
- **Portfolio_Image**: A henna design image uploaded by an artist, stored in AWS S3, max 6 per artist
- **Cover_Image**: A single hero image for the artist's profile, separate from portfolio images, not counted in the 6-image limit
- **JWT_Token**: JSON Web Token issued upon successful artist registration
- **Artist_Registration_API**: Backend endpoint at `/artist-auth/register`
- **Portfolio_Endpoint**: Backend endpoint to associate S3 URLs with an artist's profile (new)
- **Image_Viewer**: A shared full-screen image viewer component used across the app
- **Portfolio_Image_Limit**: Maximum of 6 portfolio images per artist
- **OTP_Cooldown**: 60-second minimum interval between OTP resend requests

## Requirements

### Requirement 1: Three-Step Onboarding UI Structure

**User Story:** As a new henna artist, I want the onboarding process split into clear steps, so that I can complete registration without feeling overwhelmed.

#### Acceptance Criteria

1. THE Onboarding_Flow SHALL present exactly three sequential steps: Step_1_Info, Step_2_Images, and Step_3_Verify
2. WHEN the artist completes Step_1_Info with valid data, THE Onboarding_Flow SHALL navigate to Step_2_Images
3. WHEN the artist has selected at least one image in Step_2_Images, THE Onboarding_Flow SHALL allow navigation to Step_3_Verify
4. WHEN the artist is on Step_2_Images or Step_3_Verify, THE Onboarding_Flow SHALL allow navigating back to the previous step while preserving all entered data and selected images
5. THE Onboarding_Flow SHALL display a step progress indicator showing the current step out of 3

### Requirement 2: Artist Information Collection (Step 1 — "Your Information")

**User Story:** As a new henna artist, I want to enter my personal and business information in a dedicated step.

#### Acceptance Criteria

1. THE Step_1_Info SHALL collect the following required fields: full name, email address, phone number, password, and confirm password
2. THE Step_1_Info SHALL collect the following optional fields: city, pricing tier for simple, mid, complex, and bridal designs
3. WHEN the artist attempts to proceed, THE Onboarding_Flow SHALL validate: email format, 10-digit phone number, minimum 8-character password, password confirmation match
4. IF validation fails, THEN specific error messages SHALL be displayed per field and navigation to Step_2_Images SHALL be blocked

### Requirement 3: Portfolio Image Selection (Step 2 — "Upload Portfolio Images")

**User Story:** As a new henna artist, I want to select my portfolio images in a dedicated step with clear feedback on limits.

#### Acceptance Criteria

1. THE Step_2_Images SHALL allow the artist to select between 1 and 6 portfolio images from the device gallery (no camera)
2. WHEN the artist has selected 6 images, THE Step_2_Images SHALL disable the image picker and display "Maximum 6 images reached"
3. THE Step_2_Images SHALL display a preview grid of selected images, each with a remove button
4. THE Step_2_Images SHALL display an image counter (e.g., "3/6 images")
5. WHEN the artist attempts to proceed with zero images selected, THE Onboarding_Flow SHALL display an error and prevent navigation to Step_3_Verify

### Requirement 4: Verification, Registration & Upload (Step 3 — "Verify")

**User Story:** As a new henna artist, I want to verify my identity, register, and have my images uploaded automatically.

#### Acceptance Criteria

1. WHEN the artist arrives at Step_3_Verify, THE Onboarding_Flow SHALL send an OTP to the provided email address
2. THE Onboarding_Flow SHALL NOT resend an OTP if one was already sent within the last 60 seconds (OTP_Cooldown)
3. WHEN the artist enters a valid email OTP, THE Onboarding_Flow SHALL send an OTP to the provided phone number
4. WHEN the artist enters a valid phone OTP, a "Register" button SHALL become active
5. WHEN the artist taps "Register", THE Onboarding_Flow SHALL:
   a. Display a themed progress indicator with text "Registering..."
   b. Call the Artist_Registration_API with all info from Step_1_Info (excluding images)
   c. On success, store the JWT_Token
   d. Transition progress text to "Uploading portfolio..."
   e. Upload each selected image to Image_Upload_Endpoint with the JWT_Token
   f. Call the Portfolio_Endpoint to associate S3 URLs with the artist profile
   g. Navigate to the artist dashboard
6. IF registration or any upload fails, THE Onboarding_Flow SHALL display the error and allow retry

### Requirement 5: Backend Portfolio Image Limit Enforcement

**User Story:** As a platform operator, I want the backend to enforce a maximum of 6 portfolio images per artist.

#### Acceptance Criteria

1. THE Image_Upload_Endpoint SHALL reject upload requests from an artist who already has 6 Portfolio_Images, returning HTTP 400 with message "Maximum portfolio image limit of 6 reached"
2. THE Portfolio_Endpoint SHALL reject requests that would bring the artist's total portfolio count above 6, returning HTTP 400
3. THE Cover_Image SHALL NOT count toward the Portfolio_Image_Limit

### Requirement 6: Revert Image Upload Endpoint to Authenticated Access

**User Story:** As a platform operator, I want the image upload endpoint to require authentication.

#### Acceptance Criteria

1. THE Security_Filter_Chain SHALL require a valid JWT_Token for all requests to `/api/images/**`
2. WHEN a request to `/api/images/**` lacks a valid JWT_Token, THE server SHALL respond with HTTP 401 Unauthorized

### Requirement 7: Artist Dashboard — Portfolio Management

**User Story:** As a registered henna artist, I want to add more portfolio images from my dashboard if I uploaded fewer than 6 during onboarding.

#### Acceptance Criteria

1. IF the artist has fewer than 6 portfolio images, THE dashboard portfolio section SHALL display a "+" (add) button
2. WHEN the artist taps "+", THE app SHALL open the gallery picker allowing selection of images up to the remaining quota (6 minus current count)
3. WHEN images are selected, THE app SHALL upload them to Image_Upload_Endpoint with the artist's JWT_Token and call the Portfolio_Endpoint to associate them
4. WHEN the artist has exactly 6 portfolio images, THE "+" button SHALL NOT be displayed

### Requirement 8: Artist Dashboard — Cover Image Management

**User Story:** As a registered henna artist, I want to view and change my cover image from my dashboard.

#### Acceptance Criteria

1. WHEN the artist taps their cover image on the dashboard, THE app SHALL display an alert dialog with two options: "View Cover Image" and "Edit Cover Image"
2. WHEN "View Cover Image" is selected, THE app SHALL open the Image_Viewer showing the current cover image full-screen
3. WHEN "Edit Cover Image" is selected, THE app SHALL open the gallery picker (no camera)
4. WHEN a new image is selected, THE app SHALL upload it to Image_Upload_Endpoint, then update the artist's cover image URL via a backend endpoint
5. THE Cover_Image SHALL NOT count toward the Portfolio_Image_Limit of 6

### Requirement 9: Artist Dashboard — Edit Pricing

**User Story:** As a registered henna artist, I want to update my pricing tiers from my dashboard, so that I can adjust rates as my skills and demand change.

#### Acceptance Criteria

1. THE artist dashboard starting price card SHALL display a pencil/edit icon
2. WHEN the artist taps the edit icon, THE app SHALL open a bottom sheet containing editable fields for all four pricing tiers: Simple, Mid, Complex, and Bridal
3. THE bottom sheet SHALL pre-populate fields with the artist's current pricing values (empty if not set)
4. THE bottom sheet SHALL display an "Update" button at the bottom
5. WHEN the artist taps "Update", THE app SHALL validate that all non-empty pricing values are positive integers
6. IF validation passes, THE app SHALL call `PUT /artist-auth/pricing` with the updated tiers, authenticated with the artist's JWT_Token
7. UPON successful response, THE bottom sheet SHALL dismiss and the dashboard SHALL reflect the updated starting price
8. IF any pricing value is invalid, THE bottom sheet SHALL display an inline error and prevent submission

### Requirement 10: Shared Full-Screen Image Viewer

**User Story:** As any user of the app, I want to view images in a full-screen viewer when I tap on them.

#### Acceptance Criteria

1. THE Image_Viewer SHALL display a single image full-screen with no editing or modification options
2. THE Image_Viewer SHALL be dismissible by tapping a close/back button or swiping down
3. THE Image_Viewer SHALL be a shared component reusable across the application
4. THE Image_Viewer SHALL be wired to the following locations:
   a. Artist dashboard — tapping any portfolio image opens it in the viewer
   b. Artist dashboard — "View Cover Image" option opens it in the viewer
   c. Artist profile (customer view) — tapping any portfolio image opens it in the viewer
   d. Artist profile (customer view) — tapping the cover/hero image opens it in the viewer
5. THE Image_Viewer SHALL support loading images from both local URIs and remote S3 URLs

### Requirement 11: Artist Forgot Password Flow

**User Story:** As a henna artist who forgot my password, I want to reset it using my verified email, so that I can regain access to my account.

#### Acceptance Criteria

1. THE artist login screen SHALL display a "Forgot Password?" link
2. WHEN the artist taps "Forgot Password?", THE app SHALL navigate to a password reset screen asking for the artist's registered email address
3. WHEN the artist submits their email, THE backend SHALL send an OTP to that email address (using the existing email OTP system)
4. THE OTP_Cooldown (60 seconds) SHALL apply to password reset OTP resend requests
5. WHEN the artist enters a valid OTP, THE app SHALL display fields for "New Password" and "Confirm New Password"
6. THE new password SHALL meet the same validation rules as registration (minimum 8 characters, confirmation match)
7. WHEN the artist submits a valid new password, THE backend SHALL hash it and replace the existing password_hash for that artist
8. UPON successful password reset, THE app SHALL navigate to the login screen with a success message "Password reset successfully. Please log in."
9. IF the submitted email does not belong to any registered artist, THE backend SHALL return a generic message "If this email is registered, an OTP has been sent" (to prevent email enumeration)

### Requirement 12: Frontend OTP Cooldown

**User Story:** As a platform operator, I want the frontend to prevent rapid OTP resending to reduce abuse.

#### Acceptance Criteria

1. AFTER an OTP is sent, THE "Resend OTP" button SHALL be disabled for 60 seconds
2. WHILE the cooldown is active, THE Onboarding_Flow SHALL display a countdown timer (e.g., "Resend in 45s")
3. WHEN the cooldown expires, THE "Resend OTP" button SHALL become active again
4. THE OTP_Cooldown SHALL apply to all OTP flows: onboarding verification, and password reset
