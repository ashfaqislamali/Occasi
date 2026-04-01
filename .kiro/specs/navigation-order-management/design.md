# Design Document: Navigation & Order Management

## Overview

This design adds a navigation shell, profile screens, a profile dialog, and order management UI to the Occasi KMP Compose app. This is a frontend-only spec — no backend changes are needed. All booking APIs (`GET /bookings/user/{userId}`, `GET /bookings/{id}`, `POST /bookings/{id}/cancel`) and their use cases (`GetUserBookingsUseCase`, `GetBookingUseCase`, `CancelBookingUseCase`) already exist from the booking-flow-payments spec. `LogoutUseCase` exists from the authentication-security spec.

### Key Design Decisions

1. **Navigation Shell with Scaffold**: A top-level `MainScaffold` composable wraps the three tab screens (Home, My Services, Profile) with a Material 3 `NavigationBar`. The existing `NavHost` `AnimatedContent` continues to handle all screen transitions — the shell simply adds the bottom bar when the current screen is one of the three tab destinations.

2. **No bottom sheets anywhere**: The user explicitly requested no bottom sheets. The Profile is a full screen. The profile dialog on the Home screen is an animated `Dialog` composable, not a bottom sheet.

3. **Profile Dialog is an animated Dialog**: Tapping the profile icon on the Home screen header shows a Compose `Dialog` with `AnimatedVisibility` entrance animation. It displays name, mobile number, email (plain text), and a Logout button. No profile picture in the dialog.

4. **Reuse existing use cases and domain models**: `BookingDetail`, `GetUserBookingsUseCase`, `GetBookingUseCase`, `CancelBookingUseCase`, and `LogoutUseCase` are already registered in Koin. The new ViewModels inject these directly.

5. **Sealed interface for UI states**: `MyServicesUiState` and `BookingDetailUiState` follow the existing pattern of sealed interfaces with Loading, Success, Error, and (for My Services) Empty variants.

6. **Tab state managed via AppNavigator**: The bottom navigation bar reads `AppNavigator.currentScreen` to determine the active tab. Tab taps call `AppNavigator.navigateTo()`. The shell checks if the current screen is a tab screen to decide whether to show the bottom bar.

7. **User data from CheckSessionUseCase / AuthRepository**: The authenticated user's name, email, and mobile number are available through the existing `UserRepository` or stored in the session. The Profile screen and dialog read user data from a `ProfileViewModel` that fetches the current user.

## Architecture

```mermaid
graph TD
    subgraph "Navigation Shell"
        A[MainScaffold] --> B[NavigationBar]
        A --> C[NavHost AnimatedContent]
        B --> D[Home Tab]
        B --> E[My Services Tab]
        B --> F[Profile Tab]
    end

    subgraph "Tab Screens"
        D --> G[HomeScreen]
        E --> H[MyServicesScreen]
        F --> I[ProfileScreen]
    end

    subgraph "Detail Screens - No Bottom Bar"
        H --> J[BookingDetailScreen]
        I --> K[ProfileDetailScreen]
        G --> L[Profile Dialog]
    end

    subgraph "ViewModels"
        H --> M[MyServicesViewModel]
        J --> N[BookingDetailViewModel]
        I --> O[ProfileViewModel]
        G --> O
    end

    subgraph "Existing Use Cases"
        M --> P[GetUserBookingsUseCase]
        N --> Q[GetBookingUseCase]
        N --> R[CancelBookingUseCase]
        O --> S[LogoutUseCase]
    end
```

### Screen Navigation Flow

```mermaid
stateDiagram-v2
    [*] --> Home : App Launch
    Home --> MyServices : Tab tap
    Home --> Profile : Tab tap
    MyServices --> Home : Tab tap
    MyServices --> Profile : Tab tap
    Profile --> Home : Tab tap
    Profile --> MyServices : Tab tap

    Home --> ProfileDialog : Profile icon tap
    ProfileDialog --> Home : Dismiss / tap outside
    ProfileDialog --> Auth : Logout

    MyServices --> BookingDetail : Booking card tap
    BookingDetail --> MyServices : Back

    Profile --> ProfileDetail : Profile card tap
    ProfileDetail --> Profile : Back
    Profile --> MyServices : My Services menu tap
    Profile --> Auth : Logout

```

## Components and Interfaces

### 1. Screen Sealed Class Updates

Add four new routes to the existing `Screen` sealed class:

```kotlin
sealed class Screen {
    // ... existing screens ...
    data object MyServices : Screen()
    data class BookingDetailView(val bookingId: Long) : Screen()
    data object Profile : Screen()
    data object ProfileDetail : Screen()
}
```

### 2. MainScaffold (New)

Top-level composable that wraps the `NavHost` with a conditional `NavigationBar`:

```kotlin
@Composable
fun MainScaffold() {
    val currentScreen = AppNavigator.currentScreen
    val showBottomBar = currentScreen is Screen.Home
            || currentScreen is Screen.MyServices
            || currentScreen is Screen.Profile

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                OccasiNavigationBar(currentScreen = currentScreen)
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            NavHost()
        }
    }
}
```

### 3. OccasiNavigationBar (New)

Material 3 `NavigationBar` with three items:

```kotlin
@Composable
fun OccasiNavigationBar(currentScreen: Screen) {
    NavigationBar {
        NavigationBarItem(
            selected = currentScreen is Screen.Home,
            onClick = { AppNavigator.navigateTo(Screen.Home) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentScreen is Screen.MyServices,
            onClick = { AppNavigator.navigateTo(Screen.MyServices) },
            icon = { Icon(Icons.Default.DateRange, contentDescription = "My Services") },
            label = { Text("My Services") }
        )
        NavigationBarItem(
            selected = currentScreen is Screen.Profile,
            onClick = { AppNavigator.navigateTo(Screen.Profile) },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}
```

Active tab uses the app primary color; inactive tabs use a muted color via Material 3 theming defaults.

### 4. ProfileScreen (New)

Full-screen composable with:
- A profile card at the top showing a profile icon, user name, mobile number, and email. Tapping the card navigates to `ProfileDetailScreen`.
- Menu items below the card: "My Services", "Saved/Favourites" (shows "Coming Soon" snackbar/toast), "Logout".
- Logout invokes `LogoutUseCase`, clears session, navigates to `Screen.Auth`.

```kotlin
@Composable
fun ProfileScreen(viewModel: ProfileViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    // Profile card + menu items
}
```

### 5. ProfileDetailScreen (New)

Read-only screen displaying user name, email, and mobile number. Has a back arrow in the top bar that navigates back to `ProfileScreen`.

```kotlin
@Composable
fun ProfileDetailScreen(viewModel: ProfileViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    // TopAppBar with back arrow + read-only fields
}
```

### 6. ProfileDialog (New)

An animated `Dialog` composable triggered from the Home screen header profile icon:

```kotlin
@Composable
fun ProfileDialog(
    user: User,
    onDismiss: () -> Unit,
    onLogout: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + scaleIn(initialScale = 0.8f)
        ) {
            Card {
                Column {
                    Text(user.name)           // plain text
                    Text(user.phone)          // plain text
                    if (user.email.isNotBlank()) {
                        Text(user.email)      // plain text
                    }
                    Button(onClick = onLogout) {
                        Text("Logout")
                    }
                }
            }
        }
    }
}
```

- No profile picture/avatar in the dialog.
- Only the Logout button is interactive.
- Tapping outside dismisses via `onDismissRequest`.
- Not a bottom sheet, not a full screen.

### 7. MyServicesScreen (New)

Displays the authenticated user's bookings:

```kotlin
@Composable
fun MyServicesScreen(viewModel: MyServicesViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState) {
        is MyServicesUiState.Loading -> ShimmerBookingCards()
        is MyServicesUiState.Success -> BookingList(bookings)
        is MyServicesUiState.Empty -> EmptyState("No bookings yet", browseButton)
        is MyServicesUiState.Error -> ErrorState(message, retryButton)
    }
}
```

Each booking card shows: design name, artist name, scheduled date/time, price, and a `BookingStatusIndicator` chip.

### 8. BookingStatusIndicator (New)

A colored chip/badge composable:

```kotlin
@Composable
fun BookingStatusIndicator(status: String) {
    val (color, label) = when (status) {
        "PENDING" -> Color(0xFFFFC107) to "Pending"       // amber
        "CONFIRMED" -> Color(0xFF2196F3) to "Confirmed"   // blue
        "IN_PROGRESS" -> Color(0xFFFF9800) to "In Progress" // orange
        "COMPLETED" -> Color(0xFF4CAF50) to "Completed"   // green
        "CANCELLED" -> Color(0xFFF44336) to "Cancelled"   // red
        else -> Color.Gray to status
    }
    Surface(color = color.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
        Text(label, color = color, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}
```

### 9. BookingDetailScreen (New — distinct from BookingFlowScreen)

Displays full details of a single booking fetched by ID:

```kotlin
@Composable
fun BookingDetailScreen(viewModel: BookingDetailViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val cancelState by viewModel.cancelState.collectAsState()

    when (uiState) {
        is BookingDetailUiState.Loading -> ShimmerDetail()
        is BookingDetailUiState.Success -> {
            // Design name, artist name, date/time, address, status, payment info, price
            // Cancel button if status is PENDING or CONFIRMED
            // Cancellation info if status is CANCELLED
        }
        is BookingDetailUiState.Error -> ErrorState(message, retryButton)
    }
}
```

- Back button returns to `MyServicesScreen`.
- Cancel button shows a confirmation dialog with refund estimate.
- While cancellation is in progress, the cancel button is disabled and a loading indicator is shown.

### 10. ProfileViewModel (New)

```kotlin
class ProfileViewModel(
    private val logoutUseCase: LogoutUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {
    val uiState: StateFlow<ProfileUiState>

    fun logout()  // calls logoutUseCase, navigates to Auth
}
```

`ProfileUiState` holds the user's name, email, and mobile number. The ViewModel fetches user data on init.

### 11. MyServicesViewModel (New)

```kotlin
class MyServicesViewModel(
    private val getUserBookingsUseCase: GetUserBookingsUseCase
) : ViewModel() {
    val uiState: StateFlow<MyServicesUiState>

    fun loadBookings()
    fun retry()
}
```

### 12. BookingDetailViewModel (New)

```kotlin
class BookingDetailViewModel(
    private val bookingId: Long,
    private val getBookingUseCase: GetBookingUseCase,
    private val cancelBookingUseCase: CancelBookingUseCase
) : ViewModel() {
    val uiState: StateFlow<BookingDetailUiState>
    val cancelState: StateFlow<CancelState>

    fun loadBooking()
    fun cancelBooking(reason: String)
    fun retry()
}
```

### 13. NavHost Updates

Add cases for the four new screens in the `when` block:

```kotlin
is Screen.MyServices -> MyServicesScreen()
is Screen.BookingDetailView -> {
    val viewModel: BookingDetailViewModel = koinViewModel(
        key = "booking-detail-${screen.bookingId}",
        parameters = { parametersOf(screen.bookingId) }
    )
    BookingDetailScreen(viewModel = viewModel)
}
is Screen.Profile -> ProfileScreen()
is Screen.ProfileDetail -> ProfileDetailScreen()
```

### 14. Koin DI Updates

```kotlin
// New ViewModel registrations in appModule
viewModelOf(::MyServicesViewModel)
viewModelOf(::ProfileViewModel)
viewModel { (bookingId: Long) ->
    BookingDetailViewModel(bookingId, get(), get())
}
```

`MyServicesViewModel` receives `GetUserBookingsUseCase` via constructor injection. `BookingDetailViewModel` receives `GetBookingUseCase` and `CancelBookingUseCase`. `ProfileViewModel` receives `LogoutUseCase` and `AuthRepository`.


## Data Models

### UI State Models

#### MyServicesUiState

```kotlin
sealed interface MyServicesUiState {
    data object Loading : MyServicesUiState
    data class Success(val bookings: List<BookingDetail>) : MyServicesUiState
    data class Error(val message: String) : MyServicesUiState
    data object Empty : MyServicesUiState
}
```

#### BookingDetailUiState

```kotlin
sealed interface BookingDetailUiState {
    data object Loading : BookingDetailUiState
    data class Success(val booking: BookingDetail) : BookingDetailUiState
    data class Error(val message: String) : BookingDetailUiState
}
```

#### CancelState

```kotlin
sealed interface CancelState {
    data object Idle : CancelState
    data object Loading : CancelState
    data object Success : CancelState
    data class Error(val message: String) : CancelState
}
```

#### ProfileUiState

```kotlin
data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val isLoading: Boolean = false,
    val isLogoutLoading: Boolean = false
)
```

### Existing Domain Models (Reused, No Changes)

- **`BookingDetail`**: Already has all fields needed for both the booking list cards and the detail screen (id, designName, artistName, price, bookingStatus, paymentStatus, scheduledDateTime, serviceAddress, refundAmount, cancellationReason, cancelledBy, etc.).
- **`User`**: Has `id`, `name`, `email`, `phone` — used by ProfileViewModel and ProfileDialog.

### Existing Use Cases (Reused, No Changes)

| Use Case | Source Spec | Used By |
|---|---|---|
| `GetUserBookingsUseCase` | booking-flow-payments | MyServicesViewModel |
| `GetBookingUseCase` | booking-flow-payments | BookingDetailViewModel |
| `CancelBookingUseCase` | booking-flow-payments | BookingDetailViewModel |
| `LogoutUseCase` | authentication-security | ProfileViewModel, ProfileDialog |

### Navigation Tab Configuration

```kotlin
enum class BottomNavTab(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
) {
    HOME(Screen.Home, "Home", Icons.Default.Home),
    MY_SERVICES(Screen.MyServices, "My Services", Icons.Default.DateRange),
    PROFILE(Screen.Profile, "Profile", Icons.Default.Person)
}
```

### Screens That Show Bottom Bar

- `Screen.Home`
- `Screen.MyServices`
- `Screen.Profile`

### Screens That Hide Bottom Bar

All other screens: `Screen.HennaArtistDetailScreen`, `Screen.DesignDetailScreen`, `Screen.BookingDetails`, `Screen.BookingConfirmation`, `Screen.BookingDetailView`, `Screen.ProfileDetail`, `Screen.InvitationCardDetailScreen`, `Screen.Onboarding`, `Screen.Auth`, `Screen.Otp`, `Screen.Splash`.


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Tab navigation targets correct screen

*For any* `BottomNavTab` (Home, My Services, Profile), tapping that tab should result in `AppNavigator.currentScreen` being the corresponding `Screen` value (`Screen.Home`, `Screen.MyServices`, or `Screen.Profile`).

**Validates: Requirements 1.4, 1.5, 1.6**

### Property 2: Bottom bar visibility determined by screen type

*For any* `Screen` value in the sealed class, the bottom navigation bar is visible if and only if the screen is `Screen.Home`, `Screen.MyServices`, or `Screen.Profile`. For all other screen types, the bottom bar is hidden.

**Validates: Requirements 1.7, 1.8**

### Property 3: Profile data displayed correctly across all surfaces

*For any* `User` with arbitrary name, email, and mobile number values, the `ProfileScreen`, `ProfileDetailScreen`, and `ProfileDialog` should all display the user's name and mobile number. If the email is non-blank, it should also be displayed. No fields should be editable.

**Validates: Requirements 2.1, 3.1, 4.2**

### Property 4: Logout clears session and navigates to Auth

*For any* authenticated user, invoking the logout action (from ProfileScreen or ProfileDialog) should call `LogoutUseCase`, and after successful completion, `AppNavigator.currentScreen` should be `Screen.Auth`.

**Validates: Requirements 2.6, 4.5**

### Property 5: Bookings sorted by scheduled time descending

*For any* list of `BookingDetail` objects with random `scheduledDateTime` values, the `MyServicesViewModel` should expose them sorted in descending order by `scheduledDateTime` (most recent first).

**Validates: Requirements 5.2**

### Property 6: Booking card and detail screen render all required fields

*For any* `BookingDetail`, the booking list card should render design name, artist name, scheduled date/time, price, and status indicator. The `BookingDetailScreen` should additionally render service address, payment information, and cancellation details (if cancelled).

**Validates: Requirements 5.3, 6.2, 6.6**

### Property 7: Status indicator maps to correct color

*For any* booking status string from the set {PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED}, the `BookingStatusIndicator` should return the corresponding color: PENDING → amber, CONFIRMED → blue, IN_PROGRESS → orange, COMPLETED → green, CANCELLED → red.

**Validates: Requirements 5.4**

### Property 8: Booking card tap navigates to detail with correct ID

*For any* `BookingDetail` in the list with a given `id`, tapping that booking card should result in `AppNavigator.currentScreen` being `Screen.BookingDetailView(bookingId = id)`.

**Validates: Requirements 5.5**

### Property 9: Cancel button visibility determined by booking status

*For any* booking status string, the "Cancel Booking" button is visible if and only if the status is "PENDING" or "CONFIRMED". For statuses "IN_PROGRESS", "COMPLETED", or "CANCELLED", the button is hidden.

**Validates: Requirements 6.4, 6.5**

### Property 10: MyServicesViewModel maps use case results to correct UI states

*For any* result from `GetUserBookingsUseCase`: if the result is a success with a non-empty list, the UI state should be `Success` with that list; if the result is a success with an empty list, the UI state should be `Empty`; if the result is a failure, the UI state should be `Error` with the failure message. Before the result arrives, the state should be `Loading`.

**Validates: Requirements 8.1, 5.1**

### Property 11: BookingDetailViewModel maps use case results to correct UI states

*For any* result from `GetBookingUseCase`: if the result is a success, the UI state should be `Success` with that booking; if the result is a failure, the UI state should be `Error` with the failure message. Before the result arrives, the state should be `Loading`.

**Validates: Requirements 8.2, 6.1**

### Property 12: Cancellation flow state transitions and result handling

*For any* cancellation attempt on a booking: the cancel state should transition from `Idle` to `Loading` when initiated. If `CancelBookingUseCase` returns success, the cancel state should become `Success` and the booking UI state should refresh to show `CANCELLED` status. If the use case returns failure, the cancel state should become `Error` and the booking should remain in its previous state.

**Validates: Requirements 7.2, 7.3, 7.4, 8.3**

### Property 13: Back navigation from detail returns to originating screen

*For any* navigation from `Screen.MyServices` to `Screen.BookingDetailView`, calling `AppNavigator.goBack()` should return `currentScreen` to `Screen.MyServices`. Similarly, for any navigation from `Screen.Profile` to `Screen.ProfileDetail`, calling `goBack()` should return to `Screen.Profile`.

**Validates: Requirements 9.5, 9.6**


## Error Handling

Since this is a frontend-only spec, all error handling is in the presentation and data layers of the KMP app.

### Network Errors (Booking Fetch / Cancel)

| Scenario | UI Behavior |
|---|---|
| Booking list fetch fails (network error) | `MyServicesUiState.Error(message)` — shows error message with "Retry" button |
| Booking detail fetch fails | `BookingDetailUiState.Error(message)` — shows error message with "Retry" button |
| Booking cancellation fails | `CancelState.Error(message)` — shows error snackbar, booking remains in current state |
| 401 Unauthorized on any API call | Handled by existing ApiClient auth interceptor (refresh → retry → navigate to Auth) |
| Booking not found (404) | `BookingDetailUiState.Error("Booking not found")` |

### User Data Errors

| Scenario | UI Behavior |
|---|---|
| User data unavailable | ProfileScreen/ProfileDialog show empty strings for missing fields |
| Logout fails | Show error snackbar, remain on current screen |

### Navigation Edge Cases

| Scenario | Behavior |
|---|---|
| Back pressed on tab screen with empty stack | No-op (handled by existing `BackHandler` + `canGoBack` check) |
| Rapid tab switching | `AppNavigator.navigateTo` is synchronous on main thread, no race conditions |

## Testing Strategy

### Property-Based Testing

Property-based testing library: **Kotest** with `kotest-property` for KMP common tests.

Each property test runs a minimum of 100 iterations with randomly generated inputs. Each test is tagged with a comment referencing the design property:

```
// Feature: navigation-order-management, Property {N}: {property_text}
```

Property tests to implement (one test per property):

1. **Tab navigation property** (Property 1): Generate random `BottomNavTab` values. For each, simulate a tab tap and verify `AppNavigator.currentScreen` matches the expected `Screen`.

2. **Bottom bar visibility property** (Property 2): Generate random `Screen` instances (including all sealed class variants with random parameters). Verify the `showBottomBar` logic returns true only for Home, MyServices, Profile.

3. **Profile data display property** (Property 3): Generate random `User` objects with varying name/email/phone combinations. Verify `ProfileUiState` contains the correct values and that the `ProfileDialog` composable receives the correct data.

4. **Logout navigation property** (Property 4): Generate random authenticated states. Invoke logout, verify `AppNavigator.currentScreen` becomes `Screen.Auth` after `LogoutUseCase` completes.

5. **Booking sort order property** (Property 5): Generate random lists of `BookingDetail` with random `scheduledDateTime` values. Pass through `MyServicesViewModel` logic and verify the output list is sorted descending.

6. **Booking field rendering property** (Property 6): Generate random `BookingDetail` objects. Verify the card/detail rendering functions receive all required fields.

7. **Status color mapping property** (Property 7): Generate random booking status strings from the valid set. Verify each maps to the correct color value.

8. **Booking tap navigation property** (Property 8): Generate random booking IDs. Simulate card tap and verify `AppNavigator.currentScreen` is `BookingDetailView` with the correct ID.

9. **Cancel button visibility property** (Property 9): Generate random booking status strings. Verify the cancel button visibility function returns true only for PENDING and CONFIRMED.

10. **MyServicesViewModel state mapping property** (Property 10): Generate random `Result<List<BookingDetail>>` values (success with items, success empty, failure). Verify the ViewModel maps each to the correct `MyServicesUiState` variant.

11. **BookingDetailViewModel state mapping property** (Property 11): Generate random `Result<BookingDetail>` values. Verify correct `BookingDetailUiState` mapping.

12. **Cancellation flow property** (Property 12): Generate random cancellation results (success/failure). Verify state transitions: Idle → Loading → Success/Error, and that the booking state updates correctly on success or remains unchanged on failure.

13. **Back navigation property** (Property 13): Generate random navigation sequences (tab → detail → back). Verify `goBack()` returns to the originating tab screen.

### Unit Testing

Unit tests complement property tests for specific examples, edge cases, and integration points:

- **Empty bookings list**: Verify `MyServicesUiState.Empty` is emitted when the use case returns an empty list.
- **Profile dialog dismiss**: Verify tapping outside the dialog dismisses it without side effects.
- **Saved/Favourites "Coming Soon"**: Verify the menu item shows a placeholder indicator.
- **Shimmer loading states**: Verify shimmer placeholders render during Loading state for both MyServicesScreen and BookingDetailScreen.
- **Cancellation confirmation dialog**: Verify the dialog shows refund estimate text before confirming.
- **Cancel button disabled during loading**: Verify the button is disabled when `CancelState.Loading`.
- **ProfileDetailScreen back navigation**: Verify back arrow navigates to ProfileScreen.
- **Koin DI integration**: Verify all new ViewModels resolve correctly from the Koin module.

### Test Organization

```
Occasi/composeApp/src/commonTest/kotlin/org/occasi/project/
  presentation/navigation/
    BottomNavPropertyTest.kt          — Properties 1, 2
    NavigationBackStackPropertyTest.kt — Property 13
  presentation/profile/
    ProfileViewModelPropertyTest.kt   — Properties 3, 4
  presentation/myservices/
    MyServicesViewModelPropertyTest.kt — Properties 5, 7, 8, 10
  presentation/bookingdetail/
    BookingDetailViewModelPropertyTest.kt — Properties 6, 9, 11, 12
```
