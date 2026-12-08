package com.app.domain.model

import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

private val openingHoursFormat = LocalTime.Format {
    hour()
    char(':')
    minute()
}

fun Mechanic.isOpenNow(): Boolean {
    val now = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .time

    return isOpenAt(now)
}

fun Mechanic.isOpenAt(now: LocalTime): Boolean {
    val open = parseOpeningHour(openTime)
    val close = parseOpeningHour(closeTime)

    return now >= open && now < close
}

private fun parseOpeningHour(value: String): LocalTime {
    // java.time read "24:00" as midnight, but kotlinx-datetime rejects it.
    if (value == "24:00") return LocalTime(hour = 0, minute = 0)

    return LocalTime.parse(value, openingHoursFormat)
}
