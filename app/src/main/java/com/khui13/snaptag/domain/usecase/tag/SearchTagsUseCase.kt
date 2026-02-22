package com.khui13.snaptag.domain.usecase.tag

import com.khui13.snaptag.domain.model.Tag
import com.khui13.snaptag.domain.repository.TagRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchTagsUseCase @Inject constructor(
    private val tagRepository: TagRepository
) {
    operator fun invoke(query: String): Flow<List<Tag>> =
        tagRepository.searchByName(query)
}
