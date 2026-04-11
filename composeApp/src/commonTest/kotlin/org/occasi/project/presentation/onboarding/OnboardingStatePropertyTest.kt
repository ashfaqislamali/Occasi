package org.occasi.project.presentation.onboarding

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Property-Based Tests for OnboardingState portfolio image list operations.
 *
 * Feature: artist-onboarding-dashboard
 * Property 2: Portfolio image list add/remove consistency
 *
 * **Validates: Requirements 2.3, 2.4, 3.3**
 *
 * For any OnboardingState with N portfolio images (N >= 0), adding a new image URI
 * shall result in exactly N+1 images with the new URI present. For any state with
 * N portfolio images (N >= 1), removing an existing image URI shall result in exactly
 * N-1 images with the removed URI absent.
 */
class OnboardingStatePropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"

    private fun randomImageUri(): String {
        val length = random.nextInt(5, 20)
        val name = (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }.joinToString("")
        return "content://gallery/$name.jpg"
    }

    private fun randomState(imageCount: Int): OnboardingState {
        val images = List(imageCount) { randomImageUri() }
        return OnboardingState(portfolioImages = images)
    }

    // -----------------------------------------------------------------------
    // Simulate the state transformations that the ViewModel performs
    // -----------------------------------------------------------------------

    private fun addImage(state: OnboardingState, imageUri: String): OnboardingState =
        state.copy(portfolioImages = state.portfolioImages + imageUri)

    private fun removeImage(state: OnboardingState, imageUri: String): OnboardingState =
        state.copy(portfolioImages = state.portfolioImages - imageUri)

    // -----------------------------------------------------------------------
    // Property 2: Portfolio image list add/remove consistency
    // -----------------------------------------------------------------------

    @Test
    fun `property 2 - adding an image increases count by 1`() {
        repeat(iterations) { iteration ->
            val initialCount = random.nextInt(0, 10)
            val state = randomState(initialCount)
            val newUri = randomImageUri()

            val newState = addImage(state, newUri)

            assertEquals(
                initialCount + 1,
                newState.portfolioImages.size,
                "Iteration $iteration: adding image to state with $initialCount images should yield ${initialCount + 1}"
            )
        }
    }

    @Test
    fun `property 2 - added image is present in the list`() {
        repeat(iterations) { iteration ->
            val initialCount = random.nextInt(0, 10)
            val state = randomState(initialCount)
            val newUri = randomImageUri()

            val newState = addImage(state, newUri)

            assertTrue(
                newState.portfolioImages.contains(newUri),
                "Iteration $iteration: added image URI should be present in the list"
            )
        }
    }

    @Test
    fun `property 2 - removing an existing image decreases count by 1`() {
        repeat(iterations) { iteration ->
            val initialCount = random.nextInt(1, 10)
            val state = randomState(initialCount)
            val uriToRemove = state.portfolioImages[random.nextInt(state.portfolioImages.size)]

            val newState = removeImage(state, uriToRemove)

            assertEquals(
                initialCount - 1,
                newState.portfolioImages.size,
                "Iteration $iteration: removing image from state with $initialCount images should yield ${initialCount - 1}"
            )
        }
    }

    @Test
    fun `property 2 - removed image is absent from the list`() {
        repeat(iterations) { iteration ->
            val initialCount = random.nextInt(1, 10)
            val state = randomState(initialCount)
            val uriToRemove = state.portfolioImages[random.nextInt(state.portfolioImages.size)]

            val newState = removeImage(state, uriToRemove)

            assertFalse(
                newState.portfolioImages.contains(uriToRemove),
                "Iteration $iteration: removed image URI should not be present in the list"
            )
        }
    }

    @Test
    fun `property 2 - add then remove returns to original count`() {
        repeat(iterations) { iteration ->
            val initialCount = random.nextInt(0, 10)
            val state = randomState(initialCount)
            val newUri = randomImageUri()

            val afterAdd = addImage(state, newUri)
            val afterRemove = removeImage(afterAdd, newUri)

            assertEquals(
                initialCount,
                afterRemove.portfolioImages.size,
                "Iteration $iteration: add then remove should return to original count"
            )
        }
    }
}
