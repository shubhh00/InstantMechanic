package com.app.instantmechanic.di

import com.app.domain.repository.MechanicRepository
import com.app.domain.repository.ServiceRequestRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.koin.core.context.GlobalContext
import javax.inject.Singleton

/** Temporary bridge: hands the Koin-built repositories to Hilt until phase 5 removes Hilt. */
@Module
@InstallIn(SingletonComponent::class)
object MechanicModule {

    @Provides
    @Singleton
    fun provideMechanicRepository(): MechanicRepository =
        GlobalContext.get().get()

    @Provides
    @Singleton
    fun provideServiceRequestRepository(): ServiceRequestRepository =
        GlobalContext.get().get()
}
