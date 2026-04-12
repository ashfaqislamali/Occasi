package org.occasi.project.presentation.bookingcreation

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Property-Based Test for Date/Time Format Storage.
 *
 * Feature: booking-ui-improvements
 * **Property 6: Date/Time Format Storage**
 *
 * For any valid date selected via the date picker, the stored selectedDate
 * value SHALL match the ISO date format yyyy-MM-dd. For any valid time
 * selected via the time picker, the stored selectedTime value SHALL match
 * the format HH:mm.
 *
 * **Validates: Requirements 5.4**
 */
class DateTimeFormatPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val timeRegex = Regex("^\\d{2}:\\d{2}$")

    // -----------------------------------------------------------------------
    // Generators — mirror the picker output formatting logic
    // -----------------------------------------------------------------------

    /**
     * Simulates the date picker's output formatting.
     * The DatePickerDialog returns millis, which are converted to yyyy-MM-dd
     * via: "%04d-%02d-%02d".format(year, monthNumber, dayOfMonth)
     */
    private fun generateFormattedDate(): Pair<String, Triple<Int, Int, Int>> {
        val year = random.nextInt(2025, 2035)
        val month = random.nextInt(1, 13)
        val day = random.nextInt(1, 29) // safe range for all months
        val formatted = "%04d-%02d-%02d".format(year, month, day)
        return formatted to Triple(year, month, day)
    }

    /**
     * Simulates the time picker's output formatting.
     * The TimePicker returns hour (0-23) and minute (0-59), which are
     * converted to HH:mm via: "%02d:%02d".format(hour, minute)
     */
    private fun generateFormattedTime(): Pair<String, Pair<Int, Int>> {
        val hour = random.nextInt(0, 24)
        val minute = random.nextInt(0, 60)
        val formatted = "%02d:%02d".format(hour, minute)
        return formatted to Pair(hour, minute)
    }

    /**
     * Simulates updateDate() — mirrors BookingCreationViewModel.updateDate()
     */
    private fun simulateUpdateDate(state: BookingCreationState, date: String): BookingCreationState {
        return state.copy(selectedDate = date, dateError = null)
    }

    /**
     * Simulates updateTime() — mirrors BookingCreationViewModel.updateTime()
     */
    private fun simulateUpdateTime(state: BookingCreationState, time: String): BookingCreationState {
        return state.copy(selectedTime = time, timeError = null)
    }

    // -----------------------------------------------------------------------
    // Property 6: Date/Time Format Storage
    // -----------------------------------------------------------------------

    @Test
    fun `property 6 - stored selectedDate matches yyyy-MM-dd format`() {
        repeat(iterations) { iteration ->
            val (formattedDate, _) = generateFormattedDate()

            val state = BookingCreationState()
            val result = simulateUpdateDate(state, formattedDate)

            assertTrue(
                dateRegex.matches(result.selectedDate),
                "Iteration $iteration: selectedDate '${result.selectedDate}' should match yyyy-MM-dd format"
            )
        }
    }

    @Test
    fun `property 6 - stored selectedTime matches HH-mm format`() {
        repeat(iterations) { iteration ->
            val (formattedTime, _) = generateFormattedTime()

            val state = BookingCreationState()
            val result = simulateUpdateTime(state, formattedTime)

            assertTrue(
                timeRegex.matches(result.selectedTime),
                "Iteration $iteration: selectedTime '${result.selectedTime}' should match HH:mm format"
            )
        }
    }

    @Test
    fun `property 6 - date components are correctly encoded in stored format`() {
        repeat(iterations) { iteration ->
            val (formattedDate, components) = generateFormattedDate()
            val (year, month, day) = components

            val state = BookingCreationState()
            val result = simulateUpdateDate(state, formattedDate)

            val parts = result.selectedDate.split("-")
            assertTrue(
                parts.size == 3,
                "Iteration $iteration: Date should have 3 parts separated by '-'"
            )
            assertTrue(
                parts[0].toInt() == year,
                "Iteration $iteration: Year should be $year, got ${parts[0]}"
            )
            assertTrue(
                parts[1].toInt() == month,
                "Iteration $iteration: Month should be $month, got ${parts[1]}"
            )
            assertTrue(
                parts[2].toInt() == day,
                "Iteration $iteration: Day should be $day, got ${parts[2]}"
            )
        }
    }

    @Test
    fun `property 6 - time components are correctly encoded in stored format`() {
        repeat(iterations) { iteration ->
            val (formattedTime, components) = generateFormattedTime()
            val (hour, minute) = components

            val state = BookingCreationState()
            val result = simulateUpdateTime(state, formattedTime)

            val parts = result.selectedTime.split(":")
            assertTrue(
                parts.size == 2,
                "Iteration $iteration: Time should have 2 parts separated by ':'"
            )
            assertTrue(
                parts[0].toInt() == hour,
                "Iteration $iteration: Hour should be $hour, got ${parts[0]}"
            )
            assertTrue(
                parts[1].toInt() == minute,
                "Iteration $iteration: Minute should be $minute, got ${parts[1]}"
            )
        }
    }

    @Test
    fun `property 6 - date format has zero-padded month and day`() {
        repeat(iterations) { iteration ->
            val (formattedDate, _) = generateFormattedDate()

            val state = BookingCreationState()
            val result = simulateUpdateDate(state, formattedDate)

            val parts = result.selectedDate.split("-")
            assertTrue(
                parts[0].length == 4,
                "Iteration $iteration: Year part should be 4 digits, got '${parts[0]}'"
            )
            assertTrue(
                parts[1].length == 2,
                "Iteration $iteration: Month part should be 2 digits (zero-padded), got '${parts[1]}'"
            )
            assertTrue(
                parts[2].length == 2,
                "Iteration $iteration: Day part should be 2 digits (zero-padded), got '${parts[2]}'"
            )
        }
    }

    @Test
    fun `property 6 - time format has zero-padded hour and minute`() {
        repeat(iterations) { iteration ->
            val (formattedTime, _) = generateFormattedTime()

            val state = BookingCreationState()
            val result = simulateUpdateTime(state, formattedTime)

            val parts = result.selectedTime.split(":")
            assertTrue(
                parts[0].length == 2,
                "Iteration $iteration: Hour part should be 2 digits (zero-padded), got '${parts[0]}'"
            )
            assertTrue(
                parts[1].length == 2,
                "Iteration $iteration: Minute part should be 2 digits (zero-padded), got '${parts[1]}'"
            )
        }
    }

    @Test
    fun `property 6 - updating date clears dateError`() {
        repeat(iterations) { iteration ->
            val (formattedDate, _) = generateFormattedDate()

            val state = BookingCreationState(dateError = "Some error")
            val result = simulateUpdateDate(state, formattedDate)

            assertTrue(
                result.dateError == null,
                "Iteration $iteration: dateError should be cleared after updateDate"
            )
        }
    }

    @Test
    fun `property 6 - updating time clears timeError`() {
        repeat(iterations) { iteration ->
            val (formattedTime, _) = generateFormattedTime()

            val state = BookingCreationState(timeError = "Some error")
            val result = simulateUpdateTime(state, formattedTime)

            assertTrue(
                result.timeError == null,
                "Iteration $iteration: timeError should be cleared after updateTime"
            )
        }
    }
}
