package com.snaptag.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 태그 Room Entity.
 *
 * @param name 태그 이름 (UNIQUE, 대소문자 무시)
 * @param color HEX 색상 문자열 (예: "#FF5722")
 * @param usageCount 이 태그가 붙은 스크린샷 수 (DAO에서 직접 UPDATE)
 * @param isFavorite 즐겨찾기 여부 (알림용 최대 3개)
 */
@Entity(
    tableName = "tag",
    indices = [Index(value = ["name"], unique = true)]
)
data class TagEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: String,
    val usageCount: Int = 0,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
