package org.occasi.project.domain.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tests for InvitationCard serialization round-trip.
 * Feature: invitation-cards-feature, Property 1: Serialization Round-Trip
 * Validates: Requirements 1.1, 1.4
 */
class InvitationCardTest {

    private val json = Json { 
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun `serialization round-trip preserves all fields for wedding card`() {
        val card = InvitationCard(
            id = 1L,
            imageUrl = "https://example.com/image1.jpg",
            price = 150,
            occasionCategory = OccasionCategory.WEDDING,
            priceRange = PriceRange.RANGE_100_200,
            width = 5.0,
            height = 7.0,
            paperType = PaperType.MATTE,
            paperWeight = 300,
            material = CardMaterial.CARDSTOCK,
            printQuality = PrintQuality.PREMIUM,
            name = "Royal Elegance",
            description = "Beautiful wedding card",
            isCustomizable = true,
            minOrderQuantity = 50,
            numberOfOrders = 100
        )

        val serialized = json.encodeToString(card)
        val deserialized = json.decodeFromString<InvitationCard>(serialized)

        assertEquals(card, deserialized)
    }

    @Test
    fun `serialization round-trip preserves all fields for engagement card`() {
        val card = InvitationCard(
            id = 2L,
            imageUrl = "https://example.com/image2.jpg",
            price = 80,
            occasionCategory = OccasionCategory.ENGAGEMENT,
            priceRange = PriceRange.UNDER_100,
            width = 4.0,
            height = 6.0,
            paperType = PaperType.GLOSSY,
            paperWeight = 250,
            material = CardMaterial.COTTON,
            printQuality = PrintQuality.STANDARD,
            name = "Promise Ring",
            description = null,
            isCustomizable = false,
            minOrderQuantity = 25,
            numberOfOrders = 50
        )

        val serialized = json.encodeToString(card)
        val deserialized = json.decodeFromString<InvitationCard>(serialized)

        assertEquals(card, deserialized)
    }

    @Test
    fun `serialization round-trip preserves all fields for mehndi card`() {
        val card = InvitationCard(
            id = 3L,
            imageUrl = "https://example.com/image3.jpg",
            price = 250,
            occasionCategory = OccasionCategory.MEHNDI,
            priceRange = PriceRange.ABOVE_200,
            width = 5.5,
            height = 8.5,
            paperType = PaperType.TEXTURED,
            paperWeight = 350,
            material = CardMaterial.VELVET,
            printQuality = PrintQuality.LUXURY,
            name = "Henna Night",
            description = "Premium mehndi invitation",
            isCustomizable = true,
            minOrderQuantity = 100,
            numberOfOrders = 200
        )

        val serialized = json.encodeToString(card)
        val deserialized = json.decodeFromString<InvitationCard>(serialized)

        assertEquals(card, deserialized)
    }

    @Test
    fun `serialization round-trip preserves all fields for reception card`() {
        val card = InvitationCard(
            id = 4L,
            imageUrl = "https://example.com/image4.jpg",
            price = 350,
            occasionCategory = OccasionCategory.RECEPTION,
            priceRange = PriceRange.ABOVE_200,
            width = 4.25,
            height = 5.5,
            paperType = PaperType.HANDMADE,
            paperWeight = 280,
            material = CardMaterial.ACRYLIC,
            printQuality = PrintQuality.LUXURY,
            name = "Grand Celebration",
            description = "Elegant reception card",
            isCustomizable = false,
            minOrderQuantity = 10,
            numberOfOrders = 75
        )

        val serialized = json.encodeToString(card)
        val deserialized = json.decodeFromString<InvitationCard>(serialized)

        assertEquals(card, deserialized)
    }

    @Test
    fun `serialization round-trip with wood material`() {
        val card = InvitationCard(
            id = 5L,
            imageUrl = "https://example.com/image5.jpg",
            price = 400,
            occasionCategory = OccasionCategory.WEDDING,
            priceRange = PriceRange.ABOVE_200,
            width = 5.0,
            height = 7.0,
            paperType = PaperType.RECYCLED,
            paperWeight = 320,
            material = CardMaterial.WOOD,
            printQuality = PrintQuality.LUXURY,
            name = "Rustic Charm",
            description = "Eco-friendly wooden invitation",
            isCustomizable = true,
            minOrderQuantity = 25,
            numberOfOrders = 30
        )

        val serialized = json.encodeToString(card)
        val deserialized = json.decodeFromString<InvitationCard>(serialized)

        assertEquals(card, deserialized)
    }

    @Test
    fun `enum display names are correct`() {
        assertEquals("Wedding", OccasionCategory.WEDDING.displayName)
        assertEquals("Engagement", OccasionCategory.ENGAGEMENT.displayName)
        assertEquals("Mehndi", OccasionCategory.MEHNDI.displayName)
        assertEquals("Reception", OccasionCategory.RECEPTION.displayName)

        assertEquals("Under ₹100", PriceRange.UNDER_100.displayName)
        assertEquals("₹100 - ₹200", PriceRange.RANGE_100_200.displayName)
        assertEquals("₹200+", PriceRange.ABOVE_200.displayName)

        assertEquals("Matte", PaperType.MATTE.displayName)
        assertEquals("Glossy", PaperType.GLOSSY.displayName)
        assertEquals("Textured", PaperType.TEXTURED.displayName)
        assertEquals("Handmade", PaperType.HANDMADE.displayName)
        assertEquals("Recycled", PaperType.RECYCLED.displayName)

        assertEquals("Cardstock", CardMaterial.CARDSTOCK.displayName)
        assertEquals("Cotton", CardMaterial.COTTON.displayName)
        assertEquals("Velvet", CardMaterial.VELVET.displayName)
        assertEquals("Acrylic", CardMaterial.ACRYLIC.displayName)
        assertEquals("Wood", CardMaterial.WOOD.displayName)

        assertEquals("Standard", PrintQuality.STANDARD.displayName)
        assertEquals("Premium", PrintQuality.PREMIUM.displayName)
        assertEquals("Luxury", PrintQuality.LUXURY.displayName)
    }
}
