package com.bookreader.app

import android.app.Application
import com.bookreader.app.data.local.initDbContext
import com.bookreader.app.di.androidModule
import com.bookreader.app.di.commonModule
import com.bookreader.app.platform.initAndroidContext
import com.bookreader.app.platform.initAndroidPathContext
import com.bookreader.app.platform.initTokenStoreContext
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BookReaderApp : Application() {

    companion object {
        private const val BASE_URL = "http://192.168.5.234:8080" // Laptop's local IP for physical device
    }

    override fun onCreate() {
        super.onCreate()

        // Initialize platform contexts
        initAndroidContext(this)
        initAndroidPathContext(this)
        initTokenStoreContext(this)
        initDbContext(this)

        startKoin {
            androidContext(this@BookReaderApp)
            properties(
                mapOf(
                    "baseUrl" to BASE_URL
                )
            )
            modules(
                androidModule,
                commonModule
            )
        }
    }
}
