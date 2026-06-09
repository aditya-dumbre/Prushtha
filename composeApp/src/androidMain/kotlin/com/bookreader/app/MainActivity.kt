//package com.bookreader.app
//
//import android.Manifest
//import android.content.pm.PackageManager
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.enableEdgeToEdge
//import androidx.core.app.ActivityCompat
//import androidx.core.content.ContextCompat
//import com.bookreader.app.data.local.initDbContext
//import com.bookreader.app.di.androidModule
//import com.bookreader.app.platform.initAndroidContext
//import com.bookreader.app.platform.initAndroidPathContext
//import com.bookreader.app.platform.initTokenStoreContext
//import org.koin.android.ext.koin.androidContext
//import org.koin.core.context.startKoin
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//
//        checkAndRequestPermissions()
//
//        // Initialize platform singletons
//        initAndroidContext(this)
//        initAndroidPathContext(this)
//        initTokenStoreContext(this)
//        initDbContext(this)
//
//        startKoin {
//            androidContext(this@MainActivity)
//            properties(mapOf("baseUrl" to "http://192.168.5.234:8080"))
//            modules(androidModule, com.bookreader.app.di.commonModule)
//        }
//
//        setContent {
//            App()
//        }
//    }
//
//    private fun checkAndRequestPermissions() {
//        val permissions = mutableListOf<String>()
//        if (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.S_V2) {
//            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
//            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
//        }
//
//        val missingPermissions = permissions.filter {
//            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
//        }
//
//        if (missingPermissions.isNotEmpty()) {
//            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), 101)
//        }
//    }
//}


package com.bookreader.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bookreader.app.data.local.initDbContext
import com.bookreader.app.di.androidModule
import com.bookreader.app.platform.initAndroidContext
import com.bookreader.app.platform.initAndroidPathContext
import com.bookreader.app.platform.initTokenStoreContext
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        checkAndRequestPermissions()

        setContent {
            App()
        }
    }

    private fun checkAndRequestPermissions() {

        val permissions = mutableListOf<String>()

        // Android 12 and below
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)

            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        val missingPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(
                this,
                it
            ) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                missingPermissions.toTypedArray(),
                101
            )
        }
    }
}