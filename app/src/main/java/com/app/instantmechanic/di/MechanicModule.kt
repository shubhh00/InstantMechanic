package com.app.instantmechanic.di

import com.app.domain.repository.ServiceRequestRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.koin.core.context.GlobalContext
import javax.inject.Singleton

/** Temporary bridge: gives the Hilt sync worker the Koin-built repository until phase 5. */
@Module
@InstallIn(SingletonComponent::class)
object MechanicModule {

    @Provides
    @Singleton
    fun provideServiceRequestRepository(): ServiceRequestRepository =
        GlobalContext.get().get()
}
