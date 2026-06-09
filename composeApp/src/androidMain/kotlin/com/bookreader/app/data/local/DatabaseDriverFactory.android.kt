package com.bookreader.app.data.local

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.bookreader.db.AppDatabase

private lateinit var appContext: Context

fun initDbContext(context: Context) {
    appContext = context.applicationContext
}

actual class DatabaseDriverFactory actual constructor() {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(AppDatabase.Schema, appContext, "bookreader.db")
}
