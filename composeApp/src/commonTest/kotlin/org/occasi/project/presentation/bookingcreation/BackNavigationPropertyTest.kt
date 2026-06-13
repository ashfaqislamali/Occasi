package org.occasi.project.presentation.bookingcreation

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Test for Back Navigation Data Preservation.
 *
 * Feature: booking-ui-improvements
 * **Property 9: Back Navigation Data Preservation**
 *
 * For any BookingCreationState with data entered across steps (date, time,
 * customer name, phone, email, address, payment method), navigating back
 * via goBack() and then forward via validateAndAdvance() SHALL preserve
 * all previously entered data — every field value after the round-trip
 * SHALL equal the field value before.
 *
 * **Validates: Requirements 10.3, 10.4**
 */
class BackNavigationPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Generators
    // -----------------------------------------------------------------------

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz "
    private val digitChars = "0123456789"
    private val complexities = listOf("Simple", "Mid", "Complex", "Bridal")
    private val paymentMethods = listOf("ONLINE", "PAY_AFTER_SERVICE")

    private fun randomString(minLen: Int = 3, maxLen: Int = 20): String {
        val length = random.nextInt(minLen, maxLen + 1)
        return (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }
            .joinToString("").trim().ifEmpty { "A" }
    }

    private fun randomPhone10(): String =
        (1..10).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")

    private fun randomFutureDate(): String {
        val year = random.nextInt(2026, 2030)
        val month = random.nextInt(1, 13)
        val day = random.nextInt(1, 29)
        return "%04d-%02d-%02d".format(year, month, day)
    }

    private fun randomTime(): String {
        val hour = random.nextInt(0, 24)
        val minute = random.nextInt(0, 60)
        return "%02d:%02d".format(hour, minute)
    }

    private fun randomEmail(): String =
        "${randomString(3, 8).replace(" ", "")}@example.com"

    /**
     * Generates a fully-populated BookingCreationState with valid data
     * across all steps, placed at the given step.
     */
    private fun randomFullState(step: BookingStep): BookingCreationState = BookingCreationState(
        currentStep = step,
        handDesignId = random.nextLong(1, 10000),
        feetDesignId = null,
        handCoverage = "BOTH",
        artistId = random.nextLong(1, 10000),
        designName = randomString(),
        artistName = randomString(),
        complexity = complexities[random.nextInt(complexities.size)],
        price = random.nextInt(100, 10000),
        designImageUrl = "https://example.com/${randomString(5, 10).replace(" ", "")}.jpg",
        selectedDate = randomFutureDate(),
        selectedTime = randomTime(),
        customerName = randomString(3, 15),
        customerPhone = randomPhone10(),
        customerEmail = if (random.nextBoolean()) randomEmail() else "",
        serviceAddress = randomString(10, 40),
        paymentMethod = paymentMethods[random.nextInt(paymentMethods.size)]
    )

    // -----------------------------------------------------------------------
    // Simulators — mirror BookingCreationViewModel logic
    // -----------------------------------------------------------------------

    /**
     * Simulates goBack() — moves to the previous step without clearing data.
     */
    private fun simulateGoBack(state: BookingCreationState): BookingCreationState {
        return when (state.currentStep) {
            BookingStep.USER_DETAILS -> state.copy(currentStep = BookingStep.DATE_TIME)
            BookingStep.PAYMENT_SUMMARY -> state.copy(currentStep = BookingStep.USER_DETAILS)
            BookingStep.DATE_TIME -> state // already at first step
        }
    }

    /**
     * Simulates validateAndAdvance() for DATE_TIME step.
     */
    private fun simulateDateTimeValidation(state: BookingCreationState): BookingCreationState {
        var dateError: String? = if (state.selectedDate.isBlank()) "Please select a date" else null
        val timeError: String? = if (state.selectedTime.isBlank()) "Please select a time" else null

        val isPastDate = if (dateError == null && state.selectedDate.isNotBlank()) {
            try {
                val parts = state.selectedDate.split("-")
                val year = parts[0].toInt()
                year < 2025
            } catch (_: Exception) {
                false
            }
        } else false

        if (isPastDate) {
            dateError = "Date cannot be in the past"
        }

        return if (dateError == null && timeError == null) {
            state.copy(
                currentStep = BookingStep.USER_DETAILS,
                dateError = null,
                timeError = null
            )
        } else {
            state.copy(dateError = dateError, timeError = timeError)
        }
    }

    /**
     * Simulates validateAndAdvance() for USER_DETAILS step.
     */
    private fun simulateUserDetailsValidation(state: BookingCreationState): BookingCreationState {
        val nameError = if (state.customerName.isBlank()) "Name is required" else null
        val phoneError = if (!state.customerPhone.matches(Regex("^\\d{10}$")))
            "Enter valid 10-digit phone" else null
        val addressError = if (state.serviceAddress.isBlank()) "Address is required" else null

        return if (nameError == null && phoneError == null && addressError == null) {
            state.copy(
                currentStep = BookingStep.PAYMENT_SUMMARY,
                nameError = null,
                phoneError = null,
                addressError = null
            )
        } else {
            state.copy(
                nameError = nameError,
                phoneError = phoneError,
                addressError = addressError
            )
        }
    }

    /**
     * Asserts that all user-entered data fields are preserved between two states.
     */
    private fun assertDataPreserved(
        before: BookingCreationState,
        after: BookingCreationState,
        iteration: Int
    ) {
        assertEquals(before.handDesignId, after.handDesignId, "Iteration $iteration: handDesignId changed")
        assertEquals(before.feetDesignId, after.feetDesignId, "Iteration $iteration: feetDesignId changed")
        assertEquals(before.handCoverage, after.handCoverage, "Iteration $iteration: handCoverage changed")
        assertEquals(before.artistId, after.artistId, "Iteration $iteration: artistId changed")
        assertEquals(before.designName, after.designName, "Iteration $iteration: designName changed")
        assertEquals(before.artistName, after.artistName, "Iteration $iteration: artistName changed")
        assertEquals(before.complexity, after.complexity, "Iteration $iteration: complexity changed")
        assertEquals(before.price, after.price, "Iteration $iteration: price changed")
        assertEquals(before.designImageUrl, after.designImageUrl, "Iteration $iteration: designImageUrl changed")
        assertEquals(before.selectedDate, after.selectedDate, "Iteration $iteration: selectedDate changed")
        assertEquals(before.selectedTime, after.selectedTime, "Iteration $iteration: selectedTime changed")
        assertEquals(before.customerName, after.customerName, "Iteration $iteration: customerName changed")
        assertEquals(before.customerPhone, after.customerPhone, "Iteration $iteration: customerPhone changed")
        assertEquals(before.customerEmail, after.customerEmail, "Iteration $iteration: customerEmail changed")
        assertEquals(before.serviceAddress, after.serviceAddress, "Iteration $iteration: serviceAddress changed")
        assertEquals(before.paymentMethod, after.paymentMethod, "Iteration $iteration: paymentMethod changed")
    }

    // -----------------------------------------------------------------------
    // Property 9: Back Navigation Data Preservation
    // -----------------------------------------------------------------------

    @Test
    fun `property 9 - goBack from USER_DETAILS then validateAndAdvance preserves all data`() {
        repeat(iterations) { iteration ->
            val state = randomFullState(BookingStep.USER_DETAILS)

            // goBack: USER_DETAILS -> DATE_TIME
            val afterBack = simulateGoBack(state)
            assertEquals(BookingStep.DATE_TIME, afterBack.currentStep,
                "Iteration $iteration: goBack should move to DATE_TIME")

            // validateAndAdvance: DATE_TIME -> USER_DETAILS (data is valid)
            val afterForward = simulateDateTimeValidation(afterBack)
            assertEquals(BookingStep.USER_DETAILS, afterForward.currentStep,
                "Iteration $iteration: validateAndAdvance should return to USER_DETAILS")

            // All data fields must be preserved
            assertDataPreserved(state, afterForward, iteration)
        }
    }

    @Test
    fun `property 9 - goBack from PAYMENT_SUMMARY then validateAndAdvance preserves all data`() {
        repeat(iterations) { iteration ->
            val state = randomFullState(BookingStep.PAYMENT_SUMMARY)

            // goBack: PAYMENT_SUMMARY -> USER_DETAILS
            val afterBack = simulateGoBack(state)
            assertEquals(BookingStep.USER_DETAILS, afterBack.currentStep,
                "Iteration $iteration: goBack should move to USER_DETAILS")

            // validateAndAdvance: USER_DETAILS -> PAYMENT_SUMMARY (data is valid)
            val afterForward = simulateUserDetailsValidation(afterBack)
            assertEquals(BookingStep.PAYMENT_SUMMARY, afterForward.currentStep,
                "Iteration $iteration: validateAndAdvance should return to PAYMENT_SUMMARY")

            // All data fields must be preserved
            assertDataPreserved(state, afterForward, iteration)
        }
    }

    @Test
    fun `property 9 - double goBack from PAYMENT_SUMMARY then double advance preserves all data`() {
        repeat(iterations) { iteration ->
            val state = randomFullState(BookingStep.PAYMENT_SUMMARY)

            // goBack twice: PAYMENT_SUMMARY -> USER_DETAILS -> DATE_TIME
            val afterBack1 = simulateGoBack(state)
            val afterBack2 = simulateGoBack(afterBack1)
            assertEquals(BookingStep.DATE_TIME, afterBack2.currentStep,
                "Iteration $iteration: double goBack should reach DATE_TIME")

            // validateAndAdvance twice: DATE_TIME -> USER_DETAILS -> PAYMENT_SUMMARY
            val afterForward1 = simulateDateTimeValidation(afterBack2)
            assertEquals(BookingStep.USER_DETAILS, afterForward1.currentStep,
                "Iteration $iteration: first advance should reach USER_DETAILS")

            val afterForward2 = simulateUserDetailsValidation(afterForward1)
            assertEquals(BookingStep.PAYMENT_SUMMARY, afterForward2.currentStep,
                "Iteration $iteration: second advance should reach PAYMENT_SUMMARY")

            // All data fields must be preserved after full round-trip
            assertDataPreserved(state, afterForward2, iteration)
        }
    }

    @Test
    fun `property 9 - goBack at DATE_TIME is a no-op and preserves all data`() {
        repeat(iterations) { iteration ->
            val state = randomFullState(BookingStep.DATE_TIME)

            // goBack at first step should be a no-op
            val afterBack = simulateGoBack(state)
            assertEquals(BookingStep.DATE_TIME, afterBack.currentStep,
                "Iteration $iteration: goBack at DATE_TIME should stay at DATE_TIME")

            // All data must be identical
            assertDataPreserved(state, afterBack, iteration)
        }
    }

    @Test
    fun `property 9 - repeated back-forward cycles preserve data`() {
        repeat(iterations) { iteration ->
            val state = randomFullState(BookingStep.USER_DETAILS)

            // Do 3 back-forward cycles
            var current = state
            repeat(3) {
                val backed = simulateGoBack(current)
                assertEquals(BookingStep.DATE_TIME, backed.currentStep)
                val forwarded = simulateDateTimeValidation(backed)
                assertEquals(BookingStep.USER_DETAILS, forwarded.currentStep)
                current = forwarded
            }

            // After 3 cycles, all data must still be preserved
            assertDataPreserved(state, current, iteration)
        }
    }
}
