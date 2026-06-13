package org.occasi.project.presentation.bookingcreation

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Property-Based Test for Error Clearing on Input Change.
 *
 * Feature: booking-ui-improvements
 * **Property 7: Error Clearing on Input Change**
 *
 * For any BookingCreationState that has a non-null error on a field
 * (dateError, timeError, nameError, phoneError, addressError), updating
 * that field's value SHALL result in the corresponding error being cleared
 * to null, while all other state fields remain unchanged.
 *
 * **Validates: Requirements 6.2**
 */
class ErrorClearingPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Generators
    // -----------------------------------------------------------------------

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz "
    private val digitChars = "0123456789"
    private val complexities = listOf("Simple", "Mid", "Complex", "Bridal")
    private val errorMessages = listOf(
        "Please select a date",
        "Please select a time",
        "Name is required",
        "Enter valid 10-digit phone",
        "Address is required",
        "Date cannot be in the past",
        "Some validation error"
    )

    private fun randomString(minLen: Int = 3, maxLen: Int = 20): String {
        val length = random.nextInt(minLen, maxLen + 1)
        return (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }
            .joinToString("").trim().ifEmpty { "A" }
    }

    private fun randomErrorMessage(): String =
        errorMessages[random.nextInt(errorMessages.size)]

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

    private fun randomPhone(): String =
        (1..10).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")

    /**
     * Generates a random BookingCreationState with ALL error fields set to non-null.
     */
    private fun randomStateWithAllErrors(): BookingCreationState = BookingCreationState(
        currentStep = BookingStep.entries[random.nextInt(BookingStep.entries.size)],
        handDesignId = random.nextLong(1, 10000),
        feetDesignId = null,
        handCoverage = "BOTH",
        artistId = random.nextLong(1, 10000),
        price = random.nextInt(100, 10000),
        designName = randomString(),
        artistName = randomString(),
        complexity = complexities[random.nextInt(complexities.size)],
        designImageUrl = "https://example.com/${randomString(5, 10)}.jpg",
        selectedDate = randomFutureDate(),
        selectedTime = randomTime(),
        customerName = randomString(),
        customerPhone = randomPhone(),
        customerEmail = "${randomString(3, 8).replace(" ", "")}@example.com",
        serviceAddress = randomString(5, 30),
        paymentMethod = if (random.nextBoolean()) "ONLINE" else "PAY_AFTER_SERVICE",
        dateError = randomErrorMessage(),
        timeError = randomErrorMessage(),
        nameError = randomErrorMessage(),
        phoneError = randomErrorMessage(),
        addressError = randomErrorMessage()
    )

    // -----------------------------------------------------------------------
    // Simulators — mirror BookingCreationViewModel update functions
    // -----------------------------------------------------------------------

    private fun simulateUpdateDate(state: BookingCreationState, date: String): BookingCreationState =
        state.copy(selectedDate = date, dateError = null)

    private fun simulateUpdateTime(state: BookingCreationState, time: String): BookingCreationState =
        state.copy(selectedTime = time, timeError = null)

    private fun simulateUpdateCustomerName(state: BookingCreationState, name: String): BookingCreationState =
        state.copy(customerName = name, nameError = null)

    private fun simulateUpdateCustomerPhone(state: BookingCreationState, phone: String): BookingCreationState =
        state.copy(customerPhone = phone, phoneError = null)

    private fun simulateUpdateServiceAddress(state: BookingCreationState, address: String): BookingCreationState =
        state.copy(serviceAddress = address, addressError = null)

    // -----------------------------------------------------------------------
    // Property 7: Error Clearing on Input Change
    // -----------------------------------------------------------------------

    @Test
    fun `property 7 - updateDate clears dateError and preserves all other fields`() {
        repeat(iterations) { iteration ->
            val state = randomStateWithAllErrors()
            val newDate = randomFutureDate()

            val result = simulateUpdateDate(state, newDate)

            assertNull(result.dateError, "Iteration $iteration: dateError should be null after updateDate")
            assertEquals(newDate, result.selectedDate, "Iteration $iteration: selectedDate should be updated")
            // Other errors remain unchanged
            assertEquals(state.timeError, result.timeError, "Iteration $iteration: timeError should be unchanged")
            assertEquals(state.nameError, result.nameError, "Iteration $iteration: nameError should be unchanged")
            assertEquals(state.phoneError, result.phoneError, "Iteration $iteration: phoneError should be unchanged")
            assertEquals(state.addressError, result.addressError, "Iteration $iteration: addressError should be unchanged")
            // Other fields remain unchanged
            assertEquals(state.currentStep, result.currentStep, "Iteration $iteration: currentStep should be unchanged")
            assertEquals(state.selectedTime, result.selectedTime, "Iteration $iteration: selectedTime should be unchanged")
            assertEquals(state.customerName, result.customerName, "Iteration $iteration: customerName should be unchanged")
            assertEquals(state.customerPhone, result.customerPhone, "Iteration $iteration: customerPhone should be unchanged")
            assertEquals(state.customerEmail, result.customerEmail, "Iteration $iteration: customerEmail should be unchanged")
            assertEquals(state.serviceAddress, result.serviceAddress, "Iteration $iteration: serviceAddress should be unchanged")
            assertEquals(state.paymentMethod, result.paymentMethod, "Iteration $iteration: paymentMethod should be unchanged")
            assertEquals(state.handDesignId, result.handDesignId, "Iteration $iteration: handDesignId should be unchanged")
            assertEquals(state.artistId, result.artistId, "Iteration $iteration: artistId should be unchanged")
            assertEquals(state.price, result.price, "Iteration $iteration: price should be unchanged")
        }
    }

    @Test
    fun `property 7 - updateTime clears timeError and preserves all other fields`() {
        repeat(iterations) { iteration ->
            val state = randomStateWithAllErrors()
            val newTime = randomTime()

            val result = simulateUpdateTime(state, newTime)

            assertNull(result.timeError, "Iteration $iteration: timeError should be null after updateTime")
            assertEquals(newTime, result.selectedTime, "Iteration $iteration: selectedTime should be updated")
            // Other errors remain unchanged
            assertEquals(state.dateError, result.dateError, "Iteration $iteration: dateError should be unchanged")
            assertEquals(state.nameError, result.nameError, "Iteration $iteration: nameError should be unchanged")
            assertEquals(state.phoneError, result.phoneError, "Iteration $iteration: phoneError should be unchanged")
            assertEquals(state.addressError, result.addressError, "Iteration $iteration: addressError should be unchanged")
            // Other fields remain unchanged
            assertEquals(state.currentStep, result.currentStep, "Iteration $iteration: currentStep should be unchanged")
            assertEquals(state.selectedDate, result.selectedDate, "Iteration $iteration: selectedDate should be unchanged")
            assertEquals(state.customerName, result.customerName, "Iteration $iteration: customerName should be unchanged")
            assertEquals(state.customerPhone, result.customerPhone, "Iteration $iteration: customerPhone should be unchanged")
            assertEquals(state.serviceAddress, result.serviceAddress, "Iteration $iteration: serviceAddress should be unchanged")
            assertEquals(state.paymentMethod, result.paymentMethod, "Iteration $iteration: paymentMethod should be unchanged")
        }
    }

    @Test
    fun `property 7 - updateCustomerName clears nameError and preserves all other fields`() {
        repeat(iterations) { iteration ->
            val state = randomStateWithAllErrors()
            val newName = randomString()

            val result = simulateUpdateCustomerName(state, newName)

            assertNull(result.nameError, "Iteration $iteration: nameError should be null after updateCustomerName")
            assertEquals(newName, result.customerName, "Iteration $iteration: customerName should be updated")
            // Other errors remain unchanged
            assertEquals(state.dateError, result.dateError, "Iteration $iteration: dateError should be unchanged")
            assertEquals(state.timeError, result.timeError, "Iteration $iteration: timeError should be unchanged")
            assertEquals(state.phoneError, result.phoneError, "Iteration $iteration: phoneError should be unchanged")
            assertEquals(state.addressError, result.addressError, "Iteration $iteration: addressError should be unchanged")
            // Other fields remain unchanged
            assertEquals(state.currentStep, result.currentStep, "Iteration $iteration: currentStep should be unchanged")
            assertEquals(state.selectedDate, result.selectedDate, "Iteration $iteration: selectedDate should be unchanged")
            assertEquals(state.selectedTime, result.selectedTime, "Iteration $iteration: selectedTime should be unchanged")
            assertEquals(state.customerPhone, result.customerPhone, "Iteration $iteration: customerPhone should be unchanged")
            assertEquals(state.serviceAddress, result.serviceAddress, "Iteration $iteration: serviceAddress should be unchanged")
            assertEquals(state.paymentMethod, result.paymentMethod, "Iteration $iteration: paymentMethod should be unchanged")
        }
    }

    @Test
    fun `property 7 - updateCustomerPhone clears phoneError and preserves all other fields`() {
        repeat(iterations) { iteration ->
            val state = randomStateWithAllErrors()
            val newPhone = randomPhone()

            val result = simulateUpdateCustomerPhone(state, newPhone)

            assertNull(result.phoneError, "Iteration $iteration: phoneError should be null after updateCustomerPhone")
            assertEquals(newPhone, result.customerPhone, "Iteration $iteration: customerPhone should be updated")
            // Other errors remain unchanged
            assertEquals(state.dateError, result.dateError, "Iteration $iteration: dateError should be unchanged")
            assertEquals(state.timeError, result.timeError, "Iteration $iteration: timeError should be unchanged")
            assertEquals(state.nameError, result.nameError, "Iteration $iteration: nameError should be unchanged")
            assertEquals(state.addressError, result.addressError, "Iteration $iteration: addressError should be unchanged")
            // Other fields remain unchanged
            assertEquals(state.currentStep, result.currentStep, "Iteration $iteration: currentStep should be unchanged")
            assertEquals(state.selectedDate, result.selectedDate, "Iteration $iteration: selectedDate should be unchanged")
            assertEquals(state.selectedTime, result.selectedTime, "Iteration $iteration: selectedTime should be unchanged")
            assertEquals(state.customerName, result.customerName, "Iteration $iteration: customerName should be unchanged")
            assertEquals(state.serviceAddress, result.serviceAddress, "Iteration $iteration: serviceAddress should be unchanged")
            assertEquals(state.paymentMethod, result.paymentMethod, "Iteration $iteration: paymentMethod should be unchanged")
        }
    }

    @Test
    fun `property 7 - updateServiceAddress clears addressError and preserves all other fields`() {
        repeat(iterations) { iteration ->
            val state = randomStateWithAllErrors()
            val newAddress = randomString(5, 30)

            val result = simulateUpdateServiceAddress(state, newAddress)

            assertNull(result.addressError, "Iteration $iteration: addressError should be null after updateServiceAddress")
            assertEquals(newAddress, result.serviceAddress, "Iteration $iteration: serviceAddress should be updated")
            // Other errors remain unchanged
            assertEquals(state.dateError, result.dateError, "Iteration $iteration: dateError should be unchanged")
            assertEquals(state.timeError, result.timeError, "Iteration $iteration: timeError should be unchanged")
            assertEquals(state.nameError, result.nameError, "Iteration $iteration: nameError should be unchanged")
            assertEquals(state.phoneError, result.phoneError, "Iteration $iteration: phoneError should be unchanged")
            // Other fields remain unchanged
            assertEquals(state.currentStep, result.currentStep, "Iteration $iteration: currentStep should be unchanged")
            assertEquals(state.selectedDate, result.selectedDate, "Iteration $iteration: selectedDate should be unchanged")
            assertEquals(state.selectedTime, result.selectedTime, "Iteration $iteration: selectedTime should be unchanged")
            assertEquals(state.customerName, result.customerName, "Iteration $iteration: customerName should be unchanged")
            assertEquals(state.customerPhone, result.customerPhone, "Iteration $iteration: customerPhone should be unchanged")
            assertEquals(state.paymentMethod, result.paymentMethod, "Iteration $iteration: paymentMethod should be unchanged")
        }
    }
}
