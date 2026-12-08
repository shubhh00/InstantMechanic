package com.app.instantmechanic.di

import com.app.instantmechanic.MechanicViewModel
import com.app.instantmechanic.ServiceRequestViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Also needs `dataModule` and a platform module with the services in `platform/`. */
val appModule = module {
    viewModelOf(::MechanicViewModel)
    viewModelOf(::ServiceRequestViewModel)
}
