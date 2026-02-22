package com.khui13.snaptag.data.local.db.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * List<String> ↔ JSON TypeConverter.
 * 스크린샷 태그 목록(최대 3개)을 DB에 저장하기 위한 변환기.
 */
class TagListConverter {

    private val gson = Gson()
    private val type = object : TypeToken<List<String>>() {}.type

    @TypeConverter
    fun fromString(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun toString(list: List<String>?): String {
        if (list.isNullOrEmpty()) return "[]"
        return gson.toJson(list)
    }
}
