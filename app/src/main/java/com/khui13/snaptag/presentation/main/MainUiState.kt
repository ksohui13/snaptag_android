package com.khui13.snaptag.presentation.main

import com.khui13.snaptag.domain.model.Screenshot

/**
 * 태그별 폴더 (태그명 + 사진 수).
 */
data class TagFolder(
    val tagName: String,
    val count: Int
)

data class MainUiState(
    val tagFolders: List<TagFolder> = emptyList(),
    val selectedTag: String? = null,
    val screenshots: List<Screenshot> = emptyList(),
    val isLoading: Boolean = false
)

sealed class MainUiEvent {
    data class SelectTag(val tagName: String?) : MainUiEvent()
    data class OpenFolder(val tagName: String) : MainUiEvent()
}
