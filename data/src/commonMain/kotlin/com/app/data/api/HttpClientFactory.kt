package com.app.data.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

const val FIREBASE_BASE_URL =
    "https://instant-mechanic-3baac-default-rtdb.firebaseio.com/"

private const val NETWORK_TIMEOUT_MILLIS = 10_000L

internal fun createHttpClient(engine: HttpClientEngine): HttpClient {
    return HttpClient(engine) {
        // Throw on error responses, so a rejected request is never treated as sent.
        expectSuccess = true

        defaultRequest {
            url(FIREBASE_BASE_URL)
        }

        // The limits Retrofit used, set here so iOS gets them too.
        install(HttpTimeout) {
            connectTimeoutMillis = NETWORK_TIMEOUT_MILLIS
            socketTimeoutMillis = NETWORK_TIMEOUT_MILLIS
        }

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    // Gson accepted numbers in text fields, such as an unquoted phone number.
                    isLenient = true
                    // Keep writing blank fields, as the Firebase SDK did.
                    encodeDefaults = true
                }
            )
        }
    }
}
