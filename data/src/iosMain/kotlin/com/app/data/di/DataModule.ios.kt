package com.app.data.di

import androidx.room.Room
import com.app.data.local.InstantMechanicDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSHomeDirectory

actual fun platformDataModule(): Module = module {
    single<HttpClientEngine> { Darwin.create() }

    factory {
        Room.databaseBuilder<InstantMechanicDatabase>(
            name = "${NSHomeDirectory()}/Documents/$DATABASE_NAME"
        )
    }
}
