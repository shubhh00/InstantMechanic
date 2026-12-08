package com.app.domain.model

import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MechanicExtensionsTest {

    private val mechanic = Mechanic(
        openTime = "09:00",
        closeTime = "20:00"
    )

    @Test
    fun isClosedJustBeforeOpeningTime() {
        assertFalse(mechanic.isOpenAt(LocalTime(8, 59, 59)))
    }

    @Test
    fun isOpenExactlyAtOpeningTime() {
        assertTrue(mechanic.isOpenAt(LocalTime(9, 0)))
    }

    @Test
    fun isOpenJustBeforeClosingTime() {
        assertTrue(mechanic.isOpenAt(LocalTime(19, 59, 59)))
    }

    @Test
    fun isClosedExactlyAtClosingTime() {
        assertFalse(mechanic.isOpenAt(LocalTime(20, 0)))
    }

    @Test
    fun closingAt2400MeansOpenUntilMidnight() {
        val closesAt2400 = mechanic.copy(closeTime = "24:00")

        assertTrue(closesAt2400.isOpenAt(LocalTime(23, 59, 59)))
        assertFalse(closesAt2400.isOpenAt(LocalTime(0, 0)))
        assertFalse(closesAt2400.isOpenAllDay())
    }

    @Test
    fun hoursCanCrossMidnight() {
        val nightGarage = mechanic.copy(openTime = "20:00", closeTime = "04:00")

        assertFalse(nightGarage.isOpenAt(LocalTime(19, 59)))
        assertTrue(nightGarage.isOpenAt(LocalTime(20, 0)))
        assertTrue(nightGarage.isOpenAt(LocalTime(2, 0)))
        assertFalse(nightGarage.isOpenAt(LocalTime(4, 0)))
    }

    @Test
    fun openAllDayIsAlwaysOpen() {
        listOf("00:00" to "24:00", "00:00" to "00:00", "09:00" to "09:00")
            .forEach { (open, close) ->
                val allDay = mechanic.copy(openTime = open, closeTime = close)

                assertTrue(allDay.isOpenAllDay())
                assertTrue(allDay.isOpenAt(LocalTime(0, 0)))
                assertTrue(allDay.isOpenAt(LocalTime(12, 0)))
            }
    }

    @Test
    fun missingOrInvalidHoursAreUnknownAndNotOpen() {
        listOf("" to "", "09:00" to "", "" to "20:00", "9am" to "8pm", "09:00" to "25:00")
            .forEach { (open, close) ->
                val unclear = mechanic.copy(openTime = open, closeTime = close)

                assertEquals(
                    OpeningStatus.UNKNOWN,
                    unclear.openingStatusAt(LocalTime(12, 0))
                )
                assertFalse(unclear.isOpenAt(LocalTime(12, 0)))
                assertFalse(unclear.isOpenAllDay())
            }
    }
}
