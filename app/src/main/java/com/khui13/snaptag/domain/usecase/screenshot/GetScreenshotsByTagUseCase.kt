package com.khui13.snaptag.domain.usecase.screenshot

import com.khui13.snaptag.domain.model.Screenshot
import com.khui13.snaptag.domain.repository.ScreenshotRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetScreenshotsByTagUseCase @Inject constructor(
    private val screenshotRepository: ScreenshotRepository
) {
    operator fun invoke(tag: String): Flow<List<Screenshot>> =
        screenshotRepository.getByTag(tag)
}
