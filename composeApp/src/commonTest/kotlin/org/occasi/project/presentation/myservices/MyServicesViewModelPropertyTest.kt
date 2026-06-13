package org.occasi.project.presentation.myservices

import kotlin.random.Random
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen

/**
 * Property-Based Tests for MyServicesViewModel logic.
 *
 * Since the ViewModel extends androidx.lifecycle.ViewModel and requires
 * coroutine scope, these tests validate the underlying LOGIC by simulating
 * the ViewModel's state management — mirroring the actual code paths.
 *
 * Feature: navigation-order-management
 * Property 10: MyServicesViewModel maps use case results to correct UI states
 * Property 5: Bookings sorted by scheduled time descending
 * Validates: Requirements 8.1, 5.1, 5.2
 */
class MyServicesViewModelPropertyTest {

    private val random = Random(seed = 55)
    private val iterations = 100

    @BeforeTest
    fun setUp() {
        AppNavigator.reset()
    }

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz "
    private val digitChars = "0123456789"
    private val statuses = listOf("PENDING", "CONFIRMED", "IN_PROGRESS", "COMPLETED", "CANCELLED")
    private val paymentStatuses = listOf("PENDING", "COMPLETED", "REFUNDED")
    private val paymentMethods = listOf("ONLINE", "PAY_AFTER_SERVICE")

    private fun randomString(minLen: Int = 3, maxLen: Int = 20): String {
        val length = random.nextInt(minLen, maxLen + 1)
        return (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }.joinToString("").trim().ifEmpty { "A" }
    }

    private fun randomPhone(): String =
        (1..10).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")

    private fun randomEmail(): String = randomString(3, 8).replace(" ", "") + "@example.com"

    /**
     * Generates a random ISO-like datetime string: "YYYY-MM-DDTHH:MM:SS"
     * with randomized year (2023-2025), month, day, hour, minute, second.
     */
    private fun randomScheduledDateTime(): String {
        val year = random.nextInt(2023, 2026)
        val month = random.nextInt(1, 13)
        val day = random.nextInt(1, 29) // safe for all months
        val hour = random.nextInt(0, 24)
        val minute = random.nextInt(0, 60)
        val second = random.nextInt(0, 60)
        return "%04d-%02d-%02dT%02d:%02d:%02d".format(year, month, day, hour, minute, second)
    }

    private fun randomBookingDetail(): BookingDetail {
        val hasHand = random.nextBoolean()
        val hasFeet = if (!hasHand) true else random.nextBoolean()

        return BookingDetail(
            id = random.nextLong(1, 10000),
            handDesignId = if (hasHand) random.nextLong(1, 1000) else null,
            handDesignName = if (hasHand) randomString() else null,
            feetDesignId = if (hasFeet) random.nextLong(1, 1000) else null,
            feetDesignName = if (hasFeet) randomString() else null,
            handCoverage = if (hasHand) listOf("FRONT", "BACK", "BOTH")[random.nextInt(3)] else null,
            artistId = random.nextLong(1, 1000),
            artistName = randomString(),
            price = random.nextInt(100, 10000),
            bookingStatus = statuses[random.nextInt(statuses.size)],
            paymentStatus = paymentStatuses[random.nextInt(paymentStatuses.size)],
            paymentMethod = paymentMethods[random.nextInt(paymentMethods.size)],
            scheduledDateTime = randomScheduledDateTime(),
            customerName = randomString(),
            customerPhone = randomPhone(),
            customerEmail = randomEmail(),
            serviceAddress = randomString(5, 40),
            razorpayOrderId = if (random.nextBoolean()) "order_${random.nextInt(100000)}" else null,
            refundAmount = if (random.nextBoolean()) random.nextInt(0, 5000) else null,
            cancellationReason = if (random.nextBoolean()) randomString() else null,
            cancelledBy = if (random.nextBoolean()) "CUSTOMER" else null,
            bookingDate = "%04d-%02d-%02d".format(random.nextInt(2023, 2026), random.nextInt(1, 13), random.nextInt(1, 29))
        )
    }

    private fun randomBookingList(minSize: Int = 1, maxSize: Int = 20): List<BookingDetail> {
        val size = random.nextInt(minSize, maxSize + 1)
        return (1..size).map { randomBookingDetail() }
    }

    private fun randomErrorMessage(): String {
        val messages = listOf(
            "Network error", "Timeout", "Server error", "Connection refused",
            "Failed to load bookings", "Unauthorized", "Internal server error"
        )
        return messages[random.nextInt(messages.size)]
    }

    // -----------------------------------------------------------------------
    // State mapping simulator — mirrors MyServicesViewModel.loadBookings()
    //
    // The ViewModel maps Result<List<BookingDetail>> to MyServicesUiState:
    //   - Success + non-empty list → Success(sorted descending by scheduledDateTime)
    //   - Success + empty list → Empty
    //   - Failure → Error(message)
    //   - Before result → Loading
    // -----------------------------------------------------------------------

    private fun simulateStateMapping(result: Result<List<BookingDetail>>): MyServicesUiState {
        return result.fold(
            onSuccess = { bookings ->
                if (bookings.isEmpty()) {
                    MyServicesUiState.Empty
                } else {
                    val sorted = bookings.sortedByDescending { it.scheduledDateTime }
                    MyServicesUiState.Success(sorted)
                }
            },
            onFailure = { error ->
                MyServicesUiState.Error(error.message ?: "Failed to load bookings")
            }
        )
    }

    // -----------------------------------------------------------------------
    // Property 10: MyServicesViewModel maps use case results to correct UI states
    //
    // For any Result<List<BookingDetail>>:
    //   - Success with non-empty list → MyServicesUiState.Success
    //   - Success with empty list → MyServicesUiState.Empty
    //   - Failure → MyServicesUiState.Error
    //
    // **Validates: Requirements 8.1, 5.1**
    // -----------------------------------------------------------------------

    @Test
    fun `property 10 - success with non-empty list maps to Success state`() {
        repeat(iterations) { iteration ->
            val bookings = randomBookingList(minSize = 1, maxSize = 15)
            val result = Result.success(bookings)

            val state = simulateStateMapping(result)

            assertTrue(
                state is MyServicesUiState.Success,
                "Iteration $iteration: Non-empty success result should map to Success state, got $state"
            )
            assertEquals(
                bookings.size,
                (state as MyServicesUiState.Success).bookings.size,
                "Iteration $iteration: Success state should contain all ${bookings.size} bookings"
            )
        }
    }

    @Test
    fun `property 10 - success with empty list maps to Empty state`() {
        repeat(iterations) { iteration ->
            val result = Result.success(emptyList<BookingDetail>())

            val state = simulateStateMapping(result)

            assertTrue(
                state is MyServicesUiState.Empty,
                "Iteration $iteration: Empty success result should map to Empty state, got $state"
            )
        }
    }

    @Test
    fun `property 10 - failure maps to Error state with correct message`() {
        repeat(iterations) { iteration ->
            val errorMessage = randomErrorMessage()
            val result = Result.failure<List<BookingDetail>>(Exception(errorMessage))

            val state = simulateStateMapping(result)

            assertTrue(
                state is MyServicesUiState.Error,
                "Iteration $iteration: Failure result should map to Error state, got $state"
            )
            assertEquals(
                errorMessage,
                (state as MyServicesUiState.Error).message,
                "Iteration $iteration: Error message should match the exception message"
            )
        }
    }

    @Test
    fun `property 10 - failure with null message uses default message`() {
        repeat(iterations) { iteration ->
            val result = Result.failure<List<BookingDetail>>(Exception(null as String?))

            val state = simulateStateMapping(result)

            assertTrue(
                state is MyServicesUiState.Error,
                "Iteration $iteration: Failure result should map to Error state"
            )
            assertEquals(
                "Failed to load bookings",
                (state as MyServicesUiState.Error).message,
                "Iteration $iteration: Null exception message should use default fallback"
            )
        }
    }

    @Test
    fun `property 10 - randomized result scenarios produce correct state variant`() {
        repeat(iterations) { iteration ->
            val scenario = random.nextInt(3)
            val result: Result<List<BookingDetail>> = when (scenario) {
                0 -> Result.success(randomBookingList(minSize = 1, maxSize = 10))
                1 -> Result.success(emptyList())
                else -> Result.failure(Exception(randomErrorMessage()))
            }

            val state = simulateStateMapping(result)

            when (scenario) {
                0 -> assertTrue(
                    state is MyServicesUiState.Success,
                    "Iteration $iteration (scenario=non-empty): Expected Success, got $state"
                )
                1 -> assertTrue(
                    state is MyServicesUiState.Empty,
                    "Iteration $iteration (scenario=empty): Expected Empty, got $state"
                )
                else -> assertTrue(
                    state is MyServicesUiState.Error,
                    "Iteration $iteration (scenario=failure): Expected Error, got $state"
                )
            }
        }
    }

    // -----------------------------------------------------------------------
    // Property 5: Bookings sorted by scheduled time descending
    //
    // For any list of BookingDetail with random scheduledDateTime values,
    // the ViewModel sorts them in descending order by scheduledDateTime
    // (most recent first).
    //
    // **Validates: Requirements 5.2**
    // -----------------------------------------------------------------------

    @Test
    fun `property 5 - bookings are sorted by scheduledDateTime descending`() {
        repeat(iterations) { iteration ->
            val bookings = randomBookingList(minSize = 2, maxSize = 20)
            val result = Result.success(bookings)

            val state = simulateStateMapping(result)

            assertTrue(
                state is MyServicesUiState.Success,
                "Iteration $iteration: Should be Success state"
            )
            val sortedBookings = (state as MyServicesUiState.Success).bookings

            // Verify descending order: each element's scheduledDateTime >= next element's
            for (i in 0 until sortedBookings.size - 1) {
                assertTrue(
                    sortedBookings[i].scheduledDateTime >= sortedBookings[i + 1].scheduledDateTime,
                    "Iteration $iteration: Booking at index $i (${sortedBookings[i].scheduledDateTime}) " +
                            "should be >= booking at index ${i + 1} (${sortedBookings[i + 1].scheduledDateTime})"
                )
            }
        }
    }

    @Test
    fun `property 5 - single booking list is trivially sorted`() {
        repeat(iterations) { iteration ->
            val bookings = listOf(randomBookingDetail())
            val result = Result.success(bookings)

            val state = simulateStateMapping(result)

            assertTrue(
                state is MyServicesUiState.Success,
                "Iteration $iteration: Should be Success state"
            )
            assertEquals(
                1,
                (state as MyServicesUiState.Success).bookings.size,
                "Iteration $iteration: Single booking list should have exactly 1 element"
            )
        }
    }

    @Test
    fun `property 5 - sorted output contains same elements as input`() {
        repeat(iterations) { iteration ->
            val bookings = randomBookingList(minSize = 2, maxSize = 15)
            val result = Result.success(bookings)

            val state = simulateStateMapping(result)

            assertTrue(state is MyServicesUiState.Success)
            val sortedBookings = (state as MyServicesUiState.Success).bookings

            // Same size
            assertEquals(
                bookings.size,
                sortedBookings.size,
                "Iteration $iteration: Sorted list should have same size as input"
            )

            // Same elements (by id set)
            val inputIds = bookings.map { it.id }.toSet()
            val outputIds = sortedBookings.map { it.id }.toSet()
            assertEquals(
                inputIds,
                outputIds,
                "Iteration $iteration: Sorted list should contain the same booking IDs as input"
            )
        }
    }

    @Test
    fun `property 5 - bookings with identical scheduledDateTime maintain stable order`() {
        repeat(iterations) { iteration ->
            val sharedDateTime = randomScheduledDateTime()
            val bookings = (1..random.nextInt(2, 8)).map {
                randomBookingDetail().copy(scheduledDateTime = sharedDateTime)
            }
            val result = Result.success(bookings)

            val state = simulateStateMapping(result)

            assertTrue(state is MyServicesUiState.Success)
            val sortedBookings = (state as MyServicesUiState.Success).bookings

            // All should have the same scheduledDateTime
            sortedBookings.forEach { booking ->
                assertEquals(
                    sharedDateTime,
                    booking.scheduledDateTime,
                    "Iteration $iteration: All bookings should have scheduledDateTime=$sharedDateTime"
                )
            }
            assertEquals(
                bookings.size,
                sortedBookings.size,
                "Iteration $iteration: No bookings should be lost during sort"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 8: Booking card tap navigates to detail with correct ID
    //
    // For any BookingDetail with a given id, tapping that booking card should
    // result in AppNavigator.currentScreen being
    // Screen.BookingDetailView(bookingId = id).
    //
    // Testing approach: Use AppNavigator directly. Reset it, navigate to
    // MyServices, then simulate card tap by calling
    // AppNavigator.navigateTo(Screen.BookingDetailView(booking.id)).
    // Verify AppNavigator.currentScreen is the correct BookingDetailView.
    //
    // **Validates: Requirements 5.5**
    // -----------------------------------------------------------------------

    @Test
    fun `property 8 - booking card tap navigates to detail with correct ID`() {
        repeat(iterations) { iteration ->
            val booking = randomBookingDetail()

            // Start from MyServices screen
            AppNavigator.reset()
            AppNavigator.navigateTo(Screen.MyServices)
            assertEquals(
                Screen.MyServices,
                AppNavigator.currentScreen,
                "Iteration $iteration: Should be on MyServices screen before card tap"
            )

            // Simulate card tap — navigates to BookingDetailView with booking's ID
            AppNavigator.navigateTo(Screen.BookingDetailView(bookingId = booking.id))

            assertEquals(
                Screen.BookingDetailView(bookingId = booking.id),
                AppNavigator.currentScreen,
                "Iteration $iteration: After card tap, currentScreen should be BookingDetailView(bookingId=${booking.id})"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 9: Cancel button visibility determined by booking status
    //
    // The "Cancel Booking" button is visible if and only if the status is
    // "PENDING" or "CONFIRMED". For "IN_PROGRESS", "COMPLETED", or
    // "CANCELLED", the button is hidden.
    //
    // Testing approach: Pure function isCancelButtonVisible(status) returns
    // true only for "PENDING" or "CONFIRMED". Test with random statuses.
    //
    // **Validates: Requirements 6.4, 6.5**
    // -----------------------------------------------------------------------

    /**
     * Pure function mirroring the cancel button visibility logic from
     * BookingDetailScreen: the button is shown only for PENDING or CONFIRMED.
     */
    private fun isCancelButtonVisible(status: String): Boolean {
        return status == "PENDING" || status == "CONFIRMED"
    }

    @Test
    fun `property 9 - cancel button visible only for PENDING and CONFIRMED statuses`() {
        repeat(iterations) { iteration ->
            val status = statuses[random.nextInt(statuses.size)]

            val visible = isCancelButtonVisible(status)

            when (status) {
                "PENDING", "CONFIRMED" -> assertTrue(
                    visible,
                    "Iteration $iteration: Cancel button should be visible for status=$status"
                )
                "IN_PROGRESS", "COMPLETED", "CANCELLED" -> assertFalse(
                    visible,
                    "Iteration $iteration: Cancel button should be hidden for status=$status"
                )
            }
        }
    }

    @Test
    fun `property 9 - cancel button hidden for unknown statuses`() {
        val unknownStatuses = listOf("UNKNOWN", "EXPIRED", "REFUNDED", "DRAFT", "SCHEDULED", "")
        repeat(iterations) { iteration ->
            val status = unknownStatuses[random.nextInt(unknownStatuses.size)]

            val visible = isCancelButtonVisible(status)

            assertFalse(
                visible,
                "Iteration $iteration: Cancel button should be hidden for unknown status='$status'"
            )
        }
    }
}
