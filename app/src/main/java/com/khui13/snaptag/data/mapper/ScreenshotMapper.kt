package com.khui13.snaptag.data.mapper

import com.khui13.snaptag.data.local.db.entity.ScreenshotEntity
import com.khui13.snaptag.domain.model.Screenshot

fun ScreenshotEntity.toDomain(): Screenshot = Screenshot(
    id = id,
    mediaStoreUri = mediaStoreUri,
    filePath = filePath,
    capturedAt = capturedAt,
    createdAt = createdAt,
    tags = tags
)

fun Screenshot.toEntity(): ScreenshotEntity = ScreenshotEntity(
    id = id,
    mediaStoreUri = mediaStoreUri,
    filePath = filePath,
    capturedAt = capturedAt,
    createdAt = createdAt,
    tags = tags
)
