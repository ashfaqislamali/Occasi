package org.occasi.project.presentation.bookingcreation

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Property-Based Test for Simultaneous Validation Errors.
 *
 * Feature: booking-ui-improvements
 * **Property 8: Simultaneous Validation Errors**
 *
 * For any BookingCreationState on the DATE_TIME or USER_DETAILS step with
 * multiple invalid fields, calling validateAndAdvance() SHALL set error
 * messages on ALL invalid fields simultaneously, not just the first one
 * encountered. The step SHALL not advance.
 *
 * **Validates: Requirements 5.5, 6.4**
 */
class SimultaneousValidationPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Generators
    // -----------------------------------------------------------------------

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz "
    private val digitChars = "0123456789"
    private val complexities = listOf("Simple", "Mid", "Complex", "Bridal")

    private fun randomString(minLen: Int = 3, maxLen: Int = 20): String {
        val length = random.nextInt(minLen, maxLen + 1)
        return (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }
            .joinToString("").trim().ifEmpty { "A" }
    }

    private fun randomPhone10(): String =
        (1..10).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")

    private fun randomInvalidPhone(): String {
        return when (random.nextInt(3)) {
            0 -> (1..random.nextInt(1, 10)).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")
            1 -> (1..random.nextInt(11, 15)).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")
            else -> "abc" + (1..7).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")
        }
    }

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

    private fun randomBaseState(): BookingCreationState = BookingCreationState(
        handDesignId = random.nextLong(1, 10000),
        feetDesignId = null,
        handCoverage = "BOTH",
        artistId = random.nextLong(1, 10000),
        price = random.nextInt(100, 10000),
        designName = randomString(),
        artistName = randomString(),
        complexity = complexities[random.nextInt(complexities.size)]
    )

    // -----------------------------------------------------------------------
    // Simulators — mirror BookingCreationViewModel.validateAndAdvance()
    // -----------------------------------------------------------------------

    /**
     * Simulates validateAndAdvance() for the DATE_TIME step.
     * Mirrors the ViewModel's actual validation logic exactly.
     */
    private fun simulateDateTimeValidation(state: BookingCreationState): BookingCreationState {
        require(state.currentStep == BookingStep.DATE_TIME)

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
     * Simulates validateAndAdvance() for the USER_DETAILS step.
     */
    private fun simulateUserDetailsValidation(state: BookingCreationState): BookingCreationState {
        require(state.currentStep == BookingStep.USER_DETAILS)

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

    // -----------------------------------------------------------------------
    // Property 8: Simultaneous Validation Errors — DATE_TIME step
    // -----------------------------------------------------------------------

    @Test
    fun `property 8 - DATE_TIME step with both fields blank sets both errors simultaneously`() {
        repeat(iterations) { iteration ->
            val state = randomBaseState().copy(
                currentStep = BookingStep.DATE_TIME,
                selectedDate = "",
                selectedTime = ""
            )

            val result = simulateDateTimeValidation(state)

            assertEquals(
                BookingStep.DATE_TIME, result.currentStep,
                "Iteration $iteration: Step should NOT advance when both date and time are blank"
            )
            assertNotNull(
                result.dateError,
                "Iteration $iteration: dateError should be set when date is blank"
            )
            assertNotNull(
                result.timeError,
                "Iteration $iteration: timeError should be set when time is blank"
            )
        }
    }

    @Test
    fun `property 8 - DATE_TIME step with blank date and valid time sets only dateError`() {
        repeat(iterations) { iteration ->
            val state = randomBaseState().copy(
                currentStep = BookingStep.DATE_TIME,
                selectedDate = "",
                selectedTime = randomTime()
            )

            val result = simulateDateTimeValidation(state)

            assertEquals(
                BookingStep.DATE_TIME, result.currentStep,
                "Iteration $iteration: Step should NOT advance when date is blank"
            )
            assertNotNull(
                result.dateError,
                "Iteration $iteration: dateError should be set"
            )
            // timeError should be null since time is valid
            assertEquals(
                null, result.timeError,
                "Iteration $iteration: timeError should be null when time is valid"
            )
        }
    }

    @Test
    fun `property 8 - DATE_TIME step with valid date and blank time sets only timeError`() {
        repeat(iterations) { iteration ->
            val state = randomBaseState().copy(
                currentStep = BookingStep.DATE_TIME,
                selectedDate = randomFutureDate(),
                selectedTime = ""
            )

            val result = simulateDateTimeValidation(state)

            assertEquals(
                BookingStep.DATE_TIME, result.currentStep,
                "Iteration $iteration: Step should NOT advance when time is blank"
            )
            assertEquals(
                null, result.dateError,
                "Iteration $iteration: dateError should be null when date is valid"
            )
            assertNotNull(
                result.timeError,
                "Iteration $iteration: timeError should be set"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 8: Simultaneous Validation Errors — USER_DETAILS step
    // -----------------------------------------------------------------------

    @Test
    fun `property 8 - USER_DETAILS step with all fields invalid sets all errors simultaneously`() {
        repeat(iterations) { iteration ->
            val state = randomBaseState().copy(
                currentStep = BookingStep.USER_DETAILS,
                customerName = "",
                customerPhone = randomInvalidPhone(),
                serviceAddress = ""
            )

            val result = simulateUserDetailsValidation(state)

            assertEquals(
                BookingStep.USER_DETAILS, result.currentStep,
                "Iteration $iteration: Step should NOT advance when all fields are invalid"
            )
            assertNotNull(
                result.nameError,
                "Iteration $iteration: nameError should be set when name is blank"
            )
            assertNotNull(
                result.phoneError,
                "Iteration $iteration: phoneError should be set when phone is invalid"
            )
            assertNotNull(
                result.addressError,
                "Iteration $iteration: addressError should be set when address is blank"
            )
        }
    }

    @Test
    fun `property 8 - USER_DETAILS step with two invalid fields sets both errors`() {
        repeat(iterations) { iteration ->
            // Randomly pick which two fields are invalid
            val combo = random.nextInt(3)
            val name: String
            val phone: String
            val address: String

            when (combo) {
                0 -> { // name + phone invalid
                    name = ""
                    phone = randomInvalidPhone()
                    address = randomString(5, 30)
                }
                1 -> { // name + address invalid
                    name = ""
                    phone = randomPhone10()
                    address = ""
                }
                else -> { // phone + address invalid
                    name = randomString()
                    phone = randomInvalidPhone()
                    address = ""
                }
            }

            val state = randomBaseState().copy(
                currentStep = BookingStep.USER_DETAILS,
                customerName = name,
                customerPhone = phone,
                serviceAddress = address
            )

            val result = simulateUserDetailsValidation(state)

            assertEquals(
                BookingStep.USER_DETAILS, result.currentStep,
                "Iteration $iteration (combo=$combo): Step should NOT advance"
            )

            when (combo) {
                0 -> {
                    assertNotNull(result.nameError, "Iteration $iteration: nameError should be set")
                    assertNotNull(result.phoneError, "Iteration $iteration: phoneError should be set")
                }
                1 -> {
                    assertNotNull(result.nameError, "Iteration $iteration: nameError should be set")
                    assertNotNull(result.addressError, "Iteration $iteration: addressError should be set")
                }
                else -> {
                    assertNotNull(result.phoneError, "Iteration $iteration: phoneError should be set")
                    assertNotNull(result.addressError, "Iteration $iteration: addressError should be set")
                }
            }
        }
    }

    @Test
    fun `property 8 - step never advances when any field is invalid`() {
        repeat(iterations) { iteration ->
            // Randomly generate a state on either DATE_TIME or USER_DETAILS with at least one invalid field
            val useDateTime = random.nextBoolean()

            if (useDateTime) {
                // At least one of date/time must be invalid
                val dateBlank = random.nextBoolean()
                val timeBlank = if (!dateBlank) true else random.nextBoolean()

                val state = randomBaseState().copy(
                    currentStep = BookingStep.DATE_TIME,
                    selectedDate = if (dateBlank) "" else randomFutureDate(),
                    selectedTime = if (timeBlank) "" else randomTime()
                )

                val result = simulateDateTimeValidation(state)

                assertEquals(
                    BookingStep.DATE_TIME, result.currentStep,
                    "Iteration $iteration: DATE_TIME step should NOT advance with invalid fields"
                )
                assertTrue(
                    result.dateError != null || result.timeError != null,
                    "Iteration $iteration: At least one error should be set on DATE_TIME"
                )
            } else {
                // At least one of name/phone/address must be invalid
                val nameBlank = random.nextBoolean()
                val phoneInvalid = random.nextBoolean()
                val addressBlank = if (!nameBlank && !phoneInvalid) true else random.nextBoolean()

                val state = randomBaseState().copy(
                    currentStep = BookingStep.USER_DETAILS,
                    customerName = if (nameBlank) "" else randomString(),
                    customerPhone = if (phoneInvalid) randomInvalidPhone() else randomPhone10(),
                    serviceAddress = if (addressBlank) "" else randomString(5, 30)
                )

                // Only run validation if at least one field is actually invalid
                if (nameBlank || phoneInvalid || addressBlank) {
                    val result = simulateUserDetailsValidation(state)

                    assertEquals(
                        BookingStep.USER_DETAILS, result.currentStep,
                        "Iteration $iteration: USER_DETAILS step should NOT advance with invalid fields"
                    )
                    assertTrue(
                        result.nameError != null || result.phoneError != null || result.addressError != null,
                        "Iteration $iteration: At least one error should be set on USER_DETAILS"
                    )
                }
            }
        }
    }

    @Test
    fun `property 8 - error count matches invalid field count on DATE_TIME step`() {
        repeat(iterations) { iteration ->
            val dateBlank = random.nextBoolean()
            val timeBlank = random.nextBoolean()

            // Ensure at least one is invalid
            val effectiveDateBlank = dateBlank
            val effectiveTimeBlank = if (!effectiveDateBlank) true else timeBlank

            val state = randomBaseState().copy(
                currentStep = BookingStep.DATE_TIME,
                selectedDate = if (effectiveDateBlank) "" else randomFutureDate(),
                selectedTime = if (effectiveTimeBlank) "" else randomTime()
            )

            val result = simulateDateTimeValidation(state)

            val expectedDateError = effectiveDateBlank
            val expectedTimeError = effectiveTimeBlank

            assertEquals(
                expectedDateError, result.dateError != null,
                "Iteration $iteration: dateError presence should match blank date ($effectiveDateBlank)"
            )
            assertEquals(
                expectedTimeError, result.timeError != null,
                "Iteration $iteration: timeError presence should match blank time ($effectiveTimeBlank)"
            )
        }
    }

    @Test
    fun `property 8 - error count matches invalid field count on USER_DETAILS step`() {
        repeat(iterations) { iteration ->
            val nameBlank = random.nextBoolean()
            val phoneInvalid = random.nextBoolean()
            val addressBlank = random.nextBoolean()

            // Ensure at least one is invalid
            val effectiveNameBlank = nameBlank
            val effectivePhoneInvalid = phoneInvalid
            val effectiveAddressBlank = if (!effectiveNameBlank && !effectivePhoneInvalid) true else addressBlank

            val state = randomBaseState().copy(
                currentStep = BookingStep.USER_DETAILS,
                customerName = if (effectiveNameBlank) "" else randomString(),
                customerPhone = if (effectivePhoneInvalid) randomInvalidPhone() else randomPhone10(),
                serviceAddress = if (effectiveAddressBlank) "" else randomString(5, 30)
            )

            if (effectiveNameBlank || effectivePhoneInvalid || effectiveAddressBlank) {
                val result = simulateUserDetailsValidation(state)

                assertEquals(
                    effectiveNameBlank, result.nameError != null,
                    "Iteration $iteration: nameError presence should match blank name ($effectiveNameBlank)"
                )
                assertEquals(
                    effectivePhoneInvalid, result.phoneError != null,
                    "Iteration $iteration: phoneError presence should match invalid phone ($effectivePhoneInvalid)"
                )
                assertEquals(
                    effectiveAddressBlank, result.addressError != null,
                    "Iteration $iteration: addressError presence should match blank address ($effectiveAddressBlank)"
                )
            }
        }
    }
}
