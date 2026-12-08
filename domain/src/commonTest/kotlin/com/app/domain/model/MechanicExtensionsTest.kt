package com.app.domain.model

import kotlinx.datetime.LocalTime
import kotlin.test.Test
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

    // The next two record how the Android app already behaved before the migration.

    @Test
    fun closingAt2400IsReadAsMidnightSoNeverOpen() {
        val closesAt2400 = mechanic.copy(closeTime = "24:00")

        assertFalse(closesAt2400.isOpenAt(LocalTime(12, 0)))
    }

    @Test
    fun hoursThatCrossMidnightAreNeverOpen() {
        val nightGarage = mechanic.copy(openTime = "20:00", closeTime = "04:00")

        assertFalse(nightGarage.isOpenAt(LocalTime(22, 0)))
        assertFalse(nightGarage.isOpenAt(LocalTime(2, 0)))
    }
}
