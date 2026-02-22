package com.khui13.snaptag.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.khui13.snaptag.data.local.db.converter.TagListConverter

/**
 * 스크린샷 Room Entity.
 * - capturedAt: 스크린샷 촬영(감지) 시각
 * - createdAt: DB 등록 시각
 * - tags: 최대 3개 (TypeConverter로 JSON 저장)
 */
@Entity(
    tableName = "screenshot",
    indices = [Index(value = ["mediaStoreUri"], unique = true)],
    typeConverters = [TagListConverter::class]
)
data class ScreenshotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mediaStoreUri: String,
    val filePath: String,
    val capturedAt: Long,
    val createdAt: Long,
    val tags: List<String> = emptyList()
)
