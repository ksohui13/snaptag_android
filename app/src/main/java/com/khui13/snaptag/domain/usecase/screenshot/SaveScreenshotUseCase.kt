package com.khui13.snaptag.domain.usecase.screenshot

import com.khui13.snaptag.domain.model.Screenshot
import com.khui13.snaptag.domain.repository.ScreenshotRepository
import com.khui13.snaptag.domain.repository.TagRepository
import com.khui13.snaptag.domain.util.DomainException
import com.khui13.snaptag.domain.util.Result
import javax.inject.Inject

/**
 * 스크린샷 저장 (태그 포함). 태그는 최대 3개.
 * 저장 시 각 태그의 usageCount 증가.
 */
class SaveScreenshotUseCase @Inject constructor(
    private val screenshotRepository: ScreenshotRepository,
    private val tagRepository: TagRepository
) {
    suspend operator fun invoke(screenshot: Screenshot): Result<Long> {
        if (screenshot.tags.size > 3) {
            return Result.Error(DomainException.TagLimitExceededException())
        }
        return try {
            val id = screenshotRepository.insert(screenshot)
            screenshot.tags.forEach { tagRepository.incrementUsageCount(it) }
            Result.Success(id)
        } catch (e: Exception) {
            Result.Error(DomainException.DatabaseException(e.message ?: "저장 실패"))
        }
    }
}
