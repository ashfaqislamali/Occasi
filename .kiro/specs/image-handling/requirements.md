# Requirements Document

## Introduction

This specification defines the image handling capabilities for the Occasi marketplace. The system currently uses placeholder URLs (picsum.photos, Unsplash) for all images and has no upload capability. This feature introduces Firebase Storage integration on the backend, a multipart image upload endpoint, frontend image picking and compression via KMP expect/actual, upload progress tracking, and wiring image uploads into the artist onboarding flow. The goal is to replace placeholder images with real user-uploaded content served through Firebase Storage's CDN.

## Glossary

- **Image_Upload_Service**: The Spring Boot backend service responsible for receiving image files, validating them, uploading them to Firebase Storage, and returning public URLs.
- **Image_Picker**: The KMP expect/actual component that allows users to select images from the device gallery or camera on Android and iOS.
- **Image_Compressor**: The KMP expect/actual component that compresses images on the client before upload to reduce file size and bandwidth usage.
- **Upload_Endpoint**: The `POST /api/images/upload` REST endpoint that accepts multipart file uploads and returns Firebase Storage URLs.
- **Firebase_Storage_Client**: The backend component that uses the Firebase Admin SDK to upload files to Firebase Storage and generate public download URLs.
- **Upload_Progress_Tracker**: The frontend component that monitors and reports upload progress percentage to the UI layer.
- **Onboarding_ViewModel**: The ViewModel managing artist onboarding state, which orchestrates image upload during profile submission.
- **Data_Seeder**: The Spring Boot configuration class that seeds initial data into the database on startup.
- **Coil_Image_Loader**: The Coil3 library used in the KMP Compose frontend for loading, displaying, and caching images.

## Requirements

### Requirement 1: Firebase Storage Backend Integration

**User Story:** As a backend developer, I want the Spring Boot application to integrate with Firebase Storage via the Admin SDK, so that uploaded images are stored in a scalable cloud service with CDN delivery.

#### Acceptance Criteria

1. WHEN the Spring Boot application starts, THE Image_Upload_Service SHALL initialize the Firebase Admin SDK using a service account credentials file referenced in `application.properties`.
2. THE Image_Upload_Service SHALL store the Firebase Storage bucket name as a configurable property in `application.properties`.
3. IF the Firebase service account credentials file is missing or invalid, THEN THE Image_Upload_Service SHALL log a descriptive error message and fail application startup.
4. THE Firebase_Storage_Client SHALL upload files to the configured Firebase Storage bucket under an `images/` prefix path.
5. WHEN a file is uploaded to Firebase Storage, THE Firebase_Storage_Client SHALL generate a public download URL for the uploaded file and return the URL as a string.

### Requirement 2: Image Upload Endpoint

**User Story:** As a frontend developer, I want a backend endpoint that accepts image file uploads and returns a public URL, so that the mobile app can upload images and reference them by URL.

#### Acceptance Criteria

1. THE Upload_Endpoint SHALL accept HTTP POST requests at the path `/api/images/upload` with a multipart file in the `file` form field.
2. WHEN a valid image file is received, THE Upload_Endpoint SHALL delegate to the Firebase_Storage_Client to store the file and return a JSON response containing the public URL in the format `{"imageUrl": "<url>"}`.
3. THE Upload_Endpoint SHALL generate a unique filename for each uploaded file using a UUID prefix to prevent filename collisions.
4. WHEN the uploaded file exceeds 5 MB in size, THE Upload_Endpoint SHALL reject the request with HTTP 400 and a JSON error message `{"error": "File size exceeds the 5 MB limit"}`.
5. WHEN the uploaded file has a content type other than `image/jpeg`, `image/png`, or `image/webp`, THE Upload_Endpoint SHALL reject the request with HTTP 400 and a JSON error message `{"error": "Unsupported image format. Supported formats: JPEG, PNG, WebP"}`.
6. WHEN the uploaded file is empty or the `file` field is missing, THE Upload_Endpoint SHALL reject the request with HTTP 400 and a JSON error message `{"error": "No image file provided"}`.
7. THE Upload_Endpoint SHALL require a valid JWT access token in the Authorization header (authenticated users only).
8. IF Firebase Storage upload fails, THEN THE Upload_Endpoint SHALL return HTTP 500 with a JSON error message `{"error": "Failed to upload image. Please try again."}`.

### Requirement 3: Frontend Image Picker

**User Story:** As an artist, I want to select images from my device gallery or camera, so that I can upload portfolio images during onboarding.

#### Acceptance Criteria

1. THE Image_Picker SHALL be implemented using KMP expect/actual declarations with platform-specific implementations for Android and iOS.
2. WHEN invoked on Android, THE Image_Picker SHALL use the platform photo picker to allow the user to select a single image from the gallery.
3. WHEN invoked on iOS, THE Image_Picker SHALL use PHPickerViewController to allow the user to select a single image from the photo library.
4. WHEN the user selects an image, THE Image_Picker SHALL return the image data as a ByteArray to the common KMP layer.
5. WHEN the user cancels the image selection, THE Image_Picker SHALL return null without displaying an error.
6. THE Image_Picker SHALL request only the minimum required permissions for photo library access on each platform.

### Requirement 4: Frontend Image Compression

**User Story:** As a user, I want images to be compressed before upload, so that uploads are faster and consume less bandwidth and storage.

#### Acceptance Criteria

1. THE Image_Compressor SHALL be implemented using KMP expect/actual declarations with platform-specific implementations for Android and iOS.
2. WHEN an image ByteArray is provided, THE Image_Compressor SHALL compress the image to JPEG format with a target quality that keeps the output under 1 MB.
3. WHEN the original image is already under 1 MB, THE Image_Compressor SHALL return the original image data without recompression.
4. WHEN an image has dimensions exceeding 2048 pixels on either axis, THE Image_Compressor SHALL scale the image down proportionally so that the longest side is 2048 pixels before compression.
5. IF compression fails due to an unsupported or corrupt image format, THEN THE Image_Compressor SHALL return null and the calling code SHALL display an error message to the user.

### Requirement 5: Upload Progress Tracking

**User Story:** As an artist uploading portfolio images, I want to see upload progress for each image, so that I know the upload is working and how long it will take.

#### Acceptance Criteria

1. WHILE an image upload is in progress, THE Upload_Progress_Tracker SHALL report the upload progress as a percentage value between 0 and 100 to the UI layer.
2. WHEN an upload completes, THE Upload_Progress_Tracker SHALL report 100 percent progress.
3. IF an upload fails, THEN THE Upload_Progress_Tracker SHALL report a failed state with the error message.
4. THE Onboarding_ViewModel SHALL expose a list of upload states (one per image) where each state contains the image URI, progress percentage, and status (pending, uploading, completed, failed).


### Requirement 6: Artist Onboarding Image Upload Integration

**User Story:** As an artist, I want my portfolio images to be uploaded to cloud storage when I submit my profile, so that my portfolio is permanently stored and visible to customers.

#### Acceptance Criteria

1. WHEN the artist taps the submit button on the onboarding screen, THE Onboarding_ViewModel SHALL upload each selected portfolio image to the Upload_Endpoint before sending the artist registration request.
2. WHEN all portfolio image uploads complete, THE Onboarding_ViewModel SHALL include the returned Firebase Storage URLs in the artist registration request body.
3. IF any single image upload fails during the onboarding submission, THEN THE Onboarding_ViewModel SHALL stop the upload sequence, display an error message identifying the failed image, and allow the artist to retry.
4. WHILE portfolio images are being uploaded, THE Onboarding_ViewModel SHALL set the loading state to true and display individual upload progress for each image.
5. THE Onboarding_ViewModel SHALL prevent duplicate submissions by disabling the submit button while uploads or registration are in progress.
6. WHEN the artist profile is registered with portfolio image URLs, THE backend HennaArtistService SHALL persist each URL as an ArtistPortfolioImage entity linked to the artist record.

### Requirement 7: Placeholder Image Replacement Strategy

**User Story:** As a developer, I want a clear strategy for placeholder images, so that development uses convenient placeholders while production uses real Firebase Storage URLs.

#### Acceptance Criteria

1. THE Data_Seeder SHALL continue to use external image URLs (Unsplash) for seeded henna designs and invitation cards in the development environment.
2. WHEN a new artist registers through onboarding with uploaded images, THE system SHALL store and serve the real Firebase Storage URLs for that artist's portfolio images.
3. THE frontend Coil_Image_Loader SHALL load images from any valid HTTPS URL without distinguishing between placeholder and Firebase Storage URLs.

### Requirement 8: Image Caching Configuration

**User Story:** As a user, I want images to load quickly on repeat visits, so that the app feels responsive and does not re-download images unnecessarily.

#### Acceptance Criteria

1. THE Coil_Image_Loader SHALL use its default in-memory and disk caching for all loaded images.
2. THE Firebase_Storage_Client SHALL serve images with Cache-Control headers that allow client-side caching for a minimum of 24 hours.
3. WHEN the same image URL is requested within the cache validity period, THE Coil_Image_Loader SHALL serve the image from cache without making a network request.

### Requirement 9: Image Size and Format Constraints

**User Story:** As a system administrator, I want to enforce image size and format limits, so that storage costs are controlled and the system handles only supported formats.

#### Acceptance Criteria

1. THE Upload_Endpoint SHALL reject files larger than 5 MB with an HTTP 400 response.
2. THE Upload_Endpoint SHALL accept only files with content types `image/jpeg`, `image/png`, and `image/webp`.
3. THE Image_Compressor SHALL produce output in JPEG format regardless of the input format.
4. THE frontend SHALL display the supported formats and maximum file size to the user before image selection.

### Requirement 10: Authenticated Image Uploads

**User Story:** As a system administrator, I want only authenticated users to upload images, so that the storage is protected from unauthorized use.

#### Acceptance Criteria

1. WHEN a request to the Upload_Endpoint does not include a valid JWT access token, THE Upload_Endpoint SHALL return HTTP 401 with a JSON error message `{"error": "Authentication required"}`.
2. THE SecurityConfig SHALL add `/api/images/upload` to the list of endpoints that require authentication.
3. THE frontend ApiClient SHALL attach the JWT Bearer token from the TokenStore to all image upload requests automatically via the existing auth interceptor plugin.
4. WHEN the JWT access token has expired during an upload, THE ApiClient auth plugin SHALL attempt a token refresh and retry the upload once before reporting failure.
