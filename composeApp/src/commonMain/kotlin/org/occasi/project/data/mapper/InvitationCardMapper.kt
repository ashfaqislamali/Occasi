package org.occasi.project.data.mapper

import org.occasi.project.common.parseTags
import org.occasi.project.data.remote.dto.InvitationCardDto
import org.occasi.project.domain.model.*

/**
 * Extension function to convert InvitationCardDto to InvitationCard domain model.
 */
fun InvitationCardDto.toDomain(): InvitationCard = InvitationCard(
    id = id,
    name = name,
    description = description,
    imageUrl = imageUrl,
    price = price,
    finish = Finish.valueOf(finish),
    printType = PrintType.valueOf(printType),
    availableSizes = size.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    material = CardMaterial.valueOf(material),
    paperWeight = paperWeight,
    minOrderQuantity = minOrderQuantity,
    tags = tags.parseTags(),
    numberOfOrders = numberOfOrders,
    averageRating = averageRating,
    reviewCount = reviewCount
)

/**
 * Extension function to convert a list of InvitationCardDto to a list of InvitationCard domain models.
 */
fun List<InvitationCardDto>.toDomain(): List<InvitationCard> = map { it.toDomain() }
