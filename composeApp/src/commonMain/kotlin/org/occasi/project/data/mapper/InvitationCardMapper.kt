package org.occasi.project.data.mapper

import org.occasi.project.common.parseTags
import org.occasi.project.data.remote.dto.InvitationCardDto
import org.occasi.project.domain.model.*

/**
 * Extension function to convert InvitationCardDto to InvitationCard domain model.
 */
fun InvitationCardDto.toDomain(): InvitationCard = InvitationCard(
    id = id,
    imageUrl = imageUrl,
    price = price,
    occasionCategory = OccasionCategory.valueOf(occasionCategory),
    priceRange = PriceRange.valueOf(priceRange),
    width = width,
    height = height,
    paperType = PaperType.valueOf(paperType),
    paperWeight = paperWeight,
    material = CardMaterial.valueOf(material),
    printQuality = PrintQuality.valueOf(printQuality),
    tags = tags.parseTags(),
    name = name,
    description = description,
    isCustomizable = isCustomizable,
    minOrderQuantity = minOrderQuantity,
    numberOfOrders = numberOfOrders
)

/**
 * Extension function to convert a list of InvitationCardDto to a list of InvitationCard domain models.
 */
fun List<InvitationCardDto>.toDomain(): List<InvitationCard> = map { it.toDomain() }
