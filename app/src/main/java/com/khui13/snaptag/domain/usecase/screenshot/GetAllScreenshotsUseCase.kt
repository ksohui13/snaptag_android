package com.khui13.snaptag.domain.usecase.screenshot

import com.khui13.snaptag.domain.model.Screenshot
import com.khui13.snaptag.domain.repository.ScreenshotRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllScreenshotsUseCase @Inject constructor(
    private val screenshotRepository: ScreenshotRepository
) {
    operator fun invoke(): Flow<List<Screenshot>> = screenshotRepository.getAll()
}
