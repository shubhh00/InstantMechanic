package com.app.instantmechanic.di

import com.app.instantmechanic.platform.AnalyticsTracker
import com.app.instantmechanic.platform.CrashReporter
import com.app.instantmechanic.platform.CrashlyticsReporter
import com.app.instantmechanic.platform.FeatureFlags
import com.app.instantmechanic.platform.FirebaseAnalyticsTracker
import com.app.instantmechanic.platform.RemoteConfigFeatureFlags
import com.app.instantmechanic.platform.SyncScheduler
import com.app.instantmechanic.video.AgoraVideoClient
import com.app.instantmechanic.video.VideoCallClient
import com.app.instantmechanic.video.VideoCallViewModel
import com.app.instantmechanic.worker.ServiceRequestSyncScheduler
import com.app.instantmechanic.worker.ServiceRequestSyncWorker
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.worker
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val androidPlatformModule = module {
    single<SyncScheduler> { ServiceRequestSyncScheduler(androidContext()) }
    single<AnalyticsTracker> {
        FirebaseAnalyticsTracker(FirebaseAnalytics.getInstance(androidContext()))
    }
    single<CrashReporter> { CrashlyticsReporter(FirebaseCrashlytics.getInstance()) }
    single<FeatureFlags> { RemoteConfigFeatureFlags(FirebaseRemoteConfig.getInstance()) }

    worker { ServiceRequestSyncWorker(androidContext(), get(), repository = get()) }

    single<VideoCallClient> { AgoraVideoClient(androidContext()) }
    viewModel { VideoCallViewModel(get()) }
}
