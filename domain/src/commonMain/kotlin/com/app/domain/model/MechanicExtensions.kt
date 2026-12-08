package com.app.domain.model

import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

enum class OpeningStatus {
    OPEN,
    CLOSED,

    /** The opening hours are missing or can't be read. */
    UNKNOWN
}

private val openingHoursFormat = LocalTime.Format {
    hour()
    char(':')
    minute()
}

fun Mechanic.isOpenNow(): Boolean = openingStatusNow() == OpeningStatus.OPEN

fun Mechanic.isOpenAt(now: LocalTime): Boolean =
    openingStatusAt(now) == OpeningStatus.OPEN

fun Mechanic.openingStatusNow(): OpeningStatus {
    val now = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .time

    return openingStatusAt(now)
}

fun Mechanic.openingStatusAt(now: LocalTime): OpeningStatus {
    val open = parseOpeningHour(openTime) ?: return OpeningStatus.UNKNOWN
    val close = parseOpeningHour(closeTime) ?: return OpeningStatus.UNKNOWN

    val isOpen = when {
        open == close -> true
        open < close -> now >= open && now < close
        // The hours cross midnight.
        else -> now >= open || now < close
    }

    return if (isOpen) OpeningStatus.OPEN else OpeningStatus.CLOSED
}

/** True for hours such as 00:00 to 24:00, where opening and closing are the same time of day. */
fun Mechanic.isOpenAllDay(): Boolean {
    val open = parseOpeningHour(openTime) ?: return false

    return open == parseOpeningHour(closeTime)
}

private fun parseOpeningHour(value: String): LocalTime? {
    // The end of the day, which kotlinx-datetime rejects.
    if (value == "24:00") return LocalTime(hour = 0, minute = 0)

    return openingHoursFormat.parseOrNull(value)
}
