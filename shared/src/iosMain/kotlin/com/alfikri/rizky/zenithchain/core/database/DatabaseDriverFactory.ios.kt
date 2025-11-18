package com.alfikri.rizky.zenithchain.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.alfikri.rizky.zenithchain.database.ZenithChainDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(
            schema = ZenithChainDatabase.Schema,
            name = "ZenithChainDatabase.db"
        )
    }
}
