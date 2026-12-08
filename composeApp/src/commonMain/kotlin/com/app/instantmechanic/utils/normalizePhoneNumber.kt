package com.app.instantmechanic.utils

private const val PHONE_NUMBER_LENGTH = 10
private val PREFIXES = listOf("+91", "0091", "91", "0")

/**
 * Returns the 10-digit Indian phone number in [input], without a country code or leading zero,
 * or null if it isn't one.
 */
fun normalizePhoneNumber(input: String): String? {
    val candidates = listOf(input) + PREFIXES
        .filter(input::startsWith)
        .map(input::removePrefix)

    return candidates.firstOrNull { number ->
        number.length == PHONE_NUMBER_LENGTH && number.all(Char::isDigit)
    }
}
