# Requirements Document

## Introduction

The Occasi marketplace currently has no navigation system beyond direct button taps on the home screen (Browse All Artists, Browse All Designs, etc.). The profile icon in the top-right corner of the home screen header does nothing (`onClick = { /* Navigate to profile */ }`). There is no bottom navigation bar, no menu system, no way to view past bookings, and no order status tracking UI.

This feature introduces four navigation and order management capabilities: (1) a Material 3 NavigationBar with three tabs (Home, My Services, Profile) providing persistent app-wide navigation, (2) a Profile screen with user info card, menu items, and logout, (3) an animated profile dialog triggered by the profile icon on the Home screen header, and (4) a My Services screen with booking history and a Booking Detail screen for viewing and cancelling bookings.

The backend booking retrieval APIs (`GET /bookings/user/{userId}`, `GET /bookings/{id}`, `POST /bookings/{id}/cancel`) are being built in the booking-flow-payments spec. Authentication and logout token clearing are handled in the authentication-security spec. This spec focuses on the frontend navigation shell, the Profile screen, the profile dialog, and the order management UI that consumes those APIs.

## Glossary

- **Bottom_Navigation_Bar**: A Material 3 NavigationBar displayed at the bottom of the app on the three main screens (Home, My Services, Profile), containing three tabs with icons and text labels.
- **Navigation_Shell**: The top-level Scaffold composable that wraps screen content with the Bottom_Navigation_Bar and manages tab-based navigation state.
- **Profile_Screen**: A full-screen composable that displays the user's profile card, menu items (My Services, Saved/Favourites, Logout), and navigates to the Profile_Detail_Screen.
- **Profile_Detail_Screen**: A read-only full-screen composable that displays the user's name, email, and mobile number.
- **Profile_Dialog**: An animated dialog triggered by tapping the profile icon on the Home screen header, displaying the user's name, email, contact number, and a Logout button. No profile picture is shown since the dialog is triggered from the profile icon itself.
- **My_Services_Screen**: The screen that displays a chronologically sorted list of all bookings for the authenticated user, with status indicators and summary information.
- **Booking_Detail_Screen**: The screen that displays full details of a single booking including design, artist, date/time, address, status, payment information, and a cancel button when cancellation is allowed.
- **Booking_Status_Indicator**: A visual badge or chip that displays the current Booking_Status (PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED) using distinct colors.
- **App_Navigator**: The existing singleton navigation controller (`AppNavigator`) that manages screen transitions in the Compose navigation graph.
- **Authenticated_User**: A user who has completed login (phone OTP or Google Sign-In) and has a valid session with access and refresh tokens, as defined in the authentication-security spec.
- **Cancellation_Policy**: The tiered refund rules defined in the booking-flow-payments spec: 100% refund if more than 4 hours before service, 50% if 1–4 hours, 0% if less than 1 hour, and 100% if cancelled by artist.

## Requirements

### Requirement 1: Bottom Navigation Bar

**User Story:** As a customer, I want a bottom navigation bar on the main screens, so that I can quickly switch between Home, My Services, and Profile.

#### Acceptance Criteria

1. THE Navigation_Shell SHALL display the Bottom_Navigation_Bar with three tabs: Home (house icon), My Services (calendar/list icon), and Profile (person icon).
2. THE Bottom_Navigation_Bar SHALL use the Material 3 NavigationBar component with icons and text labels for each tab.
3. THE Bottom_Navigation_Bar SHALL highlight the currently active tab using the app primary color and display inactive tabs in a muted color.
4. WHEN the customer taps the Home tab, THE App_Navigator SHALL navigate to the Home screen.
5. WHEN the customer taps the My Services tab, THE App_Navigator SHALL navigate to the My_Services_Screen.
6. WHEN the customer taps the Profile tab, THE App_Navigator SHALL navigate to the Profile_Screen.
7. THE Bottom_Navigation_Bar SHALL remain visible on the Home, My_Services_Screen, and Profile_Screen.
8. THE Bottom_Navigation_Bar SHALL be hidden on detail screens (artist detail, design detail, booking flow, Booking_Detail_Screen, Profile_Detail_Screen).

### Requirement 2: Profile Screen

**User Story:** As a customer, I want a Profile screen accessible from the bottom navigation, so that I can see my information and access account-related actions.

#### Acceptance Criteria

1. THE Profile_Screen SHALL display a card at the top containing a profile icon, the Authenticated_User name, mobile number, and email.
2. WHEN the customer taps the profile card, THE App_Navigator SHALL navigate to the Profile_Detail_Screen.
3. THE Profile_Screen SHALL display the following menu items below the profile card in order: "My Services", "Saved" (or "Favourites"), and "Logout".
4. WHEN the customer taps "My Services", THE App_Navigator SHALL navigate to the My_Services_Screen.
5. WHEN the customer taps "Saved" or "Favourites", THE Profile_Screen SHALL display a "Coming Soon" placeholder indicator, as the Favourites feature is not yet implemented.
6. WHEN the customer taps "Logout", THE Profile_Screen SHALL invoke the LogoutUseCase to clear tokens and navigate the customer to the Auth screen.
7. THE Profile_Screen SHALL be a full-screen composable and SHALL NOT use a bottom sheet.

### Requirement 3: Profile Detail Screen

**User Story:** As a customer, I want to view my profile details on a dedicated screen, so that I can see my registered information.

#### Acceptance Criteria

1. THE Profile_Detail_Screen SHALL display the Authenticated_User name, email, and mobile number in a read-only format.
2. THE Profile_Detail_Screen SHALL NOT allow editing of any profile fields.
3. THE Profile_Detail_Screen SHALL display a back navigation arrow to return to the Profile_Screen.

### Requirement 4: Profile Dialog on Home Screen

**User Story:** As a customer, I want to quickly see my profile summary when I tap the profile icon on the Home screen, so that I can view my info and logout without leaving the Home screen.

#### Acceptance Criteria

1. WHEN the customer taps the profile icon on the Home screen header, THE Profile_Dialog SHALL appear with an entrance animation.
2. THE Profile_Dialog SHALL display the Authenticated_User name, and the Authenticated_User email and mobile number (displaying whichever fields are registered, showing both if both exist).
3. THE Profile_Dialog SHALL display a "Logout" button as the only interactive element in the dialog.
4. THE Profile_Dialog SHALL display the user name, email, and contact number as plain non-interactive text.
5. WHEN the customer taps the "Logout" button in the Profile_Dialog, THE Profile_Dialog SHALL invoke the LogoutUseCase to clear tokens and navigate the customer to the Auth screen.
6. WHEN the customer taps outside the Profile_Dialog, THE Profile_Dialog SHALL dismiss without performing any action.
7. THE Profile_Dialog SHALL NOT be a bottom sheet and SHALL NOT be a full screen.
8. THE Profile_Dialog SHALL NOT display a profile icon or avatar, as the dialog is triggered from the profile icon itself.

### Requirement 5: My Services Screen

**User Story:** As a customer, I want to see a list of all my bookings, so that I can track the status of my current and past services.

#### Acceptance Criteria

1. WHEN the My_Services_Screen loads, THE My_Services_Screen SHALL fetch the Authenticated_User bookings from the Booking API using `GET /bookings/user/{userId}`.
2. THE My_Services_Screen SHALL display bookings sorted by scheduled service time in descending order (most recent first).
3. THE My_Services_Screen SHALL display each booking as a card showing: design name, artist name, scheduled date and time, price, and a Booking_Status_Indicator.
4. THE My_Services_Screen SHALL display the Booking_Status_Indicator with distinct colors: PENDING in amber, CONFIRMED in blue, IN_PROGRESS in orange, COMPLETED in green, CANCELLED in red.
5. WHEN the customer taps on a booking card, THE App_Navigator SHALL navigate to the Booking_Detail_Screen with the booking ID.
6. IF the Authenticated_User has no bookings, THEN THE My_Services_Screen SHALL display an empty state with text "No bookings yet" and a button to browse designs.
7. WHILE the bookings are loading, THE My_Services_Screen SHALL display shimmer placeholder cards.
8. IF the booking fetch fails due to a network error, THEN THE My_Services_Screen SHALL display an error message with a "Retry" button.

### Requirement 6: Booking Detail Screen

**User Story:** As a customer, I want to see the full details of a booking, so that I can review the service information and take actions like cancellation.

#### Acceptance Criteria

1. WHEN the Booking_Detail_Screen loads with a booking ID, THE Booking_Detail_Screen SHALL fetch the booking details from the Booking API using `GET /bookings/{id}`.
2. THE Booking_Detail_Screen SHALL display: design name, artist name, scheduled date and time, service address, Booking_Status, payment information, and price.
3. WHILE the booking details are loading, THE Booking_Detail_Screen SHALL display a shimmer loading animation.
4. IF the booking has Booking_Status PENDING or CONFIRMED, THEN THE Booking_Detail_Screen SHALL display a "Cancel Booking" button.
5. IF the booking has Booking_Status IN_PROGRESS, COMPLETED, or CANCELLED, THEN THE Booking_Detail_Screen SHALL hide the "Cancel Booking" button.
6. WHEN the booking has been cancelled, THE Booking_Detail_Screen SHALL display the cancellation reason and refund amount.
7. IF the booking fetch fails, THEN THE Booking_Detail_Screen SHALL display an error message with a "Retry" button.
8. THE Booking_Detail_Screen SHALL display a back navigation button to return to the My_Services_Screen.

### Requirement 7: Booking Cancellation from Detail Screen

**User Story:** As a customer, I want to cancel a booking from the detail screen, so that I can cancel services I no longer need.

#### Acceptance Criteria

1. WHEN the customer taps "Cancel Booking" on the Booking_Detail_Screen, THE Booking_Detail_Screen SHALL display a confirmation dialog with the applicable refund estimate based on the Cancellation_Policy.
2. WHEN the customer confirms cancellation, THE Booking_Detail_Screen SHALL send a cancellation request to the Booking API using `POST /bookings/{id}/cancel` with the reason and cancelledBy set to CUSTOMER.
3. WHEN the cancellation succeeds, THE Booking_Detail_Screen SHALL refresh the booking details to show the updated CANCELLED status and refund information.
4. IF the cancellation fails, THEN THE Booking_Detail_Screen SHALL display an error message and keep the booking in its current state.
5. WHILE the cancellation request is in progress, THE Booking_Detail_Screen SHALL display a loading indicator and disable the cancel button to prevent duplicate requests.

### Requirement 8: Order Management ViewModels

**User Story:** As a developer, I want ViewModels to manage the order list and detail state, so that the UI reacts to data changes and handles loading and error states.

#### Acceptance Criteria

1. THE My_Services_Screen SHALL use a MyServicesViewModel that exposes a StateFlow of booking list UI state (Loading, Success with booking list, Error with message, Empty).
2. THE Booking_Detail_Screen SHALL use a BookingDetailViewModel that exposes a StateFlow of booking detail UI state (Loading, Success with booking detail, Error with message).
3. THE BookingDetailViewModel SHALL expose a cancellation state (Idle, Loading, Success, Error) to manage the cancel booking flow.
4. WHEN the MyServicesViewModel loads bookings, THE MyServicesViewModel SHALL use the GetUserBookingsUseCase from the booking-flow-payments spec.
5. WHEN the BookingDetailViewModel loads a booking, THE BookingDetailViewModel SHALL use the GetBookingUseCase from the booking-flow-payments spec.
6. WHEN the BookingDetailViewModel cancels a booking, THE BookingDetailViewModel SHALL use the CancelBookingUseCase from the booking-flow-payments spec.

### Requirement 9: Navigation Graph Updates

**User Story:** As a developer, I want the navigation graph to include the new screens, so that all navigation paths work correctly.

#### Acceptance Criteria

1. THE App_Navigator SHALL support navigation to the My_Services_Screen via a new `Screen.MyServices` route in the sealed class.
2. THE App_Navigator SHALL support navigation to the Booking_Detail_Screen via a new `Screen.BookingDetailView(bookingId: Long)` route in the sealed class.
3. THE App_Navigator SHALL support navigation to the Profile_Screen via a new `Screen.Profile` route in the sealed class.
4. THE App_Navigator SHALL support navigation to the Profile_Detail_Screen via a new `Screen.ProfileDetail` route in the sealed class.
5. WHEN the customer navigates from the My_Services_Screen to a Booking_Detail_Screen and presses back, THE App_Navigator SHALL return to the My_Services_Screen.
6. WHEN the customer navigates from the Profile_Screen to the Profile_Detail_Screen and presses back, THE App_Navigator SHALL return to the Profile_Screen.

### Requirement 10: Koin Dependency Injection Updates

**User Story:** As a developer, I want the new ViewModels and dependencies registered in Koin, so that they are available for injection throughout the app.

#### Acceptance Criteria

1. THE AppModule SHALL register MyServicesViewModel as a ViewModel in the Koin module.
2. THE AppModule SHALL register BookingDetailViewModel as a parameterized ViewModel (accepting bookingId: Long) in the Koin module.
3. THE MyServicesViewModel SHALL receive GetUserBookingsUseCase via constructor injection from Koin.
4. THE BookingDetailViewModel SHALL receive GetBookingUseCase and CancelBookingUseCase via constructor injection from Koin.
