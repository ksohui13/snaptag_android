package com.khui13.snaptag.domain.usecase.screenshot

import com.khui13.snaptag.domain.model.Screenshot
import com.khui13.snaptag.domain.repository.ScreenshotRepository
import com.khui13.snaptag.domain.util.DomainException
import com.khui13.snaptag.domain.util.Result
import javax.inject.Inject

/**
 * 미분류 스크린샷 저장 (태그 없이).
 */
class SaveUnclassifiedScreenshotUseCase @Inject constructor(
    private val screenshotRepository: ScreenshotRepository
) {
    suspend operator fun invoke(screenshot: Screenshot): Result<Long> {
        val untagged = screenshot.copy(tags = emptyList())
        return try {
            val id = screenshotRepository.insert(untagged)
            Result.Success(id)
        } catch (e: Exception) {
            Result.Error(DomainException.DatabaseException(e.message ?: "저장 실패"))
        }
    }
}
