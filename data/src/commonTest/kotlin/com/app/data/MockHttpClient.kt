package com.app.data

import com.app.data.api.createHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf

/** The app's real HTTP client, with canned responses instead of a network. */
fun mockHttpClient(
    responseBody: String,
    status: HttpStatusCode = HttpStatusCode.OK,
    onRequest: suspend (HttpRequestData) -> Unit = {}
): HttpClient {
    return createHttpClient(
        MockEngine { request ->
            onRequest(request)
            respond(
                content = responseBody,
                status = status,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    ContentType.Application.Json.toString()
                )
            )
        }
    )
}
