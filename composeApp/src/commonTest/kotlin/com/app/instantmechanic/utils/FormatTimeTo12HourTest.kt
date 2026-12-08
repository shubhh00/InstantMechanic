package com.app.instantmechanic.utils

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatTimeTo12HourTest {

    @Test
    fun `times are shown in 12 hour format`() {
        assertEquals("12:00 AM", formatTimeTo12Hour("00:00"))
        assertEquals("9:05 AM", formatTimeTo12Hour("09:05"))
        assertEquals("12:00 PM", formatTimeTo12Hour("12:00"))
        assertEquals("8:30 PM", formatTimeTo12Hour("20:30"))
        assertEquals("12:00 AM", formatTimeTo12Hour("24:00"))
    }

    @Test
    fun `text that isn't a time is returned unchanged`() {
        assertEquals("", formatTimeTo12Hour(""))
        assertEquals("9am", formatTimeTo12Hour("9am"))
    }
}
