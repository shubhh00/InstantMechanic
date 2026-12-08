package com.app.data.mechanic

import com.app.data.api.MechanicApi

class MechanicRemoteDataSource(
    private val api: MechanicApi
) {

    suspend fun getMechanics(): Map<String, MechanicDto> {
        return api.getMechanics()
    }

    suspend fun getMechanic(id: String): MechanicDto? {
        return api.getMechanics()[id]
    }
}