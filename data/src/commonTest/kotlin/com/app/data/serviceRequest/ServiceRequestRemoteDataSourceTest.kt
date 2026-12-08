package com.app.data.serviceRequest

import com.app.data.mockHttpClient
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ServiceRequestRemoteDataSourceTest {

    private val request = ServiceRequestDto(
        mechanicId = "m_01",
        customerName = "Shubh",
        phoneNumber = "9876543210",
        vehicleNumber = "UP16AB1234",
        selectedService = "Battery",
        problemDescription = ""
    )

    @Test
    fun `submitRequest puts every field under the request id`() = runTest {
        var sent: HttpRequestData? = null
        var body = ""
        val dataSource = KtorServiceRequestRemoteDataSource(
            mockHttpClient("{}") {
                sent = it
                body = it.body.toByteArray().decodeToString()
            }
        )

        dataSource.submitRequest("request-123", request)

        assertEquals(HttpMethod.Put, sent?.method)
        assertEquals(
            "https://instant-mechanic-3baac-default-rtdb.firebaseio.com/serviceRequests/request-123.json",
            sent?.url.toString()
        )
        assertEquals(
            ContentType.Application.Json,
            sent?.body?.contentType?.withoutParameters()
        )
        // The blank description must be sent too, as the Firebase SDK did.
        assertEquals(
            Json.parseToJsonElement(
                """
                {
                  "mechanicId": "m_01",
                  "customerName": "Shubh",
                  "phoneNumber": "9876543210",
                  "vehicleNumber": "UP16AB1234",
                  "selectedService": "Battery",
                  "problemDescription": ""
                }
                """
            ),
            Json.parseToJsonElement(body)
        )
    }

    @Test
    fun `submitRequest throws when Firebase denies access`() = runTest {
        val dataSource = KtorServiceRequestRemoteDataSource(
            mockHttpClient(
                responseBody = """{"error":"Permission denied"}""",
                status = HttpStatusCode.Unauthorized
            )
        )

        assertFailsWith<ClientRequestException> {
            dataSource.submitRequest("request-123", request)
        }
    }

    @Test
    fun `submitRequest throws on a server error`() = runTest {
        val dataSource = KtorServiceRequestRemoteDataSource(
            mockHttpClient("{}", HttpStatusCode.ServiceUnavailable)
        )

        assertFailsWith<ServerResponseException> {
            dataSource.submitRequest("request-123", request)
        }
    }
}
