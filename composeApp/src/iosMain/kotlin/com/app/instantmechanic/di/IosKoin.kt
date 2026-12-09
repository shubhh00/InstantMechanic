package com.app.instantmechanic.di

import com.app.data.di.dataModule
import com.app.instantmechanic.platform.AnalyticsTracker
import com.app.instantmechanic.platform.CrashReporter
import com.app.instantmechanic.platform.FeatureFlags
import com.app.instantmechanic.platform.IosFeatureFlags
import com.app.instantmechanic.platform.IosSyncScheduler
import com.app.instantmechanic.platform.NoOpAnalyticsTracker
import com.app.instantmechanic.platform.PrintCrashReporter
import com.app.instantmechanic.platform.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

val iosPlatformModule = module {
    single<SyncScheduler> {
        IosSyncScheduler(
            repository = get(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        )
    }
    single<AnalyticsTracker> { NoOpAnalyticsTracker() }
    single<CrashReporter> { PrintCrashReporter() }
    single<FeatureFlags> { IosFeatureFlags() }
}

/** Starts Koin once, however many times iOS creates the view controller. */
fun initKoin() {
    if (KoinPlatform.getKoinOrNull() == null) {
        startKoin {
            modules(dataModule, appModule, iosPlatformModule)
        }
    }
}
