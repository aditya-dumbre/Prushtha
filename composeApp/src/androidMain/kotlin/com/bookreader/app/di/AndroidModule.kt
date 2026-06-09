package com.bookreader.app.di

import org.koin.dsl.module

val androidModule = module {
    // Android-specific bindings go here (e.g., Context-bound services)
    // Platform singletons are initialized directly in MainActivity before Koin starts
}
