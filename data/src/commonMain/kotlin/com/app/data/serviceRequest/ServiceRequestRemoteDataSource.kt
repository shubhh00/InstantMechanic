package com.app.data.serviceRequest

import io.ktor.client.HttpClient
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

interface ServiceRequestRemoteDataSource {

    /** Throws if the request could not be stored. */
    suspend fun submitRequest(
        requestId: String,
        request: ServiceRequestDto
    )
}

class KtorServiceRequestRemoteDataSource(
    private val httpClient: HttpClient
) : ServiceRequestRemoteDataSource {

    // PUT with our own ID, so retrying an upload can't create a duplicate.
    override suspend fun submitRequest(
        requestId: String,
        request: ServiceRequestDto
    ) {
        httpClient.put("serviceRequests/$requestId.json") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }
}
