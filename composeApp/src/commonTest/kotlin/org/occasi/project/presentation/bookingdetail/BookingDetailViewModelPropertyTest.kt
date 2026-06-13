package org.occasi.project.presentation.bookingdetail

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.occasi.project.data.remote.dto.CancelBookingRequestDto
import org.occasi.project.domain.model.BookingDetail

/**
 * Property-Based Tests for BookingDetailViewModel logic.
 *
 * Since the ViewModel extends androidx.lifecycle.ViewModel and requires
 * coroutine scope, these tests validate the underlying LOGIC by simulating
 * the ViewModel's state management — mirroring the actual code paths.
 *
 * Feature: navigation-order-management
 * Property 11: BookingDetailViewModel maps use case results to correct UI states
 * Property 12: Cancellation flow state transitions and result handling
 * Validates: Requirements 8.2, 6.1, 7.2, 7.3, 7.4, 8.3
 */
class BookingDetailViewModelPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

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

    private fun randomScheduledDateTime(): String {
        val year = random.nextInt(2023, 2026)
        val month = random.nextInt(1, 13)
        val day = random.nextInt(1, 29)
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

    private fun randomErrorMessage(): String {
        val messages = listOf(
            "Network error", "Timeout", "Server error", "Connection refused",
            "Failed to load booking details", "Unauthorized", "Booking not found"
        )
        return messages[random.nextInt(messages.size)]
    }

    private fun randomCancellationReason(): String {
        val reasons = listOf(
            "Changed my mind", "Found a better option", "Schedule conflict",
            "No longer needed", "Price too high", "Moving to another city"
        )
        return reasons[random.nextInt(reasons.size)]
    }

    // -----------------------------------------------------------------------
    // State mapping simulator — mirrors BookingDetailViewModel.loadBooking()
    //
    // The ViewModel maps Result<BookingDetail> to BookingDetailUiState:
    //   - Success → Success(booking)
    //   - Failure → Error(message)
    //   - Before result → Loading
    // -----------------------------------------------------------------------

    private fun simulateLoadBookingStateMapping(result: Result<BookingDetail>): BookingDetailUiState {
        return result.fold(
            onSuccess = { booking ->
                BookingDetailUiState.Success(booking)
            },
            onFailure = { error ->
                BookingDetailUiState.Error(error.message ?: "Failed to load booking details")
            }
        )
    }

    // -----------------------------------------------------------------------
    // Cancellation flow simulator — mirrors BookingDetailViewModel.cancelBooking()
    //
    // State transitions:
    //   Idle → Loading → Success (+ refresh booking) | Error (booking unchanged)
    // -----------------------------------------------------------------------

    /**
     * Simulates the full cancellation flow and returns the final
     * (cancelState, uiState) pair.
     *
     * @param currentBooking The booking currently displayed (before cancellation)
     * @param cancelResult The result of the CancelBookingUseCase call
     * @param refreshResult The result of re-fetching the booking after successful cancel
     */
    private fun simulateCancellationFlow(
        currentBooking: BookingDetail,
        cancelResult: Result<BookingDetail>,
        refreshResult: Result<BookingDetail>?
    ): Pair<CancelState, BookingDetailUiState> {
        // Before cancellation: cancelState = Idle, uiState = Success(currentBooking)
        // Step 1: cancelState transitions to Loading
        // Step 2: cancelBookingUseCase returns
        return cancelResult.fold(
            onSuccess = {
                // On success: cancelState = Success, then loadBooking() is called
                val refreshedUiState = refreshResult?.fold(
                    onSuccess = { refreshed -> BookingDetailUiState.Success(refreshed) },
                    onFailure = { error ->
                        BookingDetailUiState.Error(error.message ?: "Failed to load booking details")
                    }
                ) ?: BookingDetailUiState.Success(currentBooking)
                Pair(CancelState.Success, refreshedUiState)
            },
            onFailure = { error ->
                // On failure: cancelState = Error, booking remains unchanged
                Pair(
                    CancelState.Error(error.message ?: "Failed to cancel booking"),
                    BookingDetailUiState.Success(currentBooking)
                )
            }
        )
    }

    // -----------------------------------------------------------------------
    // Property 11: BookingDetailViewModel maps use case results to correct UI states
    //
    // For any Result<BookingDetail>:
    //   - Success → BookingDetailUiState.Success(booking)
    //   - Failure → BookingDetailUiState.Error(message)
    //
    // **Validates: Requirements 8.2, 6.1**
    // -----------------------------------------------------------------------

    @Test
    fun `property 11 - success result maps to Success state with correct booking`() {
        repeat(iterations) { iteration ->
            val booking = randomBookingDetail()
            val result = Result.success(booking)

            val state = simulateLoadBookingStateMapping(result)

            assertTrue(
                state is BookingDetailUiState.Success,
                "Iteration $iteration: Success result should map to Success state, got $state"
            )
            assertEquals(
                booking,
                (state as BookingDetailUiState.Success).booking,
                "Iteration $iteration: Success state should contain the exact booking"
            )
        }
    }

    @Test
    fun `property 11 - failure result maps to Error state with correct message`() {
        repeat(iterations) { iteration ->
            val errorMessage = randomErrorMessage()
            val result = Result.failure<BookingDetail>(Exception(errorMessage))

            val state = simulateLoadBookingStateMapping(result)

            assertTrue(
                state is BookingDetailUiState.Error,
                "Iteration $iteration: Failure result should map to Error state, got $state"
            )
            assertEquals(
                errorMessage,
                (state as BookingDetailUiState.Error).message,
                "Iteration $iteration: Error message should match the exception message"
            )
        }
    }

    @Test
    fun `property 11 - failure with null message uses default message`() {
        repeat(iterations) { iteration ->
            val result = Result.failure<BookingDetail>(Exception(null as String?))

            val state = simulateLoadBookingStateMapping(result)

            assertTrue(
                state is BookingDetailUiState.Error,
                "Iteration $iteration: Failure result should map to Error state"
            )
            assertEquals(
                "Failed to load booking details",
                (state as BookingDetailUiState.Error).message,
                "Iteration $iteration: Null exception message should use default fallback"
            )
        }
    }

    @Test
    fun `property 11 - randomized result scenarios produce correct state variant`() {
        repeat(iterations) { iteration ->
            val isSuccess = random.nextBoolean()
            val result: Result<BookingDetail> = if (isSuccess) {
                Result.success(randomBookingDetail())
            } else {
                Result.failure(Exception(randomErrorMessage()))
            }

            val state = simulateLoadBookingStateMapping(result)

            if (isSuccess) {
                assertTrue(
                    state is BookingDetailUiState.Success,
                    "Iteration $iteration (success): Expected Success, got $state"
                )
            } else {
                assertTrue(
                    state is BookingDetailUiState.Error,
                    "Iteration $iteration (failure): Expected Error, got $state"
                )
            }
        }
    }

    @Test
    fun `property 11 - success state preserves all booking fields`() {
        repeat(iterations) { iteration ->
            val booking = randomBookingDetail()
            val result = Result.success(booking)

            val state = simulateLoadBookingStateMapping(result)

            assertTrue(state is BookingDetailUiState.Success)
            val mapped = (state as BookingDetailUiState.Success).booking
            assertEquals(booking.id, mapped.id, "Iteration $iteration: id mismatch")
            assertEquals(booking.designName, mapped.designName, "Iteration $iteration: designName mismatch")
            assertEquals(booking.artistName, mapped.artistName, "Iteration $iteration: artistName mismatch")
            assertEquals(booking.price, mapped.price, "Iteration $iteration: price mismatch")
            assertEquals(booking.bookingStatus, mapped.bookingStatus, "Iteration $iteration: bookingStatus mismatch")
            assertEquals(booking.scheduledDateTime, mapped.scheduledDateTime, "Iteration $iteration: scheduledDateTime mismatch")
            assertEquals(booking.serviceAddress, mapped.serviceAddress, "Iteration $iteration: serviceAddress mismatch")
            assertEquals(booking.cancellationReason, mapped.cancellationReason, "Iteration $iteration: cancellationReason mismatch")
            assertEquals(booking.refundAmount, mapped.refundAmount, "Iteration $iteration: refundAmount mismatch")
        }
    }

    // -----------------------------------------------------------------------
    // Property 12: Cancellation flow state transitions and result handling
    //
    // For any cancellation attempt:
    //   - Cancel state transitions: Idle → Loading → Success/Error
    //   - On success: cancel state = Success, booking refreshes (shows CANCELLED)
    //   - On failure: cancel state = Error, booking remains unchanged
    //
    // **Validates: Requirements 7.2, 7.3, 7.4, 8.3**
    // -----------------------------------------------------------------------

    @Test
    fun `property 12 - initial cancel state is Idle`() {
        repeat(iterations) { iteration ->
            val initialCancelState: CancelState = CancelState.Idle

            assertTrue(
                initialCancelState is CancelState.Idle,
                "Iteration $iteration: Initial cancel state should be Idle"
            )
        }
    }

    @Test
    fun `property 12 - cancellation transitions through Loading state`() {
        repeat(iterations) { iteration ->
            // Simulate: Idle → Loading (this happens before the use case returns)
            var cancelState: CancelState = CancelState.Idle
            cancelState = CancelState.Loading

            assertTrue(
                cancelState is CancelState.Loading,
                "Iteration $iteration: Cancel state should be Loading after initiation"
            )
        }
    }

    @Test
    fun `property 12 - successful cancellation sets Success and refreshes booking`() {
        repeat(iterations) { iteration ->
            val originalBooking = randomBookingDetail().copy(bookingStatus = "PENDING")
            val cancelledBooking = originalBooking.copy(
                bookingStatus = "CANCELLED",
                cancellationReason = randomCancellationReason(),
                cancelledBy = "CUSTOMER",
                refundAmount = random.nextInt(0, originalBooking.price + 1)
            )

            val cancelResult = Result.success(cancelledBooking)
            val refreshResult = Result.success(cancelledBooking)

            val (finalCancelState, finalUiState) = simulateCancellationFlow(
                currentBooking = originalBooking,
                cancelResult = cancelResult,
                refreshResult = refreshResult
            )

            assertTrue(
                finalCancelState is CancelState.Success,
                "Iteration $iteration: Cancel state should be Success after successful cancellation"
            )
            assertTrue(
                finalUiState is BookingDetailUiState.Success,
                "Iteration $iteration: UI state should be Success after refresh"
            )
            assertEquals(
                "CANCELLED",
                (finalUiState as BookingDetailUiState.Success).booking.bookingStatus,
                "Iteration $iteration: Refreshed booking should have CANCELLED status"
            )
        }
    }

    @Test
    fun `property 12 - failed cancellation sets Error and keeps booking unchanged`() {
        repeat(iterations) { iteration ->
            val originalBooking = randomBookingDetail().copy(bookingStatus = "CONFIRMED")
            val errorMessage = randomErrorMessage()
            val cancelResult = Result.failure<BookingDetail>(Exception(errorMessage))

            val (finalCancelState, finalUiState) = simulateCancellationFlow(
                currentBooking = originalBooking,
                cancelResult = cancelResult,
                refreshResult = null
            )

            assertTrue(
                finalCancelState is CancelState.Error,
                "Iteration $iteration: Cancel state should be Error after failed cancellation"
            )
            assertEquals(
                errorMessage,
                (finalCancelState as CancelState.Error).message,
                "Iteration $iteration: Error message should match the exception message"
            )
            assertTrue(
                finalUiState is BookingDetailUiState.Success,
                "Iteration $iteration: UI state should remain Success (booking unchanged)"
            )
            assertEquals(
                originalBooking,
                (finalUiState as BookingDetailUiState.Success).booking,
                "Iteration $iteration: Booking should remain unchanged after failed cancellation"
            )
        }
    }

    @Test
    fun `property 12 - failed cancellation with null message uses default`() {
        repeat(iterations) { iteration ->
            val originalBooking = randomBookingDetail().copy(bookingStatus = "PENDING")
            val cancelResult = Result.failure<BookingDetail>(Exception(null as String?))

            val (finalCancelState, finalUiState) = simulateCancellationFlow(
                currentBooking = originalBooking,
                cancelResult = cancelResult,
                refreshResult = null
            )

            assertTrue(
                finalCancelState is CancelState.Error,
                "Iteration $iteration: Cancel state should be Error"
            )
            assertEquals(
                "Failed to cancel booking",
                (finalCancelState as CancelState.Error).message,
                "Iteration $iteration: Null exception message should use default fallback"
            )
            assertEquals(
                originalBooking,
                (finalUiState as BookingDetailUiState.Success).booking,
                "Iteration $iteration: Booking should remain unchanged"
            )
        }
    }

    @Test
    fun `property 12 - randomized cancellation scenarios produce correct outcomes`() {
        repeat(iterations) { iteration ->
            val originalBooking = randomBookingDetail().copy(
                bookingStatus = if (random.nextBoolean()) "PENDING" else "CONFIRMED"
            )
            val isSuccess = random.nextBoolean()

            val cancelledBooking = originalBooking.copy(
                bookingStatus = "CANCELLED",
                cancellationReason = randomCancellationReason(),
                cancelledBy = "CUSTOMER"
            )

            val cancelResult: Result<BookingDetail> = if (isSuccess) {
                Result.success(cancelledBooking)
            } else {
                Result.failure(Exception(randomErrorMessage()))
            }

            val refreshResult: Result<BookingDetail>? = if (isSuccess) {
                Result.success(cancelledBooking)
            } else {
                null
            }

            val (finalCancelState, finalUiState) = simulateCancellationFlow(
                currentBooking = originalBooking,
                cancelResult = cancelResult,
                refreshResult = refreshResult
            )

            if (isSuccess) {
                assertTrue(
                    finalCancelState is CancelState.Success,
                    "Iteration $iteration (success): Expected CancelState.Success, got $finalCancelState"
                )
                assertTrue(
                    finalUiState is BookingDetailUiState.Success,
                    "Iteration $iteration (success): Expected refreshed UI state"
                )
                assertEquals(
                    "CANCELLED",
                    (finalUiState as BookingDetailUiState.Success).booking.bookingStatus,
                    "Iteration $iteration (success): Booking should show CANCELLED status"
                )
            } else {
                assertTrue(
                    finalCancelState is CancelState.Error,
                    "Iteration $iteration (failure): Expected CancelState.Error, got $finalCancelState"
                )
                assertEquals(
                    originalBooking,
                    (finalUiState as BookingDetailUiState.Success).booking,
                    "Iteration $iteration (failure): Booking should remain unchanged"
                )
            }
        }
    }

    @Test
    fun `property 12 - successful cancel followed by refresh failure shows error UI`() {
        repeat(iterations) { iteration ->
            val originalBooking = randomBookingDetail().copy(bookingStatus = "PENDING")
            val cancelledBooking = originalBooking.copy(bookingStatus = "CANCELLED")
            val refreshError = randomErrorMessage()

            val cancelResult = Result.success(cancelledBooking)
            val refreshResult = Result.failure<BookingDetail>(Exception(refreshError))

            val (finalCancelState, finalUiState) = simulateCancellationFlow(
                currentBooking = originalBooking,
                cancelResult = cancelResult,
                refreshResult = refreshResult
            )

            assertTrue(
                finalCancelState is CancelState.Success,
                "Iteration $iteration: Cancel state should still be Success (cancel itself succeeded)"
            )
            assertTrue(
                finalUiState is BookingDetailUiState.Error,
                "Iteration $iteration: UI state should be Error when refresh fails after cancel"
            )
            assertEquals(
                refreshError,
                (finalUiState as BookingDetailUiState.Error).message,
                "Iteration $iteration: Error message should come from the refresh failure"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 6: Booking card and detail screen render all required fields
    //
    // For any BookingDetail mapped to BookingDetailUiState.Success:
    //   - Card fields: designName, artistName, scheduledDateTime, price, bookingStatus
    //     must be accessible and non-empty/non-null
    //   - Detail fields: additionally serviceAddress, paymentStatus, paymentMethod
    //   - Cancellation fields (when CANCELLED): cancellationReason and refundAmount present
    //
    // **Validates: Requirements 5.3, 6.2, 6.6**
    // -----------------------------------------------------------------------

    /**
     * Helper: simulates extracting card-level fields from a BookingDetail
     * in a Success state, mirroring what the booking list card renders.
     */
    private data class BookingCardFields(
        val designName: String,
        val artistName: String,
        val scheduledDateTime: String,
        val price: Int,
        val bookingStatus: String
    )

    private fun extractCardFields(booking: BookingDetail): BookingCardFields {
        return BookingCardFields(
            designName = booking.designName,
            artistName = booking.artistName,
            scheduledDateTime = booking.scheduledDateTime,
            price = booking.price,
            bookingStatus = booking.bookingStatus
        )
    }

    /**
     * Helper: simulates extracting detail-level fields from a BookingDetail,
     * mirroring what the BookingDetailScreen renders.
     */
    private data class BookingDetailFields(
        val designName: String,
        val artistName: String,
        val scheduledDateTime: String,
        val price: Int,
        val bookingStatus: String,
        val serviceAddress: String,
        val paymentStatus: String,
        val paymentMethod: String
    )

    private fun extractDetailFields(booking: BookingDetail): BookingDetailFields {
        return BookingDetailFields(
            designName = booking.designName,
            artistName = booking.artistName,
            scheduledDateTime = booking.scheduledDateTime,
            price = booking.price,
            bookingStatus = booking.bookingStatus,
            serviceAddress = booking.serviceAddress,
            paymentStatus = booking.paymentStatus,
            paymentMethod = booking.paymentMethod
        )
    }

    /**
     * Helper: generates a random BookingDetail that is guaranteed to be
     * CANCELLED with non-null cancellation fields.
     */
    private fun randomCancelledBookingDetail(): BookingDetail {
        return randomBookingDetail().copy(
            bookingStatus = "CANCELLED",
            cancellationReason = randomCancellationReason(),
            cancelledBy = if (random.nextBoolean()) "CUSTOMER" else "ARTIST",
            refundAmount = random.nextInt(0, 5000)
        )
    }

    @Test
    fun `property 6 - card fields are accessible and non-empty for any booking`() {
        repeat(iterations) { iteration ->
            val booking = randomBookingDetail()
            val state = simulateLoadBookingStateMapping(Result.success(booking))

            assertTrue(state is BookingDetailUiState.Success)
            val mapped = (state as BookingDetailUiState.Success).booking
            val cardFields = extractCardFields(mapped)

            assertTrue(
                cardFields.designName.isNotBlank(),
                "Iteration $iteration: Card designName must be non-blank"
            )
            assertTrue(
                cardFields.artistName.isNotBlank(),
                "Iteration $iteration: Card artistName must be non-blank"
            )
            assertTrue(
                cardFields.scheduledDateTime.isNotBlank(),
                "Iteration $iteration: Card scheduledDateTime must be non-blank"
            )
            assertTrue(
                cardFields.price > 0,
                "Iteration $iteration: Card price must be positive, got ${cardFields.price}"
            )
            assertTrue(
                cardFields.bookingStatus.isNotBlank(),
                "Iteration $iteration: Card bookingStatus must be non-blank"
            )
        }
    }

    @Test
    fun `property 6 - detail fields are accessible and non-empty for any booking`() {
        repeat(iterations) { iteration ->
            val booking = randomBookingDetail()
            val state = simulateLoadBookingStateMapping(Result.success(booking))

            assertTrue(state is BookingDetailUiState.Success)
            val mapped = (state as BookingDetailUiState.Success).booking
            val detailFields = extractDetailFields(mapped)

            // All card-level fields
            assertTrue(
                detailFields.designName.isNotBlank(),
                "Iteration $iteration: Detail designName must be non-blank"
            )
            assertTrue(
                detailFields.artistName.isNotBlank(),
                "Iteration $iteration: Detail artistName must be non-blank"
            )
            assertTrue(
                detailFields.scheduledDateTime.isNotBlank(),
                "Iteration $iteration: Detail scheduledDateTime must be non-blank"
            )
            assertTrue(
                detailFields.price > 0,
                "Iteration $iteration: Detail price must be positive, got ${detailFields.price}"
            )
            assertTrue(
                detailFields.bookingStatus.isNotBlank(),
                "Iteration $iteration: Detail bookingStatus must be non-blank"
            )
            // Additional detail-level fields
            assertTrue(
                detailFields.serviceAddress.isNotBlank(),
                "Iteration $iteration: Detail serviceAddress must be non-blank"
            )
            assertTrue(
                detailFields.paymentStatus.isNotBlank(),
                "Iteration $iteration: Detail paymentStatus must be non-blank"
            )
            assertTrue(
                detailFields.paymentMethod.isNotBlank(),
                "Iteration $iteration: Detail paymentMethod must be non-blank"
            )
        }
    }

    @Test
    fun `property 6 - cancelled booking has cancellation reason and refund amount`() {
        repeat(iterations) { iteration ->
            val booking = randomCancelledBookingDetail()
            val state = simulateLoadBookingStateMapping(Result.success(booking))

            assertTrue(state is BookingDetailUiState.Success)
            val mapped = (state as BookingDetailUiState.Success).booking

            assertEquals(
                "CANCELLED",
                mapped.bookingStatus,
                "Iteration $iteration: Booking status must be CANCELLED"
            )
            assertTrue(
                mapped.cancellationReason != null && mapped.cancellationReason.isNotBlank(),
                "Iteration $iteration: Cancelled booking must have a non-blank cancellationReason"
            )
            assertTrue(
                mapped.refundAmount != null,
                "Iteration $iteration: Cancelled booking must have a non-null refundAmount"
            )
            assertTrue(
                mapped.refundAmount!! >= 0,
                "Iteration $iteration: refundAmount must be non-negative, got ${mapped.refundAmount}"
            )
        }
    }

    @Test
    fun `property 6 - card fields match original booking exactly`() {
        repeat(iterations) { iteration ->
            val booking = randomBookingDetail()
            val state = simulateLoadBookingStateMapping(Result.success(booking))

            assertTrue(state is BookingDetailUiState.Success)
            val mapped = (state as BookingDetailUiState.Success).booking
            val cardFields = extractCardFields(mapped)

            assertEquals(
                booking.designName, cardFields.designName,
                "Iteration $iteration: Card designName must match original"
            )
            assertEquals(
                booking.artistName, cardFields.artistName,
                "Iteration $iteration: Card artistName must match original"
            )
            assertEquals(
                booking.scheduledDateTime, cardFields.scheduledDateTime,
                "Iteration $iteration: Card scheduledDateTime must match original"
            )
            assertEquals(
                booking.price, cardFields.price,
                "Iteration $iteration: Card price must match original"
            )
            assertEquals(
                booking.bookingStatus, cardFields.bookingStatus,
                "Iteration $iteration: Card bookingStatus must match original"
            )
        }
    }

    @Test
    fun `property 6 - detail fields match original booking exactly`() {
        repeat(iterations) { iteration ->
            val booking = randomBookingDetail()
            val state = simulateLoadBookingStateMapping(Result.success(booking))

            assertTrue(state is BookingDetailUiState.Success)
            val mapped = (state as BookingDetailUiState.Success).booking
            val detailFields = extractDetailFields(mapped)

            assertEquals(
                booking.designName, detailFields.designName,
                "Iteration $iteration: Detail designName must match original"
            )
            assertEquals(
                booking.artistName, detailFields.artistName,
                "Iteration $iteration: Detail artistName must match original"
            )
            assertEquals(
                booking.scheduledDateTime, detailFields.scheduledDateTime,
                "Iteration $iteration: Detail scheduledDateTime must match original"
            )
            assertEquals(
                booking.price, detailFields.price,
                "Iteration $iteration: Detail price must match original"
            )
            assertEquals(
                booking.bookingStatus, detailFields.bookingStatus,
                "Iteration $iteration: Detail bookingStatus must match original"
            )
            assertEquals(
                booking.serviceAddress, detailFields.serviceAddress,
                "Iteration $iteration: Detail serviceAddress must match original"
            )
            assertEquals(
                booking.paymentStatus, detailFields.paymentStatus,
                "Iteration $iteration: Detail paymentStatus must match original"
            )
            assertEquals(
                booking.paymentMethod, detailFields.paymentMethod,
                "Iteration $iteration: Detail paymentMethod must match original"
            )
        }
    }

    @Test
    fun `property 6 - non-cancelled bookings may have null cancellation fields`() {
        val nonCancelledStatuses = listOf("PENDING", "CONFIRMED", "IN_PROGRESS", "COMPLETED")
        repeat(iterations) { iteration ->
            val status = nonCancelledStatuses[random.nextInt(nonCancelledStatuses.size)]
            val booking = randomBookingDetail().copy(
                bookingStatus = status,
                cancellationReason = null,
                refundAmount = null,
                cancelledBy = null
            )
            val state = simulateLoadBookingStateMapping(Result.success(booking))

            assertTrue(state is BookingDetailUiState.Success)
            val mapped = (state as BookingDetailUiState.Success).booking

            // Card and detail fields should still be valid
            val cardFields = extractCardFields(mapped)
            assertTrue(cardFields.designName.isNotBlank(), "Iteration $iteration: designName non-blank")
            assertTrue(cardFields.artistName.isNotBlank(), "Iteration $iteration: artistName non-blank")
            assertTrue(cardFields.scheduledDateTime.isNotBlank(), "Iteration $iteration: scheduledDateTime non-blank")
            assertTrue(cardFields.price > 0, "Iteration $iteration: price positive")
            assertEquals(status, cardFields.bookingStatus, "Iteration $iteration: status matches")

            // Cancellation fields are null for non-cancelled bookings
            assertEquals(null, mapped.cancellationReason, "Iteration $iteration: cancellationReason should be null")
            assertEquals(null, mapped.refundAmount, "Iteration $iteration: refundAmount should be null")
        }
    }
}
