package com.app.data.di

import android.content.Context
import androidx.room.Room
import com.app.data.local.InstantMechanicDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.module.Module
import org.koin.dsl.module

/** Needs a [Context] in Koin, which `androidContext()` provides. */
actual fun platformDataModule(): Module = module {
    single<HttpClientEngine> { OkHttp.create() }

    factory {
        Room.databaseBuilder<InstantMechanicDatabase>(
            context = get<Context>(),
            name = DATABASE_NAME
        )
    }
}
