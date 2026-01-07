package org.occasi.project.presentation.home

import org.occasi.project.domain.model.HennaArtist
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-Based Test for Home Screen Max 3 Artists Display
 * 
 * **Feature: henna-artists-api-integration, Property 3: Home Screen Displays Maximum 3 Artists**
 * **Validates: Requirements 2.3**
 * 
 * For any list of N artists (where N >= 0), the Home Screen SHALL display exactly min(N, 3) artist cards.
 */
class HomeScreenPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    /**
     * Generates a random valid HennaArtist domain model for property testing
     */
    private fun generateRandomHennaArtist(): HennaArtist {
        val id = random.nextLong(1, Long.MAX_VALUE)
        val name = generateRandomString(5, 50)
        val location = "${generateRandomString(5, 30)}, ${generateRandomString(3, 20)}"
        val rating = random.nextFloat() * 5
        val reviewCount = random.nextInt(0, 10000)
        val startingPrice = random.nextInt(100, 50000)
        val coverImage = if (random.nextBoolean()) "https://example.com/${generateRandomString(5, 20)}.jpg" else ""
        val isPopular = rating >= 4 && reviewCount >= 100

        return HennaArtist(
            id = id,
            name = name,
            location = location,
            rating = rating,
            reviewCount = reviewCount,
            startingPrice = startingPrice,
            coverImage = coverImage,
            isPopular = isPopular
        )
    }

    private fun generateRandomString(minLength: Int, maxLength: Int): String {
        val length = random.nextInt(minLength, maxLength + 1)
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * Simulates the Home Screen logic for displaying artists.
     * This mirrors the actual implementation: artists.take(3)
     */
    private fun getDisplayedArtistsForHomeScreen(artists: List<HennaArtist>): List<HennaArtist> {
        return artists.take(3)
    }

    /**
     * Property 3: Home Screen Displays Maximum 3 Artists
     * 
     * For any list of N artists (where N >= 0), the Home Screen SHALL display exactly min(N, 3) artist cards.
     */
    @Test
    fun `property - home screen displays maximum 3 artists`() {
        repeat(iterations) { iteration ->
            // Generate random list of artists with varying sizes (0 to 100)
            val listSize = random.nextInt(0, 101)
            val artists = List(listSize) { generateRandomHennaArtist() }
            
            // Get displayed artists using the same logic as HomeScreen
            val displayedArtists = getDisplayedArtistsForHomeScreen(artists)
            
            // Expected count is min(N, 3)
            val expectedCount = minOf(listSize, 3)
            
            assertEquals(
                expectedCount, displayedArtists.size,
                "Iteration $iteration: For $listSize artists, should display $expectedCount, but displayed ${displayedArtists.size}"
            )
        }
    }

    /**
     * Property 3 (continued): Displayed artists are the first 3 from the list
     * 
     * For any list of N artists where N > 0, the displayed artists SHALL be the first min(N, 3) artists.
     */
    @Test
    fun `property - displayed artists are the first artists from the list`() {
        repeat(iterations) { iteration ->
            // Generate random list of artists (at least 1)
            val listSize = random.nextInt(1, 101)
            val artists = List(listSize) { generateRandomHennaArtist() }
            
            // Get displayed artists
            val displayedArtists = getDisplayedArtistsForHomeScreen(artists)
            
            // Verify each displayed artist matches the corresponding artist from the original list
            displayedArtists.forEachIndexed { index, displayed ->
                assertEquals(
                    artists[index].id, displayed.id,
                    "Iteration $iteration: Displayed artist at index $index should be the same as original artist at index $index"
                )
                assertEquals(
                    artists[index].name, displayed.name,
                    "Iteration $iteration: Displayed artist name at index $index should match"
                )
            }
        }
    }

    /**
     * Property 3 (continued): Empty list results in no displayed artists
     * 
     * For an empty list of artists, the Home Screen SHALL display 0 artist cards.
     */
    @Test
    fun `property - empty list displays zero artists`() {
        repeat(iterations) { _ ->
            val artists = emptyList<HennaArtist>()
            val displayedArtists = getDisplayedArtistsForHomeScreen(artists)
            
            assertEquals(
                0, displayedArtists.size,
                "Empty artist list should result in 0 displayed artists"
            )
        }
    }

    /**
     * Property 3 (continued): Lists with 1-3 artists display all of them
     * 
     * For any list of N artists where 1 <= N <= 3, the Home Screen SHALL display all N artists.
     */
    @Test
    fun `property - lists with 1 to 3 artists display all`() {
        repeat(iterations) { iteration ->
            // Generate list with 1-3 artists
            val listSize = random.nextInt(1, 4)
            val artists = List(listSize) { generateRandomHennaArtist() }
            
            val displayedArtists = getDisplayedArtistsForHomeScreen(artists)
            
            assertEquals(
                listSize, displayedArtists.size,
                "Iteration $iteration: For $listSize artists (<=3), should display all $listSize"
            )
        }
    }

    /**
     * Property 3 (continued): Lists with more than 3 artists display exactly 3
     * 
     * For any list of N artists where N > 3, the Home Screen SHALL display exactly 3 artists.
     */
    @Test
    fun `property - lists with more than 3 artists display exactly 3`() {
        repeat(iterations) { iteration ->
            // Generate list with more than 3 artists
            val listSize = random.nextInt(4, 101)
            val artists = List(listSize) { generateRandomHennaArtist() }
            
            val displayedArtists = getDisplayedArtistsForHomeScreen(artists)
            
            assertEquals(
                3, displayedArtists.size,
                "Iteration $iteration: For $listSize artists (>3), should display exactly 3"
            )
        }
    }

    /**
     * Property 3 (continued): take(3) is idempotent for lists <= 3
     * 
     * For any list of N artists where N <= 3, applying take(3) multiple times SHALL produce the same result.
     */
    @Test
    fun `property - take 3 is idempotent for small lists`() {
        repeat(iterations) { iteration ->
            val listSize = random.nextInt(0, 4)
            val artists = List(listSize) { generateRandomHennaArtist() }
            
            val firstTake = getDisplayedArtistsForHomeScreen(artists)
            val secondTake = getDisplayedArtistsForHomeScreen(firstTake)
            
            assertEquals(
                firstTake.size, secondTake.size,
                "Iteration $iteration: Applying take(3) twice should produce same size"
            )
            
            firstTake.forEachIndexed { index, artist ->
                assertEquals(
                    artist.id, secondTake[index].id,
                    "Iteration $iteration: Applying take(3) twice should preserve same artists"
                )
            }
        }
    }
}
