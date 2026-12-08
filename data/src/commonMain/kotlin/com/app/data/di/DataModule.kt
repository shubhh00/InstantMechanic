package com.app.data.di

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.app.data.IdGenerator
import com.app.data.UuidGenerator
import com.app.data.api.MechanicApi
import com.app.data.api.createHttpClient
import com.app.data.local.InstantMechanicDatabase
import com.app.data.mechanic.MechanicRemoteDataSource
import com.app.data.mechanic.MechanicRepositoryImpl
import com.app.data.serviceRequest.KtorServiceRequestRemoteDataSource
import com.app.data.serviceRequest.ServiceRequestRemoteDataSource
import com.app.data.serviceRequest.ServiceRequestRepositoryImpl
import com.app.domain.repository.MechanicRepository
import com.app.domain.repository.ServiceRequestRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.time.Clock

internal const val DATABASE_NAME = "instant_mechanic.db"

/** Provides the HTTP engine and the database builder. */
expect fun platformDataModule(): Module

val dataModule = module {
    includes(platformDataModule())

    single { createHttpClient(engine = get()) }
    single { MechanicApi(httpClient = get()) }

    single {
        get<RoomDatabase.Builder<InstantMechanicDatabase>>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
    single { get<InstantMechanicDatabase>().mechanicDao() }
    single { get<InstantMechanicDatabase>().serviceRequestDao() }

    single<Clock> { Clock.System }
    single<IdGenerator> { UuidGenerator() }

    single { MechanicRemoteDataSource(api = get()) }
    single<ServiceRequestRemoteDataSource> {
        KtorServiceRequestRemoteDataSource(httpClient = get())
    }

    single<MechanicRepository> {
        MechanicRepositoryImpl(
            remoteDataSource = get(),
            mechanicDao = get()
        )
    }
    single<ServiceRequestRepository> {
        ServiceRequestRepositoryImpl(
            remoteDataSource = get(),
            serviceRequestDao = get(),
            idGenerator = get(),
            clock = get()
        )
    }
}
