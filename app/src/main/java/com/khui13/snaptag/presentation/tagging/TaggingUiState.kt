package com.khui13.snaptag.presentation.tagging

import com.khui13.snaptag.domain.model.Screenshot
import com.khui13.snaptag.domain.model.Tag

data class TaggingUiState(
    val screenshot: Screenshot? = null,
    val selectedTags: List<Tag> = emptyList(),
    val availableTags: List<Tag> = emptyList(),
    val inputText: String = "",
    val recentTags: List<Tag> = emptyList(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)

sealed class TaggingUiEvent {
    data class UpdateInput(val text: String) : TaggingUiEvent()
    data class SelectTag(val tag: Tag) : TaggingUiEvent()
    data class RemoveTag(val tag: Tag) : TaggingUiEvent()
    data class CreateNewTag(val name: String) : TaggingUiEvent()
    data object SaveWithTags : TaggingUiEvent()
    data object SaveAsUntagged : TaggingUiEvent()
}
