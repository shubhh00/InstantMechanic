package com.app.instantmechanic

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.app.data.di.dataModule
import com.app.instantmechanic.di.androidPlatformModule
import com.app.instantmechanic.di.appModule
import dagger.hilt.android.HiltAndroidApp
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import javax.inject.Inject

@HiltAndroidApp
class InstantMechanicApp :
    Application(),
    Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        // Before super.onCreate(), where Hilt starts injecting: MechanicModule reads from Koin.
        startKoin {
            androidContext(this@InstantMechanicApp)
            modules(dataModule, appModule, androidPlatformModule)
        }
        super.onCreate()
    }
}