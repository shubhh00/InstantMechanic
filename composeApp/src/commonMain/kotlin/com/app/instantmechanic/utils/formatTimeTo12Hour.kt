package com.app.instantmechanic.utils

import kotlinx.datetime.LocalTime
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char

private val inputFormat = LocalTime.Format {
    hour()
    char(':')
    minute()
}

private val outputFormat = LocalTime.Format {
    amPmHour(Padding.NONE)
    char(':')
    minute()
    char(' ')
    amPmMarker(am = "AM", pm = "PM")
}

/** Turns "20:30" into "8:30 PM". Returns [time] unchanged if it isn't a valid time. */
fun formatTimeTo12Hour(time: String): String {
    // java.time read "24:00" as midnight, but kotlinx-datetime rejects it.
    val parsed = if (time == "24:00") {
        LocalTime(hour = 0, minute = 0)
    } else {
        inputFormat.parseOrNull(time) ?: return time
    }

    return outputFormat.format(parsed)
}
