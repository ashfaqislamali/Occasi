package org.occasi.project.data.local

import org.occasi.project.cache.Favourite
import org.occasi.project.cache.OccasiCache
import org.occasi.project.data.cache.DatabaseDriverFactory
import org.occasi.project.domain.model.ItemType

class FavouritesLocalDataSource(driverFactory: DatabaseDriverFactory) {

    private val database = OccasiCache(driverFactory.createDriver())
    private val queries = database.occasiCacheQueries

    fun isLiked(itemId: Long, itemType: ItemType): Boolean {
        return queries.isLiked(itemId, itemType.name).executeAsOne() > 0
    }

    fun getAllFavourites(): List<Favourite> {
        return queries.selectAll().executeAsList()
    }

    fun getFavouritesByType(itemType: ItemType): List<Favourite> {
        return queries.selectByType(itemType.name).executeAsList()
    }

    fun getUnsynced(): List<Favourite> {
        return queries.selectUnsynced().executeAsList()
    }

    fun insertFavourite(
        itemId: Long,
        itemType: ItemType,
        createdAt: Long,
        synced: Boolean,
        pendingAction: String = "ADD"
    ) {
        queries.insertFavourite(itemId, itemType.name, createdAt, if (synced) 1L else 0L, pendingAction)
    }

    fun deleteFavourite(itemId: Long, itemType: ItemType) {
        queries.deleteFavourite(itemId, itemType.name)
    }

    fun markSynced(itemId: Long, itemType: ItemType) {
        queries.updateSynced(itemId, itemType.name)
    }

    fun clearAll() {
        queries.deleteAllFavourites()
    }
}
