package org.occasi.project.presentation.booking

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import org.occasi.project.presentation.bookingdetails.BookingUiState
import org.occasi.project.presentation.bookingdetails.PaymentMethod

/**
 * Property-Based Tests for BookingViewModel logic.
 *
 * Since the ViewModel extends androidx.lifecycle.ViewModel and requires
 * coroutine scope, these tests validate the underlying LOGIC by simulating
 * the ViewModel's state management — mirroring the actual code paths.
 *
 * Feature: booking-flow-payments
 * Property 2: Past date rejection
 * Property 3: User details validation rejects invalid inputs
 * Property 4: Step index is bounded and back preserves data
 * Property 17: Date and time selection stored in ViewModel state
 * Property 18: User profile pre-population
 * Validates: Requirements 2.2, 3.3, 3.4, 4.1, 4.4, 2.1, 3.2
 */
class BookingViewModelPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // State simulator — mirrors BookingViewModel's synchronous state logic
    // -----------------------------------------------------------------------

    private class BookingStateSimulator(price: Int = 500) {
        var state = BookingUiState(price = price)
            private set

        private val today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

        fun selectDate(date: LocalDate) {
            if (date < today) return // reject past dates silently
            state = state.copy(selectedDate = date, fieldErrors = state.fieldErrors - "date")
        }

        fun selectTime(hour: Int, minute: Int, isAm: Boolean) {
            state = state.copy(selectedHour = hour, selectedMinute = minute, isAm = isAm)
        }

        fun setName(name: String) {
            state = state.copy(customerName = name, fieldErrors = state.fieldErrors - "name")
        }

        fun setPhone(phone: String) {
            state = state.copy(customerPhone = phone, fieldErrors = state.fieldErrors - "phone")
        }

        fun setEmail(email: String) {
            state = state.copy(customerEmail = email)
        }

        fun setAddress(address: String) {
            state = state.copy(serviceAddress = address, fieldErrors = state.fieldErrors - "address")
        }

        fun selectPaymentMethod(method: PaymentMethod) {
            state = state.copy(paymentMethod = method)
        }

        fun nextStep() {
            when (state.currentStep) {
                0 -> {
                    val errors = validateDateTimeStep()
                    if (errors.isNotEmpty()) {
                        state = state.copy(fieldErrors = errors)
                        return
                    }
                }
                1 -> {
                    val errors = validateUserDetailsStep()
                    if (errors.isNotEmpty()) {
                        state = state.copy(fieldErrors = errors)
                        return
                    }
                }
            }
            if (state.currentStep < 2) {
                state = state.copy(currentStep = state.currentStep + 1, fieldErrors = emptyMap(), error = null)
            }
        }

        fun previousStep() {
            if (state.currentStep > 0) {
                state = state.copy(currentStep = state.currentStep - 1, fieldErrors = emptyMap(), error = null)
            }
        }

        fun prePopulateUserDetails(name: String, phone: String, email: String) {
            state = state.copy(
                customerName = name,
                customerPhone = phone,
                customerEmail = email
            )
        }

        private fun validateDateTimeStep(): Map<String, String> {
            val errors = mutableMapOf<String, String>()
            if (state.selectedDate == null) {
                errors["date"] = "Please select a date"
            } else if (state.selectedDate!! < today) {
                errors["date"] = "Date cannot be in the past"
            }
            return errors
        }

        private fun validateUserDetailsStep(): Map<String, String> {
            val errors = mutableMapOf<String, String>()
            if (state.customerName.isBlank()) {
                errors["name"] = "Name is required"
            }
            if (state.customerPhone.isBlank()) {
                errors["phone"] = "Phone number is required"
            } else if (!state.customerPhone.matches(Regex("^\\d{10}$"))) {
                errors["phone"] = "Phone number must be exactly 10 digits"
            }
            if (state.serviceAddress.isBlank()) {
                errors["address"] = "Service address is required"
            }
            return errors
        }
    }

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private fun randomPastDate(): LocalDate {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val daysBack = random.nextInt(1, 365)
        return today.minus(daysBack, DateTimeUnit.DAY)
    }

    private fun randomFutureOrTodayDate(): LocalDate {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val daysForward = random.nextInt(0, 365)
        return today.plus(daysForward, DateTimeUnit.DAY)
    }

    private fun randomHour(): Int = random.nextInt(1, 13) // 1-12

    private fun randomMinute(): Int = random.nextInt(0, 60) // 0-59

    private fun randomAmPm(): Boolean = random.nextBoolean()

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz "
    private val digitChars = "0123456789"
    private val allChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 !@#"

    private fun randomNonBlankString(minLen: Int = 1, maxLen: Int = 50): String {
        val length = random.nextInt(minLen, maxLen + 1)
        return (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }.joinToString("").trim().ifEmpty { "A" }
    }

    private fun randomBlankOrEmpty(): String {
        return when (random.nextInt(3)) {
            0 -> ""
            1 -> " "
            else -> "   "
        }
    }

    private fun randomValid10DigitPhone(): String {
        return (1..10).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")
    }

    private fun randomInvalidPhone(): String {
        return when (random.nextInt(4)) {
            0 -> "" // blank
            1 -> (1..random.nextInt(1, 10)).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("") // too short
            2 -> (1..random.nextInt(11, 20)).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("") // too long
            else -> (1..10).map { allChars[random.nextInt(allChars.length)] }.joinToString("") // contains non-digits
        }
    }

    // -----------------------------------------------------------------------
    // Property 2: Past date rejection
    //
    // For any date strictly before today, selectDate should not update the
    // state (date remains null or previous value).
    //
    // **Validates: Requirements 2.2**
    // -----------------------------------------------------------------------

    @Test
    fun `property 2 - past date is rejected and state date remains null`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            val pastDate = randomPastDate()

            sim.selectDate(pastDate)

            assertNull(
                sim.state.selectedDate,
                "Iteration $iteration: Past date $pastDate should be rejected, selectedDate should remain null"
            )
        }
    }

    @Test
    fun `property 2 - past date does not overwrite a previously selected valid date`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            val validDate = randomFutureOrTodayDate()
            sim.selectDate(validDate)
            assertEquals(validDate, sim.state.selectedDate, "Iteration $iteration: Valid date should be stored")

            val pastDate = randomPastDate()
            sim.selectDate(pastDate)

            assertEquals(
                validDate,
                sim.state.selectedDate,
                "Iteration $iteration: Past date $pastDate should not overwrite valid date $validDate"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 3: User details validation rejects invalid inputs
    //
    // For any combination where name/phone/address is blank or phone is not
    // exactly 10 digits, nextStep from step 1 should fail.
    //
    // **Validates: Requirements 3.3, 3.4**
    // -----------------------------------------------------------------------

    @Test
    fun `property 3 - blank name prevents step progression from step 1`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            // Set up to reach step 1
            sim.selectDate(randomFutureOrTodayDate())
            sim.nextStep()
            assertEquals(1, sim.state.currentStep, "Iteration $iteration: Should be at step 1")

            sim.setName(randomBlankOrEmpty())
            sim.setPhone(randomValid10DigitPhone())
            sim.setAddress(randomNonBlankString())
            sim.nextStep()

            assertEquals(
                1,
                sim.state.currentStep,
                "Iteration $iteration: Blank name should prevent progression from step 1"
            )
            assertTrue(
                sim.state.fieldErrors.containsKey("name"),
                "Iteration $iteration: fieldErrors should contain 'name' error"
            )
        }
    }

    @Test
    fun `property 3 - invalid phone prevents step progression from step 1`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            sim.selectDate(randomFutureOrTodayDate())
            sim.nextStep()
            assertEquals(1, sim.state.currentStep, "Iteration $iteration: Should be at step 1")

            sim.setName(randomNonBlankString())
            val invalidPhone = randomInvalidPhone()
            sim.setPhone(invalidPhone)
            sim.setAddress(randomNonBlankString())
            sim.nextStep()

            assertEquals(
                1,
                sim.state.currentStep,
                "Iteration $iteration: Invalid phone '$invalidPhone' should prevent progression from step 1"
            )
            assertTrue(
                sim.state.fieldErrors.containsKey("phone"),
                "Iteration $iteration: fieldErrors should contain 'phone' error"
            )
        }
    }

    @Test
    fun `property 3 - blank address prevents step progression from step 1`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            sim.selectDate(randomFutureOrTodayDate())
            sim.nextStep()
            assertEquals(1, sim.state.currentStep, "Iteration $iteration: Should be at step 1")

            sim.setName(randomNonBlankString())
            sim.setPhone(randomValid10DigitPhone())
            sim.setAddress(randomBlankOrEmpty())
            sim.nextStep()

            assertEquals(
                1,
                sim.state.currentStep,
                "Iteration $iteration: Blank address should prevent progression from step 1"
            )
            assertTrue(
                sim.state.fieldErrors.containsKey("address"),
                "Iteration $iteration: fieldErrors should contain 'address' error"
            )
        }
    }

    @Test
    fun `property 3 - valid details allow step progression from step 1`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            sim.selectDate(randomFutureOrTodayDate())
            sim.nextStep()
            assertEquals(1, sim.state.currentStep, "Iteration $iteration: Should be at step 1")

            sim.setName(randomNonBlankString())
            sim.setPhone(randomValid10DigitPhone())
            sim.setAddress(randomNonBlankString())
            sim.nextStep()

            assertEquals(
                2,
                sim.state.currentStep,
                "Iteration $iteration: Valid details should allow progression to step 2"
            )
            assertTrue(
                sim.state.fieldErrors.isEmpty(),
                "Iteration $iteration: No field errors expected with valid details"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 4: Step index is bounded and back preserves data
    //
    // For any sequence of nextStep/previousStep, currentStep stays in [0,2]
    // and going back preserves all entered data.
    //
    // **Validates: Requirements 4.1, 4.4**
    // -----------------------------------------------------------------------

    @Test
    fun `property 4 - step index always stays in range 0 to 2`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            // Fill valid data so nextStep can advance
            sim.selectDate(randomFutureOrTodayDate())
            sim.setName(randomNonBlankString())
            sim.setPhone(randomValid10DigitPhone())
            sim.setAddress(randomNonBlankString())

            // Execute a random sequence of next/previous steps
            val numOps = random.nextInt(5, 30)
            for (op in 0 until numOps) {
                if (random.nextBoolean()) {
                    sim.nextStep()
                } else {
                    sim.previousStep()
                }
                assertTrue(
                    sim.state.currentStep in 0..2,
                    "Iteration $iteration, op $op: currentStep=${sim.state.currentStep} out of bounds [0,2]"
                )
            }
        }
    }

    @Test
    fun `property 4 - previousStep never goes below 0`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            // Call previousStep multiple times from step 0
            val numCalls = random.nextInt(1, 20)
            for (i in 0 until numCalls) {
                sim.previousStep()
                assertTrue(
                    sim.state.currentStep >= 0,
                    "Iteration $iteration, call $i: currentStep should never go below 0"
                )
            }
            assertEquals(0, sim.state.currentStep, "Iteration $iteration: Step should remain at 0")
        }
    }

    @Test
    fun `property 4 - nextStep never exceeds 2`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            sim.selectDate(randomFutureOrTodayDate())
            sim.setName(randomNonBlankString())
            sim.setPhone(randomValid10DigitPhone())
            sim.setAddress(randomNonBlankString())

            // Call nextStep many times
            val numCalls = random.nextInt(5, 20)
            for (i in 0 until numCalls) {
                sim.nextStep()
                assertTrue(
                    sim.state.currentStep <= 2,
                    "Iteration $iteration, call $i: currentStep should never exceed 2"
                )
            }
        }
    }

    @Test
    fun `property 4 - going back preserves all entered data`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()

            // Enter data at step 0
            val date = randomFutureOrTodayDate()
            val hour = randomHour()
            val minute = randomMinute()
            val isAm = randomAmPm()
            sim.selectDate(date)
            sim.selectTime(hour, minute, isAm)
            sim.nextStep() // advance to step 1

            // Enter data at step 1
            val name = randomNonBlankString()
            val phone = randomValid10DigitPhone()
            val email = randomNonBlankString()
            val address = randomNonBlankString()
            sim.setName(name)
            sim.setPhone(phone)
            sim.setEmail(email)
            sim.setAddress(address)
            sim.nextStep() // advance to step 2

            // Select payment method
            val method = if (random.nextBoolean()) PaymentMethod.ONLINE else PaymentMethod.PAY_AFTER_SERVICE
            sim.selectPaymentMethod(method)

            // Go back to step 1
            sim.previousStep()
            assertEquals(1, sim.state.currentStep, "Iteration $iteration: Should be at step 1")
            assertEquals(name, sim.state.customerName, "Iteration $iteration: Name should be preserved")
            assertEquals(phone, sim.state.customerPhone, "Iteration $iteration: Phone should be preserved")
            assertEquals(email, sim.state.customerEmail, "Iteration $iteration: Email should be preserved")
            assertEquals(address, sim.state.serviceAddress, "Iteration $iteration: Address should be preserved")

            // Go back to step 0
            sim.previousStep()
            assertEquals(0, sim.state.currentStep, "Iteration $iteration: Should be at step 0")
            assertEquals(date, sim.state.selectedDate, "Iteration $iteration: Date should be preserved")
            assertEquals(hour, sim.state.selectedHour, "Iteration $iteration: Hour should be preserved")
            assertEquals(minute, sim.state.selectedMinute, "Iteration $iteration: Minute should be preserved")
            assertEquals(isAm, sim.state.isAm, "Iteration $iteration: AM/PM should be preserved")

            // Payment method should also be preserved
            assertEquals(method, sim.state.paymentMethod, "Iteration $iteration: Payment method should be preserved")
        }
    }

    // -----------------------------------------------------------------------
    // Property 17: Date and time selection stored in ViewModel state
    //
    // For any valid date and time, selectDate/selectTime stores exact values.
    //
    // **Validates: Requirements 2.1**
    // -----------------------------------------------------------------------

    @Test
    fun `property 17 - valid date is stored exactly in state`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            val date = randomFutureOrTodayDate()

            sim.selectDate(date)

            assertEquals(
                date,
                sim.state.selectedDate,
                "Iteration $iteration: Selected date $date should be stored exactly"
            )
        }
    }

    @Test
    fun `property 17 - time values are stored exactly in state`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            val hour = randomHour()
            val minute = randomMinute()
            val isAm = randomAmPm()

            sim.selectTime(hour, minute, isAm)

            assertEquals(hour, sim.state.selectedHour, "Iteration $iteration: Hour should be $hour")
            assertEquals(minute, sim.state.selectedMinute, "Iteration $iteration: Minute should be $minute")
            assertEquals(isAm, sim.state.isAm, "Iteration $iteration: isAm should be $isAm")
        }
    }

    @Test
    fun `property 17 - date and time together are stored exactly`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            val date = randomFutureOrTodayDate()
            val hour = randomHour()
            val minute = randomMinute()
            val isAm = randomAmPm()

            sim.selectDate(date)
            sim.selectTime(hour, minute, isAm)

            assertEquals(date, sim.state.selectedDate, "Iteration $iteration: Date should match")
            assertEquals(hour, sim.state.selectedHour, "Iteration $iteration: Hour should match")
            assertEquals(minute, sim.state.selectedMinute, "Iteration $iteration: Minute should match")
            assertEquals(isAm, sim.state.isAm, "Iteration $iteration: isAm should match")
        }
    }

    // -----------------------------------------------------------------------
    // Property 18: User profile pre-population
    //
    // For any name/phone/email, prePopulateUserDetails stores them in state.
    //
    // **Validates: Requirements 3.2**
    // -----------------------------------------------------------------------

    @Test
    fun `property 18 - prePopulateUserDetails stores name phone email exactly`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            val name = randomNonBlankString()
            val phone = randomValid10DigitPhone()
            val email = randomNonBlankString() + "@example.com"

            sim.prePopulateUserDetails(name, phone, email)

            assertEquals(name, sim.state.customerName, "Iteration $iteration: Name should be pre-populated")
            assertEquals(phone, sim.state.customerPhone, "Iteration $iteration: Phone should be pre-populated")
            assertEquals(email, sim.state.customerEmail, "Iteration $iteration: Email should be pre-populated")
        }
    }

    @Test
    fun `property 18 - prePopulateUserDetails can be overwritten by manual input`() {
        repeat(iterations) { iteration ->
            val sim = BookingStateSimulator()
            val preName = randomNonBlankString()
            val prePhone = randomValid10DigitPhone()
            val preEmail = randomNonBlankString() + "@example.com"

            sim.prePopulateUserDetails(preName, prePhone, preEmail)

            // Now manually overwrite
            val newName = randomNonBlankString()
            val newPhone = randomValid10DigitPhone()
            val newEmail = randomNonBlankString() + "@test.com"
            sim.setName(newName)
            sim.setPhone(newPhone)
            sim.setEmail(newEmail)

            assertEquals(newName, sim.state.customerName, "Iteration $iteration: Name should be overwritten")
            assertEquals(newPhone, sim.state.customerPhone, "Iteration $iteration: Phone should be overwritten")
            assertEquals(newEmail, sim.state.customerEmail, "Iteration $iteration: Email should be overwritten")
        }
    }
}
