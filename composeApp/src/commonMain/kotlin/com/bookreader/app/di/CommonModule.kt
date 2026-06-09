package com.bookreader.app.di

import com.bookreader.app.data.local.DatabaseDriverFactory
import com.bookreader.app.data.remote.*
import com.bookreader.app.data.repo.AuthRepository
import com.bookreader.app.data.repo.BookRepository
import com.bookreader.app.data.repo.SyncRepository
import com.bookreader.app.platform.TokenStore
import com.bookreader.app.ui.viewmodel.AuthViewModel
import com.bookreader.app.ui.viewmodel.BookViewModel
import com.bookreader.app.ui.viewmodel.ReaderViewModel
import com.bookreader.db.AppDatabase
import org.koin.dsl.module

val commonModule = module {
    single { TokenStore() }
    single { DatabaseDriverFactory() }
    single { AppDatabase(get<DatabaseDriverFactory>().createDriver()) }

    single { createKtorClient(get<TokenStore>(), getProperty("baseUrl")) }
    single { AuthApi(get()) }
    single { BookApi(get()) }
    single { SyncApi(get()) }

    single { AuthRepository(get(), get(), get()) }
    single { BookRepository(get(), get(), get()) }
    single { SyncRepository(get(), get()) }

    factory { AuthViewModel(get()) }
    factory { BookViewModel(get(), get()) }
    factory { params -> ReaderViewModel(params.get(), get(), get()) }
}
