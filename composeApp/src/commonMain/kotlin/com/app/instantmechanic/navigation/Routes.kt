package com.app.instantmechanic.navigation

import kotlinx.serialization.Serializable

@Serializable
data object Splash

@Serializable
data object Home

@Serializable
data class Details(val mechanicId: String)

@Serializable
data class Request(val mechanicId: String)

@Serializable
data object VideoConsultation
