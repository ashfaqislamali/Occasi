package org.occasi.project.common

import org.occasi.project.presentation.components.SortOption

/**
 * Parses a comma-separated tag string into a list of distinct title-case tags.
 * Splits by comma, trims whitespace, capitalizes first letter, filters empty strings,
 * and returns distinct tags preserving first-occurrence order.
 */
fun String.parseTags(): List<String> {
    if (this.isBlank()) return emptyList()

    return this.split(",")
        .map { it.trim().lowercase().replaceFirstChar { c -> c.uppercaseChar() } }
        .filter { it.isNotEmpty() }
        .distinct()
}

/**
 * Filters a list of items based on selected tag and search query.
 * Used by both HennaDesignsViewModel and InvitationCardsViewModel.
 *
 * When selectedTag is "ALL" and searchQuery is empty, returns all items unchanged.
 * Search matches against item name OR any tag (case-insensitive).
 * Result is always a subset of allItems with preserved relative order.
 */
fun <T> filterItems(
    allItems: List<T>,
    selectedTag: String,
    searchQuery: String,
    getItemTags: (T) -> List<String>,
    getItemName: (T) -> String
): List<T> {
    val tagFiltered = if (selectedTag == "ALL") {
        allItems
    } else {
        allItems.filter { item ->
            selectedTag in getItemTags(item)
        }
    }

    val result = if (searchQuery.isBlank()) {
        tagFiltered
    } else {
        val normalizedQuery = searchQuery.trim().lowercase()
        tagFiltered.filter { item ->
            getItemName(item).lowercase().contains(normalizedQuery) ||
                getItemTags(item).any { tag -> tag.lowercase().contains(normalizedQuery) }
        }
    }

    return result
}

/**
 * Sorts a list of items based on the selected sort option.
 * DEFAULT preserves original order.
 */
fun <T> sortItems(
    items: List<T>,
    sortOption: SortOption,
    getPrice: (T) -> Int,
    getPopularity: (T) -> Int
): List<T> {
    return when (sortOption) {
        SortOption.DEFAULT -> items
        SortOption.POPULARITY -> items.sortedByDescending { getPopularity(it) }
        SortOption.PRICE_LOW_TO_HIGH -> items.sortedBy { getPrice(it) }
        SortOption.PRICE_HIGH_TO_LOW -> items.sortedByDescending { getPrice(it) }
    }
}
