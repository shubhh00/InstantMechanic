package com.app.data.api

import com.app.data.mechanic.MechanicDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class MechanicApi(
    private val httpClient: HttpClient
) {

    suspend fun getMechanics(): Map<String, MechanicDto> {
        return httpClient.get("mechanics.json").body()
    }
}
