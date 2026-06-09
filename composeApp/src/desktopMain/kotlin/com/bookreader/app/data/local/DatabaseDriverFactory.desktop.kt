package com.bookreader.app.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.bookreader.db.AppDatabase
import java.io.File

actual class DatabaseDriverFactory actual constructor() {
    actual fun createDriver(): SqlDriver {
        val dbDir = File(System.getProperty("user.home"), ".bookreader")
        dbDir.mkdirs()
        val dbFile = File(dbDir, "bookreader.db")
        val databaseExists = dbFile.exists() && dbFile.length() > 0
        val driver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
        if (!databaseExists) {
            AppDatabase.Schema.create(driver)
        }
        return driver
    }
}
