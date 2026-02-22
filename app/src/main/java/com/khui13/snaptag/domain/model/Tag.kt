package com.khui13.snaptag.domain.model

/**
 * 태그 도메인 모델.
 * UI/비즈니스 로직용 (Room Entity와 분리).
 */
data class Tag(
    val id: Long,
    val name: String,
    val color: String,
    val usageCount: Int,
    val isFavorite: Boolean,
    val createdAt: Long
)
