package com.khui13.snaptag.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 태그 Room Entity.
 * - name: UNIQUE, 대소문자 무시 (COLLATE NOCASE)
 * - usageCount: 스크린샷 저장/삭제 시 DAO에서 직접 UPDATE
 */
@Entity(
    tableName = "tag",
    indices = [Index(value = ["name"], unique = true)]
)
data class TagEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(collate = ColumnInfo.NOCASE)
    val name: String,
    val color: String,
    val usageCount: Int = 0,
    val isFavorite: Boolean = false,
    val createdAt: Long
)
