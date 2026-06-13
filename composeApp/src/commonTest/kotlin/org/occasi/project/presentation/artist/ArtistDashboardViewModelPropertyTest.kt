package org.occasi.project.presentation.artist

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import org.occasi.project.domain.model.BookingDetail

/**
 * Property-Based Tests for ArtistDashboardViewModel categorization logic.
 *
 * Tests the pure companion object function `categorizeBookings(bookings, today)`
 * directly — no ViewModel instantiation or coroutines needed.
 *
 * Property 12: Booking categorization
 * Property 15: Booking card data completeness
 * Validates: Requirements 6.4, 7.4, 8.1
 */
class ArtistDashboardViewModelPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz "
    private val digitChars = "0123456789"
    private val allStatuses = listOf("PENDING", "CONFIRMED", "IN_PROGRESS", "COMPLETED", "CANCELLED")
    private val paymentStatuses = listOf("PENDING", "COMPLETED", "REFUNDED")
    private val paymentMethods = listOf("ONLINE", "PAY_AFTER_SERVICE")

    private fun randomString(minLen: Int = 3, maxLen: Int = 20): String {
        val length = random.nextInt(minLen, maxLen + 1)
        return (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }.joinToString("").trim().ifEmpty { "A" }
    }

    private fun randomPhone(): String =
        (1..10).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")

    private fun randomEmail(): String = randomString(3, 8).replace(" ", "") + "@example.com"

    /** Returns a random LocalDate within a reasonable range. */
    private fun randomLocalDate(): LocalDate {
        val year = random.nextInt(2023, 2027)
        val month = random.nextInt(1, 13)
        val day = random.nextInt(1, 29) // safe for all months
        return LocalDate(year, month, day)
    }

    /** Builds an ISO date-time string from a LocalDate with random time. */
    private fun isoDateTime(date: LocalDate): String {
        val hour = random.nextInt(0, 24)
        val minute = random.nextInt(0, 60)
        val second = random.nextInt(0, 60)
        return "%04d-%02d-%02dT%02d:%02d:%02d".format(
            date.year, date.monthNumber, date.dayOfMonth, hour, minute, second
        )
    }

    private fun randomBookingDetail(
        scheduledDate: LocalDate? = null,
        status: String? = null
    ): BookingDetail {
        val date = scheduledDate ?: randomLocalDate()
        return BookingDetail(
            id = random.nextLong(1, 10000),
            handDesignId = random.nextLong(1, 1000),
            handDesignName = randomString(),
            feetDesignId = null,
            feetDesignName = null,
            handCoverage = "BOTH",
            artistId = random.nextLong(1, 1000),
            artistName = randomString(),
            price = random.nextInt(100, 10000),
            bookingStatus = status ?: allStatuses[random.nextInt(allStatuses.size)],
            paymentStatus = paymentStatuses[random.nextInt(paymentStatuses.size)],
            paymentMethod = paymentMethods[random.nextInt(paymentMethods.size)],
            scheduledDateTime = isoDateTime(date),
            customerName = randomString(),
            customerPhone = randomPhone(),
            customerEmail = randomEmail(),
            serviceAddress = randomString(5, 40),
            razorpayOrderId = if (random.nextBoolean()) "order_${random.nextInt(100000)}" else null,
            refundAmount = if (random.nextBoolean()) random.nextInt(0, 5000) else null,
            cancellationReason = if (random.nextBoolean()) randomString() else null,
            cancelledBy = if (random.nextBoolean()) "CUSTOMER" else null,
            bookingDate = "%04d-%02d-%02d".format(date.year, date.monthNumber, date.dayOfMonth)
        )
    }

    // -----------------------------------------------------------------------
    // Property 12: Booking categorization
    //
    // For any list of bookings with various scheduledDateTime values and
    // bookingStatus values, the categorization function shall place each
    // booking into exactly one category: Today's/Ongoing, Upcoming, or
    // Past/Completed. Every booking shall appear in exactly one category.
    //
    // **Validates: Requirements 6.4, 7.4**
    // -----------------------------------------------------------------------

    @Test
    fun `property 12 - every booking appears in exactly one category`() {
        val today = LocalDate(2025, 6, 15)

        repeat(iterations) { iteration ->
            val count = random.nextInt(0, 30)
            val bookings = (0 until count).map { randomBookingDetail() }

            val result = ArtistDashboardViewModel.categorizeBookings(bookings, today)

            val totalCategorized = result.today.size + result.upcoming.size + result.past.size
            assertEquals(
                bookings.size,
                totalCategorized,
                "Iteration $iteration: total categorized ($totalCategorized) must equal input size (${bookings.size})"
            )
        }
    }

    @Test
    fun `property 12 - no booking appears in more than one category`() {
        val today = LocalDate(2025, 6, 15)

        repeat(iterations) { iteration ->
            val count = random.nextInt(1, 25)
            val bookings = (0 until count).map { randomBookingDetail() }

            val result = ArtistDashboardViewModel.categorizeBookings(bookings, today)

            val todayIds = result.today.map { it.id }.toSet()
            val upcomingIds = result.upcoming.map { it.id }.toSet()
            val pastIds = result.past.map { it.id }.toSet()

            assertTrue(
                todayIds.intersect(upcomingIds).isEmpty(),
                "Iteration $iteration: today and upcoming must not overlap"
            )
            assertTrue(
                todayIds.intersect(pastIds).isEmpty(),
                "Iteration $iteration: today and past must not overlap"
            )
            assertTrue(
                upcomingIds.intersect(pastIds).isEmpty(),
                "Iteration $iteration: upcoming and past must not overlap"
            )
        }
    }

    @Test
    fun `property 12 - IN_PROGRESS bookings always go to today category`() {
        val today = LocalDate(2025, 6, 15)

        repeat(iterations) { iteration ->
            // Create a booking with IN_PROGRESS status on a random date
            val randomDate = randomLocalDate()
            val booking = randomBookingDetail(scheduledDate = randomDate, status = "IN_PROGRESS")

            val result = ArtistDashboardViewModel.categorizeBookings(listOf(booking), today)

            assertTrue(
                result.today.any { it.id == booking.id },
                "Iteration $iteration: IN_PROGRESS booking (date=$randomDate) must be in today category"
            )
            assertEquals(0, result.upcoming.size, "Iteration $iteration: IN_PROGRESS should not be upcoming")
            assertEquals(0, result.past.size, "Iteration $iteration: IN_PROGRESS should not be past")
        }
    }

    @Test
    fun `property 12 - bookings scheduled today go to today category`() {
        val today = LocalDate(2025, 6, 15)

        repeat(iterations) { iteration ->
            // Use a non-IN_PROGRESS, non-terminal status so the date drives categorization
            val status = listOf("PENDING", "CONFIRMED")[random.nextInt(2)]
            val booking = randomBookingDetail(scheduledDate = today, status = status)

            val result = ArtistDashboardViewModel.categorizeBookings(listOf(booking), today)

            assertTrue(
                result.today.any { it.id == booking.id },
                "Iteration $iteration: booking scheduled today with status=$status must be in today category"
            )
        }
    }

    @Test
    fun `property 12 - COMPLETED and CANCELLED bookings go to past category`() {
        val today = LocalDate(2025, 6, 15)

        repeat(iterations) { iteration ->
            val status = if (random.nextBoolean()) "COMPLETED" else "CANCELLED"
            // Use a future date to confirm status takes precedence
            val futureDate = LocalDate(2025, 7, random.nextInt(1, 29))
            val booking = randomBookingDetail(scheduledDate = futureDate, status = status)

            val result = ArtistDashboardViewModel.categorizeBookings(listOf(booking), today)

            // COMPLETED/CANCELLED on a non-today date should go to past
            // (on today's date, the today-date rule fires first)
            if (futureDate != today) {
                assertTrue(
                    result.past.any { it.id == booking.id },
                    "Iteration $iteration: $status booking on future date must be in past category"
                )
            }
        }
    }

    @Test
    fun `property 12 - future PENDING or CONFIRMED bookings go to upcoming`() {
        val today = LocalDate(2025, 6, 15)

        repeat(iterations) { iteration ->
            val status = if (random.nextBoolean()) "PENDING" else "CONFIRMED"
            val futureDate = LocalDate(2025, 7, random.nextInt(1, 29))
            val booking = randomBookingDetail(scheduledDate = futureDate, status = status)

            val result = ArtistDashboardViewModel.categorizeBookings(listOf(booking), today)

            assertTrue(
                result.upcoming.any { it.id == booking.id },
                "Iteration $iteration: $status booking on future date ($futureDate) must be in upcoming"
            )
        }
    }

    @Test
    fun `property 12 - empty input produces empty categories`() {
        val today = LocalDate(2025, 6, 15)

        repeat(iterations) { _ ->
            val result = ArtistDashboardViewModel.categorizeBookings(emptyList(), today)

            assertEquals(0, result.today.size, "today must be empty for empty input")
            assertEquals(0, result.upcoming.size, "upcoming must be empty for empty input")
            assertEquals(0, result.past.size, "past must be empty for empty input")
        }
    }

    // -----------------------------------------------------------------------
    // Property 15: Booking card data completeness
    //
    // For any BookingDetail, the mapped booking card data shall contain
    // non-null values for: customerName, designName, scheduledDateTime,
    // bookingStatus, and price.
    //
    // **Validates: Requirements 8.1**
    // -----------------------------------------------------------------------

    @Test
    fun `property 15 - booking card required fields are non-null and non-empty`() {
        repeat(iterations) { iteration ->
            val booking = randomBookingDetail()

            assertTrue(
                booking.customerName.isNotBlank(),
                "Iteration $iteration: customerName must be non-blank"
            )
            assertTrue(
                booking.designName.isNotBlank(),
                "Iteration $iteration: designName must be non-blank"
            )
            assertTrue(
                booking.scheduledDateTime.isNotBlank(),
                "Iteration $iteration: scheduledDateTime must be non-blank"
            )
            assertTrue(
                booking.bookingStatus.isNotBlank(),
                "Iteration $iteration: bookingStatus must be non-blank"
            )
            assertTrue(
                booking.price > 0,
                "Iteration $iteration: price must be positive, got ${booking.price}"
            )
        }
    }

    @Test
    fun `property 15 - booking card fields are preserved through categorization`() {
        val today = LocalDate(2025, 6, 15)

        repeat(iterations) { iteration ->
            val count = random.nextInt(1, 20)
            val bookings = (0 until count).map { randomBookingDetail() }

            val result = ArtistDashboardViewModel.categorizeBookings(bookings, today)
            val allCategorized = result.today + result.upcoming + result.past

            for (booking in allCategorized) {
                assertTrue(
                    booking.customerName.isNotBlank(),
                    "Iteration $iteration: categorized booking customerName must be non-blank"
                )
                assertTrue(
                    booking.designName.isNotBlank(),
                    "Iteration $iteration: categorized booking designName must be non-blank"
                )
                assertTrue(
                    booking.scheduledDateTime.isNotBlank(),
                    "Iteration $iteration: categorized booking scheduledDateTime must be non-blank"
                )
                assertTrue(
                    booking.bookingStatus.isNotBlank(),
                    "Iteration $iteration: categorized booking bookingStatus must be non-blank"
                )
                assertTrue(
                    booking.price > 0,
                    "Iteration $iteration: categorized booking price must be positive"
                )
            }
        }
    }

    @Test
    fun `property 15 - booking card fields match original after categorization`() {
        val today = LocalDate(2025, 6, 15)

        repeat(iterations) { iteration ->
            val count = random.nextInt(1, 15)
            // Use index-based unique IDs to avoid collisions in the lookup map
            val bookings = (0 until count).map { idx ->
                randomBookingDetail().copy(id = (iteration * 100 + idx).toLong())
            }
            val bookingMap = bookings.associateBy { it.id }

            val result = ArtistDashboardViewModel.categorizeBookings(bookings, today)
            val allCategorized = result.today + result.upcoming + result.past

            for (categorized in allCategorized) {
                val original = bookingMap[categorized.id]
                assertTrue(
                    original != null,
                    "Iteration $iteration: categorized booking id=${categorized.id} must exist in original list"
                )
                assertEquals(original!!.customerName, categorized.customerName, "Iteration $iteration: customerName mismatch")
                assertEquals(original.designName, categorized.designName, "Iteration $iteration: designName mismatch")
                assertEquals(original.scheduledDateTime, categorized.scheduledDateTime, "Iteration $iteration: scheduledDateTime mismatch")
                assertEquals(original.bookingStatus, categorized.bookingStatus, "Iteration $iteration: bookingStatus mismatch")
                assertEquals(original.price, categorized.price, "Iteration $iteration: price mismatch")
            }
        }
    }
}
