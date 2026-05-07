package org.occasi.project.data.cache

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import org.occasi.project.cache.OccasiCache

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(OccasiCache.Schema, "occasi_cache.db")
}
