package com.app.instantmechanic

import android.app.Application
import androidx.work.Configuration
import com.app.data.di.dataModule
import com.app.instantmechanic.di.androidPlatformModule
import com.app.instantmechanic.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.core.context.startKoin

class InstantMechanicApp :
    Application(),
    Configuration.Provider {

    // WorkManager's default initializer is removed in the manifest, so it starts here.
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(KoinWorkerFactory())
            .build()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@InstantMechanicApp)
            modules(dataModule, appModule, androidPlatformModule)
        }
    }
}
