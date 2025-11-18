package com.alfikri.rizky.zenithchain.core.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.alfikri.rizky.zenithchain.database.ZenithChainDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = ZenithChainDatabase.Schema,
            context = context,
            name = "ZenithChainDatabase.db"
        )
    }
}
