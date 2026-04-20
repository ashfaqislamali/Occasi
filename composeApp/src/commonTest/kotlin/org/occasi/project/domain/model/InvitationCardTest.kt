package org.occasi.project.domain.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class InvitationCardTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun `serialization round-trip preserves all fields for wedding card`() {
        val card = InvitationCard(
            id = 1L, imageUrl = "https://example.com/image1.jpg", price = 150,
            finish = Finish.MATTE, printType = PrintType.DIGITAL,
            availableSizes = listOf("5×7 inches", "6×9 inches"),
            paperWeight = 300, material = CardMaterial.CARDSTOCK,
            tags = listOf("WEDDING", "ELEGANT"), name = "Royal Elegance",
            description = "Beautiful wedding card", minOrderQuantity = 50,
            numberOfOrders = 100, averageRating = 4.5, reviewCount = 10
        )
        assertEquals(card, json.decodeFromString(json.encodeToString(card)))
    }

    @Test
    fun `serialization round-trip preserves all fields for engagement card`() {
        val card = InvitationCard(
            id = 2L, imageUrl = "https://example.com/image2.jpg", price = 80,
            finish = Finish.GLOSSY, printType = PrintType.OFFSET,
            availableSizes = listOf("4×6 inches"),
            paperWeight = 250, material = CardMaterial.COTTON,
            tags = listOf("ENGAGEMENT"), name = "Promise Ring",
            minOrderQuantity = 25, numberOfOrders = 50
        )
        assertEquals(card, json.decodeFromString(json.encodeToString(card)))
    }

    @Test
    fun `serialization round-trip with wood material and foil stamped finish`() {
        val card = InvitationCard(
            id = 5L, imageUrl = "https://example.com/image5.jpg", price = 400,
            finish = Finish.FOIL_STAMPED, printType = PrintType.LETTERPRESS,
            availableSizes = listOf("5×7 inches", "6×9 inches", "4×6 inches"),
            paperWeight = 320, material = CardMaterial.WOOD,
            tags = listOf("WEDDING", "RUSTIC"), name = "Rustic Charm",
            description = "Eco-friendly wooden invitation", minOrderQuantity = 25,
            numberOfOrders = 30, averageRating = 5.0, reviewCount = 2
        )
        assertEquals(card, json.decodeFromString(json.encodeToString(card)))
    }

    @Test
    fun `enum display names are correct`() {
        assertEquals("Matte", Finish.MATTE.displayName)
        assertEquals("Glossy", Finish.GLOSSY.displayName)
        assertEquals("Textured", Finish.TEXTURED.displayName)
        assertEquals("Embossed", Finish.EMBOSSED.displayName)
        assertEquals("Foil Stamped", Finish.FOIL_STAMPED.displayName)
        assertEquals("Digital", PrintType.DIGITAL.displayName)
        assertEquals("Offset", PrintType.OFFSET.displayName)
        assertEquals("Screen Print", PrintType.SCREEN_PRINT.displayName)
        assertEquals("Letterpress", PrintType.LETTERPRESS.displayName)
        assertEquals("Cardstock", CardMaterial.CARDSTOCK.displayName)
        assertEquals("Cotton", CardMaterial.COTTON.displayName)
        assertEquals("Velvet", CardMaterial.VELVET.displayName)
        assertEquals("Acrylic", CardMaterial.ACRYLIC.displayName)
        assertEquals("Wood", CardMaterial.WOOD.displayName)
    }
}
