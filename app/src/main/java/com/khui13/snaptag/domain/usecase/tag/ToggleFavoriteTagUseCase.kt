package com.khui13.snaptag.domain.usecase.tag

import com.khui13.snaptag.domain.model.Tag
import com.khui13.snaptag.domain.repository.TagRepository
import javax.inject.Inject

class ToggleFavoriteTagUseCase @Inject constructor(
    private val tagRepository: TagRepository
) {
    suspend operator fun invoke(tag: Tag) {
        tagRepository.update(tag.copy(isFavorite = !tag.isFavorite))
    }
}
