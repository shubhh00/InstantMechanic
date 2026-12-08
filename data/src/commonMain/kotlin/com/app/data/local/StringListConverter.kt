package com.app.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

class StringListConverter {

    @TypeConverter
    fun fromList(services: List<String>): String {
        return Json.encodeToString(services)
    }

    @TypeConverter
    fun toList(json: String): List<String> {
        return Json.decodeFromString<List<String>?>(json).orEmpty()
    }
}
