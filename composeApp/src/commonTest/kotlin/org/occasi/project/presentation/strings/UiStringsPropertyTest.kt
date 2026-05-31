package org.occasi.project.presentation.strings

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Property-based tests for UiStrings format functions.
 * Feature: centralize-constants
 * Uses manual random generation with 100 iterations per property.
 */
class UiStringsPropertyTest {

    // -----------------------------------------------------------------------
    // Property 3: Format functions produce strings containing their dynamic arguments
    // For any valid input parameters passed to a format function in UiStrings,
    // the returned string contains the string representation of each parameter value.
    // **Validates: Requirements 3.1, 3.6**
    // Feature: centralize-constants, Property 3: Format functions produce strings containing their dynamic arguments
    // -----------------------------------------------------------------------

    @Test
    fun `Property 3 - Top-level format functions produce strings containing their dynamic arguments`() {
        val rng = Random(seed = 42)
        repeat(100) { iteration ->
            val intVal1 = rng.nextInt(0, 10000)
            val intVal2 = rng.nextInt(1, 100)
            val longVal = rng.nextLong(1, Long.MAX_VALUE)
            val stringVal = buildString {
                val length = rng.nextInt(1, 20)
                repeat(length) { append(('a'..'z').random(rng)) }
            }

            // imageCount(current: Int, max: Int)
            val imageCountResult = UiStrings.imageCount(intVal1, intVal2)
            assertTrue(
                imageCountResult.contains(intVal1.toString()),
                "UiStrings.imageCount($intVal1, $intVal2) does not contain '$intVal1' at iteration $iteration"
            )
            assertTrue(
                imageCountResult.contains(intVal2.toString()),
                "UiStrings.imageCount($intVal1, $intVal2) does not contain '$intVal2' at iteration $iteration"
            )

            // resendCountdown(seconds: Int)
            val seconds = rng.nextInt(0, 300)
            val resendResult = UiStrings.resendCountdown(seconds)
            assertTrue(
                resendResult.contains(seconds.toString()),
                "UiStrings.resendCountdown($seconds) does not contain '$seconds' at iteration $iteration"
            )

            // priceFormatted(price: Int)
            val price = rng.nextInt(0, 100000)
            val priceResult = UiStrings.priceFormatted(price)
            assertTrue(
                priceResult.contains(price.toString()),
                "UiStrings.priceFormatted($price) does not contain '$price' at iteration $iteration"
            )

            // bookingId(id: Long)
            val bookingIdResult = UiStrings.bookingId(longVal)
            assertTrue(
                bookingIdResult.contains(longVal.toString()),
                "UiStrings.bookingId($longVal) does not contain '$longVal' at iteration $iteration"
            )

            // byArtist(name: String)
            val byArtistResult = UiStrings.byArtist(stringVal)
            assertTrue(
                byArtistResult.contains(stringVal),
                "UiStrings.byArtist('$stringVal') does not contain '$stringVal' at iteration $iteration"
            )

            // portfolioCount(current: Int, max: Int)
            val portfolioResult = UiStrings.portfolioCount(intVal1, intVal2)
            assertTrue(
                portfolioResult.contains(intVal1.toString()),
                "UiStrings.portfolioCount($intVal1, $intVal2) does not contain '$intVal1' at iteration $iteration"
            )
            assertTrue(
                portfolioResult.contains(intVal2.toString()),
                "UiStrings.portfolioCount($intVal1, $intVal2) does not contain '$intVal2' at iteration $iteration"
            )

            // starContentDescription(index: Int)
            val starIndex = rng.nextInt(1, 6)
            val starResult = UiStrings.starContentDescription(starIndex)
            assertTrue(
                starResult.contains(starIndex.toString()),
                "UiStrings.starContentDescription($starIndex) does not contain '$starIndex' at iteration $iteration"
            )

            // stepCompleted(step: Int)
            val step = rng.nextInt(1, 10)
            val stepResult = UiStrings.stepCompleted(step)
            assertTrue(
                stepResult.contains(step.toString()),
                "UiStrings.stepCompleted($step) does not contain '$step' at iteration $iteration"
            )
        }
    }

    @Test
    fun `Property 3 - ForgotPassword format functions produce strings containing their dynamic arguments`() {
        val rng = Random(seed = 42)
        repeat(100) { iteration ->
            val email = buildString {
                val nameLen = rng.nextInt(3, 12)
                repeat(nameLen) { append(('a'..'z').random(rng)) }
                append("@")
                val domainLen = rng.nextInt(3, 8)
                repeat(domainLen) { append(('a'..'z').random(rng)) }
                append(".com")
            }

            // ForgotPassword.subtitleOtp(email: String)
            val subtitleResult = UiStrings.ForgotPassword.subtitleOtp(email)
            assertTrue(
                subtitleResult.contains(email),
                "UiStrings.ForgotPassword.subtitleOtp('$email') does not contain '$email' at iteration $iteration"
            )
        }
    }

    @Test
    fun `Property 3 - Verification format functions produce strings containing their dynamic arguments`() {
        val rng = Random(seed = 42)
        repeat(100) { iteration ->
            val phone = buildString {
                append("+")
                repeat(rng.nextInt(10, 13)) { append(rng.nextInt(0, 10)) }
            }
            val email = buildString {
                val nameLen = rng.nextInt(3, 12)
                repeat(nameLen) { append(('a'..'z').random(rng)) }
                append("@")
                val domainLen = rng.nextInt(3, 8)
                repeat(domainLen) { append(('a'..'z').random(rng)) }
                append(".com")
            }

            // Verification.otpSentTo(phone: String)
            val otpSentToResult = UiStrings.Verification.otpSentTo(phone)
            assertTrue(
                otpSentToResult.contains(phone),
                "UiStrings.Verification.otpSentTo('$phone') does not contain '$phone' at iteration $iteration"
            )

            // Verification.otpSentToEmail(email: String)
            val otpSentToEmailResult = UiStrings.Verification.otpSentToEmail(email)
            assertTrue(
                otpSentToEmailResult.contains(email),
                "UiStrings.Verification.otpSentToEmail('$email') does not contain '$email' at iteration $iteration"
            )

            // Verification.otpSentToPhone(phone: String)
            val otpSentToPhoneResult = UiStrings.Verification.otpSentToPhone(phone)
            assertTrue(
                otpSentToPhoneResult.contains(phone),
                "UiStrings.Verification.otpSentToPhone('$phone') does not contain '$phone' at iteration $iteration"
            )

            // Verification.emailLabel(email: String)
            val emailLabelResult = UiStrings.Verification.emailLabel(email)
            assertTrue(
                emailLabelResult.contains(email),
                "UiStrings.Verification.emailLabel('$email') does not contain '$email' at iteration $iteration"
            )

            // Verification.phoneLabel(phone: String)
            val phoneLabelResult = UiStrings.Verification.phoneLabel(phone)
            assertTrue(
                phoneLabelResult.contains(phone),
                "UiStrings.Verification.phoneLabel('$phone') does not contain '$phone' at iteration $iteration"
            )
        }
    }

    @Test
    fun `Property 3 - Onboarding format functions produce strings containing their dynamic arguments`() {
        val rng = Random(seed = 42)
        repeat(100) { iteration ->
            val current = rng.nextInt(0, 20)
            val max = rng.nextInt(1, 20)

            // Onboarding.imageCount(current: Int, max: Int)
            val imageCountResult = UiStrings.Onboarding.imageCount(current, max)
            assertTrue(
                imageCountResult.contains(current.toString()),
                "UiStrings.Onboarding.imageCount($current, $max) does not contain '$current' at iteration $iteration"
            )
            assertTrue(
                imageCountResult.contains(max.toString()),
                "UiStrings.Onboarding.imageCount($current, $max) does not contain '$max' at iteration $iteration"
            )

            // Onboarding.maxImagesReached(max: Int)
            val maxVal = rng.nextInt(1, 50)
            val maxImagesResult = UiStrings.Onboarding.maxImagesReached(maxVal)
            assertTrue(
                maxImagesResult.contains(maxVal.toString()),
                "UiStrings.Onboarding.maxImagesReached($maxVal) does not contain '$maxVal' at iteration $iteration"
            )
        }
    }

    @Test
    fun `Property 3 - ArtistDashboard format functions produce strings containing their dynamic arguments`() {
        val rng = Random(seed = 42)
        repeat(100) { iteration ->
            val tabTitle = buildString {
                val length = rng.nextInt(3, 15)
                repeat(length) { append(('A'..'Z').random(rng)) }
            }

            // ArtistDashboard.noBookings(tabTitle: String)
            val noBookingsResult = UiStrings.ArtistDashboard.noBookings(tabTitle)
            assertTrue(
                noBookingsResult.contains(tabTitle.lowercase()),
                "UiStrings.ArtistDashboard.noBookings('$tabTitle') does not contain '${tabTitle.lowercase()}' at iteration $iteration"
            )
        }
    }

    @Test
    fun `Property 3 - Booking format functions produce strings containing their dynamic arguments`() {
        val rng = Random(seed = 42)
        repeat(100) { iteration ->
            val price = rng.nextInt(0, 100000)
            val amount = rng.nextInt(0, 100000)
            val longVal = rng.nextLong(1, Long.MAX_VALUE)
            val stringVal = buildString {
                val length = rng.nextInt(1, 20)
                repeat(length) { append(('a'..'z').random(rng)) }
            }

            // Booking.refundEstimate(price: Int)
            val refundEstimateResult = UiStrings.Booking.refundEstimate(price)
            assertTrue(
                refundEstimateResult.contains(price.toString()),
                "UiStrings.Booking.refundEstimate($price) does not contain '$price' at iteration $iteration"
            )

            // Booking.reasonLabel(reason: String)
            val reasonResult = UiStrings.Booking.reasonLabel(stringVal)
            assertTrue(
                reasonResult.contains(stringVal),
                "UiStrings.Booking.reasonLabel('$stringVal') does not contain '$stringVal' at iteration $iteration"
            )

            // Booking.refundAmount(amount: Int)
            val refundAmountResult = UiStrings.Booking.refundAmount(amount)
            assertTrue(
                refundAmountResult.contains(amount.toString()),
                "UiStrings.Booking.refundAmount($amount) does not contain '$amount' at iteration $iteration"
            )

            // Booking.bookingId(id: Long)
            val bookingIdResult = UiStrings.Booking.bookingId(longVal)
            assertTrue(
                bookingIdResult.contains(longVal.toString()),
                "UiStrings.Booking.bookingId($longVal) does not contain '$longVal' at iteration $iteration"
            )

            // Booking.byArtist(name: String)
            val byArtistResult = UiStrings.Booking.byArtist(stringVal)
            assertTrue(
                byArtistResult.contains(stringVal),
                "UiStrings.Booking.byArtist('$stringVal') does not contain '$stringVal' at iteration $iteration"
            )

            // Booking.artistLabel(name: String)
            val artistLabelResult = UiStrings.Booking.artistLabel(stringVal)
            assertTrue(
                artistLabelResult.contains(stringVal),
                "UiStrings.Booking.artistLabel('$stringVal') does not contain '$stringVal' at iteration $iteration"
            )

            // Booking.dateLabel(date: String)
            val dateStr = "${rng.nextInt(1, 32)}/${rng.nextInt(1, 13)}/${rng.nextInt(2020, 2030)}"
            val dateLabelResult = UiStrings.Booking.dateLabel(dateStr)
            assertTrue(
                dateLabelResult.contains(dateStr),
                "UiStrings.Booking.dateLabel('$dateStr') does not contain '$dateStr' at iteration $iteration"
            )

            // Booking.priceFormatted(price: Int)
            val priceFormattedResult = UiStrings.Booking.priceFormatted(price)
            assertTrue(
                priceFormattedResult.contains(price.toString()),
                "UiStrings.Booking.priceFormatted($price) does not contain '$price' at iteration $iteration"
            )
        }
    }
}
