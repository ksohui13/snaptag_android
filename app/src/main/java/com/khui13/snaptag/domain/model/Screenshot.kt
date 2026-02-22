package com.khui13.snaptag.domain.model

/**
 * 스크린샷 도메인 모델.
 * UI/비즈니스 로직용 (Room Entity와 분리).
 */
data class Screenshot(
    val id: Long,
    val mediaStoreUri: String,
    val filePath: String,
    val capturedAt: Long,
    val createdAt: Long,
    val tags: List<String>
)
