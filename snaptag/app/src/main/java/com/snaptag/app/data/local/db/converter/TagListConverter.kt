package com.snaptag.app.data.local.db.converter

import androidx.room.TypeConverter
import org.json.JSONArray

/**
 * Room TypeConverter: List<String> (태그 이름 목록, 최대 3개) ↔ JSON 문자열.
 * Android SDK의 org.json 사용으로 별도 의존성 없음.
 */
class TagListConverter {

    @TypeConverter
    fun fromString(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(value)
            List(arr.length()) { i -> arr.getString(i) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun toString(list: List<String>?): String {
        if (list.isNullOrEmpty()) return "[]"
        return JSONArray(list).toString()
    }
}
