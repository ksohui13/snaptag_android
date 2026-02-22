package com.khui13.snaptag.domain.usecase.tag

import com.khui13.snaptag.domain.model.Tag
import com.khui13.snaptag.domain.repository.TagRepository
import com.khui13.snaptag.domain.util.DomainException
import com.khui13.snaptag.domain.util.Result
import javax.inject.Inject

/** 기본 태그 색상 (HEX). */
private const val DEFAULT_TAG_COLOR = "#6200EE"

/**
 * 태그 신규 생성. name이 비어 있으면 에러.
 */
class CreateTagUseCase @Inject constructor(
    private val tagRepository: TagRepository
) {
    suspend operator fun invoke(name: String): Result<Tag> {
        val trimmed = name.trim()
        if (trimmed.isBlank()) {
            return Result.Error(DomainException.DatabaseException("태그 이름을 입력해 주세요"))
        }
        return try {
            val tag = Tag(
                id = 0,
                name = trimmed,
                color = DEFAULT_TAG_COLOR,
                usageCount = 0,
                isFavorite = false,
                createdAt = System.currentTimeMillis()
            )
            val id = tagRepository.insert(tag)
            Result.Success(tag.copy(id = id))
        } catch (e: Exception) {
            Result.Error(DomainException.DatabaseException(e.message ?: "태그 생성 실패"))
        }
    }
}
