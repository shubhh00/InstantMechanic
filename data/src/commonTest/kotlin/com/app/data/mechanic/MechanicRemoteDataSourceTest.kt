package com.app.data.mechanic

import com.app.data.api.MechanicApi
import com.app.data.mockHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class MechanicRemoteDataSourceTest {

    @Test
    fun `getMechanics requests the mechanics node and parses it`() = runTest {
        var request: HttpRequestData? = null
        val dataSource = createDataSource(
            mockHttpClient(MECHANICS_JSON) { request = it }
        )

        val mechanics = dataSource.getMechanics()

        assertEquals(HttpMethod.Get, request?.method)
        assertEquals(
            "https://instant-mechanic-3baac-default-rtdb.firebaseio.com/mechanics.json",
            request?.url.toString()
        )
        assertEquals(setOf("m_01", "m_02"), mechanics.keys)
        assertEquals(
            MechanicDto(
                name = "Sharma Auto Works",
                rating = 4.6,
                reviewCount = 128,
                distanceKm = 2.0,
                locality = "Indirapuram, Ghaziabad",
                address = "Shop 14",
                phone = "+919876543210",
                openTime = "09:00",
                closeTime = "20:00",
                services = listOf("Battery", "Engine Repair")
            ),
            mechanics["m_01"]
        )
    }

    @Test
    fun `partial records keep missing fields null and accept a numeric phone`() = runTest {
        val mechanic = createDataSource(mockHttpClient(MECHANICS_JSON))
            .getMechanic("m_02")

        assertEquals("Partial Garage", mechanic?.name)
        assertEquals("9876543210", mechanic?.phone)
        assertNull(mechanic?.rating)
        assertNull(mechanic?.services)
    }

    @Test
    fun `getMechanics throws when Firebase denies access`() = runTest {
        val dataSource = createDataSource(
            mockHttpClient(
                responseBody = """{"error":"Permission denied"}""",
                status = HttpStatusCode.Unauthorized
            )
        )

        assertFailsWith<ClientRequestException> {
            dataSource.getMechanics()
        }
    }

    @Test
    fun `getMechanics throws when the node is empty`() = runTest {
        // Firebase answers "null" for a missing node. Failing here keeps the cached list.
        assertFailsWith<Exception> {
            createDataSource(mockHttpClient("null")).getMechanics()
        }
    }

    private fun createDataSource(httpClient: HttpClient) =
        MechanicRemoteDataSource(MechanicApi(httpClient))

    private companion object {
        // distanceKm has no decimals because Firebase drops them from whole numbers.
        val MECHANICS_JSON = """
            {
              "m_01": {
                "name": "Sharma Auto Works",
                "rating": 4.6,
                "reviewCount": 128,
                "distanceKm": 2,
                "locality": "Indirapuram, Ghaziabad",
                "address": "Shop 14",
                "phone": "+919876543210",
                "openTime": "09:00",
                "closeTime": "20:00",
                "services": ["Battery", "Engine Repair"],
                "unknownField": true
              },
              "m_02": {
                "name": "Partial Garage",
                "phone": 9876543210
              }
            }
        """.trimIndent()
    }
}
