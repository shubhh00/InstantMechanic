package com.app.instantmechanic.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NormalizePhoneNumberTest {

    @Test
    fun `country codes and leading zeros are removed`() {
        listOf(
            "9876543210",
            "+919876543210",
            "919876543210",
            "00919876543210",
            "09876543210"
        ).forEach { input ->
            assertEquals("9876543210", normalizePhoneNumber(input), input)
        }
    }

    @Test
    fun `a ten digit number starting with 91 is kept whole`() {
        assertEquals("9123456789", normalizePhoneNumber("9123456789"))
    }

    @Test
    fun `other numbers are rejected`() {
        listOf(
            "",
            "987654321",
            "98765432101",
            "+9876543210",
            "+19876543210",
            "98765+43210",
            "+91987654321"
        ).forEach { input ->
            assertNull(normalizePhoneNumber(input), input)
        }
    }
}
