package com.snaptag.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.snaptag.app.data.local.db.converter.TagListConverter

/**
 * 스크린샷 Room Entity.
 * 원본은 갤러리(MediaStore)에 두고, DB에는 URI + 태그 정보만 저장.
 *
 * @param mediaStoreUri MediaStore content URI (UNIQUE — 중복 감지 방지)
 * @param capturedAt 스크린샷 촬영 시각
 * @param createdAt DB 등록 시각
 * @param tags 태그 이름 목록 (최대 3개, [TagListConverter]로 JSON 저장)
 */
@Entity(
    tableName = "screenshot",
    indices = [Index(value = ["mediaStoreUri"], unique = true)]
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
