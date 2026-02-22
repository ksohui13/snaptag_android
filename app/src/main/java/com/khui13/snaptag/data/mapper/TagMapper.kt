package com.khui13.snaptag.data.mapper

import com.khui13.snaptag.data.local.db.entity.TagEntity
import com.khui13.snaptag.domain.model.Tag

fun TagEntity.toDomain(): Tag = Tag(
    id = id,
    name = name,
    color = color,
    usageCount = usageCount,
    isFavorite = isFavorite,
    createdAt = createdAt
)

fun Tag.toEntity(): TagEntity = TagEntity(
    id = id,
    name = name,
    color = color,
    usageCount = usageCount,
    isFavorite = isFavorite,
    createdAt = createdAt
)
