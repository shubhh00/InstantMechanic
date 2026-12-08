package com.app.data.local

import kotlin.test.Test
import kotlin.test.assertEquals

class StringListConverterTest {

    private val converter = StringListConverter()

    @Test
    fun `fromList writes a plain JSON array`() {
        assertEquals(
            """["Battery","Engine Repair"]""",
            converter.fromList(listOf("Battery", "Engine Repair"))
        )
    }

    @Test
    fun `list survives a round trip`() {
        val services = listOf("Brakes & Clutch", "Driver's \"special\"", "टायर")

        assertEquals(
            services,
            converter.toList(converter.fromList(services))
        )
    }

    @Test
    fun `empty list survives a round trip`() {
        assertEquals("[]", converter.fromList(emptyList()))
        assertEquals(emptyList(), converter.toList("[]"))
    }

    @Test
    fun `toList reads rows cached by Gson`() {
        // Gson escaped & and ' as unicode sequences.
        assertEquals(
            listOf("Brakes & Clutch", "Driver's choice"),
            converter.toList(
                """["Brakes \u0026 Clutch","Driver\u0027s choice"]"""
            )
        )
    }
}
