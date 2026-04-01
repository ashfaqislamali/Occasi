# Implementation Plan: Navigation & Order Management

## Overview

Frontend-only implementation adding a 3-tab bottom navigation bar (Home, My Services, Profile), profile screens, a profile dialog on the Home screen, and order management UI (booking list + detail with cancellation). All backend APIs and use cases already exist from booking-flow-payments and authentication-security specs.

## Tasks

- [x] 1. Add new Screen routes to the sealed class
  - Add `data object MyServices : Screen()`, `data class BookingDetailView(val bookingId: Long) : Screen()`, `data object Profile : Screen()`, `data object ProfileDetail : Screen()` to `Screens.kt`
  - _Requirements: 9.1, 9.2, 9.3, 9.4_

- [ ] 2. Create UI state models and BottomNavTab enum
  - [x] 2.1 Create `MyServicesUiState` sealed interface (Loading, Success, Error, Empty) in `presentation/myservices/MyServicesUiState.kt`
    - _Requirements: 8.1_
  - [x] 2.2 Create `BookingDetailUiState` sealed interface (Loading, Success, Error) and `CancelState` sealed interface (Idle, Loading, Success, Error) in `presentation/bookingdetail/BookingDetailUiState.kt`
    - _Requirements: 8.2, 8.3_
  - [x] 2.3 Create `ProfileUiState` data class in `presentation/profile/ProfileUiState.kt`
    - _Requirements: 2.1_
  - [x] 2.4 Create `BottomNavTab` enum in `navigation/BottomNavTab.kt` mapping each tab to its Screen, label, and icon
    - _Requirements: 1.1, 1.2_

- [ ] 3. Implement ViewModels
  - [x] 3.1 Create `MyServicesViewModel` with `GetUserBookingsUseCase` injection, exposing `StateFlow<MyServicesUiState>` with `loadBookings()` and `retry()`
    - Fetch bookings on init, map results to Loading/Success/Empty/Error states
    - _Requirements: 8.1, 8.4, 5.1, 5.2_

  - [x] 3.2 Write property test for MyServicesViewModel state mapping
    - **Property 10: MyServicesViewModel maps use case results to correct UI states**
    - **Validates: Requirements 8.1, 5.1**

  - [x] 3.3 Write property test for booking sort order
    - **Property 5: Bookings sorted by scheduled time descending**
    - **Validates: Requirements 5.2**

  - [x] 3.4 Create `BookingDetailViewModel` with `bookingId: Long`, `GetBookingUseCase`, and `CancelBookingUseCase` injection, exposing `StateFlow<BookingDetailUiState>` and `StateFlow<CancelState>`
    - Implement `loadBooking()`, `cancelBooking(reason: String)`, and `retry()`
    - _Requirements: 8.2, 8.3, 8.5, 8.6_

  - [x] 3.5 Write property test for BookingDetailViewModel state mapping
    - **Property 11: BookingDetailViewModel maps use case results to correct UI states**
    - **Validates: Requirements 8.2, 6.1**

  - [x] 3.6 Write property test for cancellation flow state transitions
    - **Property 12: Cancellation flow state transitions and result handling**
    - **Validates: Requirements 7.2, 7.3, 7.4, 8.3**

  - [x] 3.7 Create `ProfileViewModel` with `LogoutUseCase` and `AuthRepository` injection, exposing `StateFlow<ProfileUiState>`
    - Fetch user data on init, implement `logout()` that clears session and navigates to `Screen.Auth`
    - _Requirements: 2.1, 2.6, 4.5_

  - [x] 3.8 Write property test for logout navigation
    - **Property 4: Logout clears session and navigates to Auth**
    - **Validates: Requirements 2.6, 4.5**

- [x] 4. Register new ViewModels in Koin AppModule
  - Add `viewModelOf(::MyServicesViewModel)`, `viewModelOf(::ProfileViewModel)`, and parameterized `viewModel { (bookingId: Long) -> BookingDetailViewModel(bookingId, get(), get()) }` to `AppModule.kt`
  - _Requirements: 10.1, 10.2, 10.3, 10.4_

- [x] 5. Checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 6. Create BookingStatusIndicator composable
  - [x] 6.1 Create `BookingStatusIndicator` composable in `presentation/components/BookingStatusIndicator.kt`
    - Map PENDING→amber, CONFIRMED→blue, IN_PROGRESS→orange, COMPLETED→green, CANCELLED→red
    - Render as a colored chip with `Surface` and `RoundedCornerShape`
    - _Requirements: 5.4_

  - [x] 6.2 Write property test for status color mapping
    - **Property 7: Status indicator maps to correct color**
    - **Validates: Requirements 5.4**

- [ ] 7. Create MyServicesScreen composable
  - [x] 7.1 Create `MyServicesScreen` in `presentation/myservices/MyServicesScreen.kt`
    - Render Loading state with shimmer placeholder cards
    - Render Success state with `LazyColumn` of booking cards showing design name, artist name, date/time, price, and `BookingStatusIndicator`
    - Render Empty state with "No bookings yet" text and browse designs button
    - Render Error state with error message and "Retry" button
    - Each booking card navigates to `Screen.BookingDetailView(bookingId)` on tap
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7, 5.8_

  - [x] 7.2 Write property test for booking card tap navigation
    - **Property 8: Booking card tap navigates to detail with correct ID**
    - **Validates: Requirements 5.5**

  - [x] 7.3 Write property test for cancel button visibility
    - **Property 9: Cancel button visibility determined by booking status**
    - **Validates: Requirements 6.4, 6.5**

- [ ] 8. Create BookingDetailScreen composable
  - [x] 8.1 Create `BookingDetailScreen` in `presentation/bookingdetail/BookingDetailScreen.kt`
    - Render Loading state with shimmer animation
    - Render Success state with full booking details: design name, artist name, date/time, address, status, payment info, price
    - Show "Cancel Booking" button only when status is PENDING or CONFIRMED
    - Show cancellation confirmation dialog with refund estimate on cancel tap
    - Show cancellation reason and refund amount when booking is cancelled
    - Disable cancel button and show loading indicator during cancellation
    - Render Error state with error message and "Retry" button
    - Back button navigates to MyServicesScreen
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7, 6.8, 7.1, 7.2, 7.3, 7.4, 7.5_

  - [x] 8.2 Write property test for booking detail field rendering
    - **Property 6: Booking card and detail screen render all required fields**
    - **Validates: Requirements 5.3, 6.2, 6.6**

- [x] 9. Checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [x] 10. Create ProfileDialog composable
  - Create `ProfileDialog` in `presentation/profile/ProfileDialog.kt`
    - Animated `Dialog` with `AnimatedVisibility` (fadeIn + scaleIn)
    - Display user name, mobile number, and email as plain text (no avatar/profile picture)
    - "Logout" button as the only interactive element
    - Dismiss on tap outside via `onDismissRequest`
    - Not a bottom sheet, not a full screen
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6, 4.7, 4.8_

- [x] 11. Create ProfileScreen composable
  - Create `ProfileScreen` in `presentation/profile/ProfileScreen.kt`
    - Profile card at top with profile icon, user name, mobile number, email — tapping navigates to `Screen.ProfileDetail`
    - Menu items: "My Services" (navigates to `Screen.MyServices`), "Saved/Favourites" (shows "Coming Soon" snackbar), "Logout" (invokes `LogoutUseCase`, navigates to Auth)
    - Full-screen composable, no bottom sheet
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 2.7_

- [ ] 12. Create ProfileDetailScreen composable
  - Create `ProfileDetailScreen` in `presentation/profile/ProfileDetailScreen.kt`
    - Read-only display of user name, email, mobile number
    - TopAppBar with back arrow navigating to `Screen.Profile`
    - _Requirements: 3.1, 3.2, 3.3_

  - [x] 12.1 Write property test for profile data display
    - **Property 3: Profile data displayed correctly across all surfaces**
    - **Validates: Requirements 2.1, 3.1, 4.2**

- [ ] 13. Create OccasiNavigationBar and MainScaffold
  - [x] 13.1 Create `OccasiNavigationBar` composable in `presentation/navigation/OccasiNavigationBar.kt`
    - Material 3 `NavigationBar` with three `NavigationBarItem`s (Home, My Services, Profile)
    - Active tab highlighted with primary color, inactive tabs muted
    - Tab taps call `AppNavigator.navigateTo()` with the corresponding Screen
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

  - [x] 13.2 Create `MainScaffold` composable in `presentation/navigation/MainScaffold.kt`
    - Wrap `NavHost` with `Scaffold` containing conditional `OccasiNavigationBar`
    - Show bottom bar only on `Screen.Home`, `Screen.MyServices`, `Screen.Profile`
    - Hide bottom bar on all other screens
    - _Requirements: 1.7, 1.8_

  - [x] 13.3 Write property test for bottom bar visibility
    - **Property 2: Bottom bar visibility determined by screen type**
    - **Validates: Requirements 1.7, 1.8**

  - [x] 13.4 Write property test for tab navigation
    - **Property 1: Tab navigation targets correct screen**
    - **Validates: Requirements 1.4, 1.5, 1.6**

- [ ] 14. Wire everything together in NavHost and App
  - [x] 14.1 Update `NavHost.kt` to add `when` cases for `Screen.MyServices`, `Screen.BookingDetailView`, `Screen.Profile`, `Screen.ProfileDetail`
    - `Screen.MyServices` → `MyServicesScreen()`
    - `Screen.BookingDetailView` → `BookingDetailScreen(viewModel)` with parameterized Koin ViewModel
    - `Screen.Profile` → `ProfileScreen()`
    - `Screen.ProfileDetail` → `ProfileDetailScreen()`
    - _Requirements: 9.1, 9.2, 9.3, 9.4_

  - [x] 14.2 Update `App.kt` to replace direct `NavHost()` call with `MainScaffold()` so the bottom bar wraps all navigation
    - _Requirements: 1.1, 1.7_

  - [x] 14.3 Update `HomeScreen.kt` to wire the profile icon `onClick` to show the `ProfileDialog`
    - Add `ProfileViewModel` injection, dialog state management, and `ProfileDialog` composable call
    - _Requirements: 4.1, 4.2, 4.5_

  - [x] 14.4 Write property test for back navigation
    - **Property 13: Back navigation from detail returns to originating screen**
    - **Validates: Requirements 9.5, 9.6**

- [x] 15. Final checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- All booking use cases (`GetUserBookingsUseCase`, `GetBookingUseCase`, `CancelBookingUseCase`) already exist from booking-flow-payments spec
- `LogoutUseCase` already exists from authentication-security spec
- `BookingDetail` domain model already exists from booking-flow-payments spec
- This is frontend-only — no backend changes needed
- No bottom sheets anywhere — Profile is a full screen, profile dialog is an animated `Dialog`
- Property tests validate universal correctness properties from the design document
