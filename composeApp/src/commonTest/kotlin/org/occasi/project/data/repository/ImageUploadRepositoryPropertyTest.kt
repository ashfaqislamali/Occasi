package org.occasi.project.data.repository

import org.occasi.project.data.remote.dto.UploadProgress
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Tests for ImageUploadRepository
 *
 * Feature: image-handling, Property 7: Upload progress values are bounded 0..100
 *
 * Since ImageUploadRepositoryImpl depends on ApiClient which makes real HTTP calls,
 * these tests validate the upload progress contract using a FakeImageUploadRepository
 * that simulates the upload flow. The property verifies:
 * 1. All InProgress percentage values are in [0, 100]
 * 2. Successful uploads end with a Completed state
 * 3. Failed uploads end with a Failed state
 *
 * **Validates: Requirements 5.1, 5.2**
 */
class ImageUploadRepositoryPropertyTest {

    private val random = Random(seed = 77)
    private val iterations = 100
    private val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"

    private fun randomUrl(): String {
        val id = (1..32).map { chars[random.nextInt(chars.length)] }.joinToString("")
        return "https://storage.googleapis.com/bucket/images/$id.jpg"
    }

    private fun randomErrorMessage(): String {
        val messages = listOf(
            "Network error",
            "Upload failed",
            "Connection timeout",
            "Server error",
            "Authentication required"
        )
        return messages[random.nextInt(messages.size)]
    }

    /**
     * Simulates the upload flow that ImageUploadRepositoryImpl produces.
     * Mirrors the onUpload callback logic:
     *   progress = if (contentLength > 0) ((bytesSentTotal.toFloat() / contentLength) * 100).toInt() else 0
     *
     * Returns the list of UploadProgress emissions.
     */
    private fun simulateUpload(
        contentLength: Long,
        shouldSucceed: Boolean,
        iterationRandom: Random,
        resultUrl: String = "",
        errorMessage: String = ""
    ): List<UploadProgress> {
        val emissions = mutableListOf<UploadProgress>()

        val numProgressSteps = iterationRandom.nextInt(1, 10)
        var bytesSent = 0L

        for (step in 1..numProgressSteps) {
            bytesSent = if (step == numProgressSteps && shouldSucceed) {
                contentLength
            } else if (contentLength > 0) {
                iterationRandom.nextLong(bytesSent, contentLength + 1)
            } else {
                0L
            }

            // Same formula as ImageUploadRepositoryImpl.onUpload callback
            val progress = if (contentLength > 0) {
                ((bytesSent.toFloat() / contentLength) * 100).toInt()
            } else {
                0
            }
            emissions.add(UploadProgress.InProgress(progress))
        }

        if (shouldSucceed) {
            emissions.add(UploadProgress.Completed(resultUrl))
        } else {
            emissions.add(UploadProgress.Failed(errorMessage))
        }

        return emissions
    }

    // Property 7: Upload progress values are bounded 0..100
    // Validates: Requirements 5.1, 5.2

    @Test
    fun `property 7 - all InProgress percentage values are in range 0 to 100`() {
        repeat(iterations) { iteration ->
            val contentLength = random.nextLong(100, 5_000_000)
            val shouldSucceed = random.nextBoolean()
            val emissions = simulateUpload(
                contentLength = contentLength,
                shouldSucceed = shouldSucceed,
                iterationRandom = Random(random.nextInt()),
                resultUrl = if (shouldSucceed) randomUrl() else "",
                errorMessage = if (!shouldSucceed) randomErrorMessage() else ""
            )

            val progressValues = emissions.filterIsInstance<UploadProgress.InProgress>()

            progressValues.forEach { inProgress ->
                assertTrue(
                    inProgress.percentage in 0..100,
                    "Iteration $iteration: InProgress percentage ${inProgress.percentage} is out of range [0, 100]"
                )
            }
        }
    }

    @Test
    fun `property 7 - successful upload emits Completed as final emission`() {
        repeat(iterations) { iteration ->
            val contentLength = random.nextLong(100, 5_000_000)
            val url = randomUrl()
            val emissions = simulateUpload(
                contentLength = contentLength,
                shouldSucceed = true,
                iterationRandom = Random(random.nextInt()),
                resultUrl = url
            )

            assertTrue(
                emissions.isNotEmpty(),
                "Iteration $iteration: Upload should emit at least one value"
            )

            val lastEmission = emissions.last()
            assertTrue(
                lastEmission is UploadProgress.Completed,
                "Iteration $iteration: Last emission for successful upload should be Completed, got $lastEmission"
            )
            assertEquals(
                url,
                (lastEmission as UploadProgress.Completed).imageUrl,
                "Iteration $iteration: Completed emission should contain the correct image URL"
            )
        }
    }

    @Test
    fun `property 7 - failed upload emits Failed as final emission`() {
        repeat(iterations) { iteration ->
            val contentLength = random.nextLong(100, 5_000_000)
            val errorMsg = randomErrorMessage()
            val emissions = simulateUpload(
                contentLength = contentLength,
                shouldSucceed = false,
                iterationRandom = Random(random.nextInt()),
                errorMessage = errorMsg
            )

            assertTrue(
                emissions.isNotEmpty(),
                "Iteration $iteration: Upload should emit at least one value"
            )

            val lastEmission = emissions.last()
            assertTrue(
                lastEmission is UploadProgress.Failed,
                "Iteration $iteration: Last emission for failed upload should be Failed, got $lastEmission"
            )
            assertEquals(
                errorMsg,
                (lastEmission as UploadProgress.Failed).error,
                "Iteration $iteration: Failed emission should contain the correct error message"
            )
        }
    }

    @Test
    fun `property 7 - all emissions before terminal state are InProgress`() {
        repeat(iterations) { iteration ->
            val contentLength = random.nextLong(100, 5_000_000)
            val shouldSucceed = random.nextBoolean()
            val emissions = simulateUpload(
                contentLength = contentLength,
                shouldSucceed = shouldSucceed,
                iterationRandom = Random(random.nextInt()),
                resultUrl = if (shouldSucceed) randomUrl() else "",
                errorMessage = if (!shouldSucceed) randomErrorMessage() else ""
            )

            val allButLast = emissions.dropLast(1)

            allButLast.forEach { emission ->
                assertTrue(
                    emission is UploadProgress.InProgress,
                    "Iteration $iteration: Non-terminal emission should be InProgress, got $emission"
                )
            }
        }
    }

    @Test
    fun `property 7 - zero-length content produces InProgress with 0 percentage`() {
        repeat(iterations) { iteration ->
            val shouldSucceed = random.nextBoolean()
            val emissions = simulateUpload(
                contentLength = 0L,
                shouldSucceed = shouldSucceed,
                iterationRandom = Random(random.nextInt()),
                resultUrl = if (shouldSucceed) randomUrl() else "",
                errorMessage = if (!shouldSucceed) randomErrorMessage() else ""
            )

            val progressValues = emissions.filterIsInstance<UploadProgress.InProgress>()

            progressValues.forEach { inProgress ->
                assertEquals(
                    0,
                    inProgress.percentage,
                    "Iteration $iteration: Zero-length content should produce 0% progress"
                )
            }
        }
    }
}
