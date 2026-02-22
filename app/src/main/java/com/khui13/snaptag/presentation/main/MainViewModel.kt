package com.khui13.snaptag.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khui13.snaptag.domain.model.Screenshot
import com.khui13.snaptag.domain.usecase.screenshot.GetAllScreenshotsUseCase
import com.khui13.snaptag.domain.usecase.screenshot.GetScreenshotsByTagUseCase
import com.khui13.snaptag.domain.usecase.screenshot.GetUntaggedScreenshotsUseCase
import com.khui13.snaptag.domain.usecase.tag.GetAllTagsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val UNTAGGED_LABEL = "미분류"

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getAllScreenshotsUseCase: GetAllScreenshotsUseCase,
    private val getScreenshotsByTagUseCase: GetScreenshotsByTagUseCase,
    private val getUntaggedScreenshotsUseCase: GetUntaggedScreenshotsUseCase,
    private val getAllTagsUseCase: GetAllTagsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState = _uiState.asStateFlow()

    private val _errorMessage = MutableSharedFlow<String>()
    val errorMessage = _errorMessage.asSharedFlow()

    init {
        loadTagFolders()
        observeScreenshotsBySelection()
    }

    fun onEvent(event: MainUiEvent) {
        when (event) {
            is MainUiEvent.SelectTag -> _uiState.update { it.copy(selectedTag = event.tagName) }
            is MainUiEvent.OpenFolder -> _uiState.update { it.copy(selectedTag = event.tagName) }
        }
    }

    private fun loadTagFolders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            combine(
                getAllScreenshotsUseCase(),
                getAllTagsUseCase()
            ) { screenshots, tags ->
                val untaggedCount = screenshots.count { it.tags.isEmpty() }
                val folderList = buildList {
                    add(TagFolder(UNTAGGED_LABEL, untaggedCount))
                    tags.forEach { tag ->
                        val count = screenshots.count { tag.name in it.tags }
                        if (count > 0) add(TagFolder(tag.name, count))
                    }
                }
                _uiState.update {
                    it.copy(
                        tagFolders = folderList,
                        isLoading = false
                    )
                }
            }.collect { }
        }
    }

    private fun observeScreenshotsBySelection() {
        viewModelScope.launch {
            _uiState
                .map { it.selectedTag }
                .flatMapLatest { selectedTag ->
                    when (selectedTag) {
                        null -> getAllScreenshotsUseCase()
                        UNTAGGED_LABEL -> getUntaggedScreenshotsUseCase()
                        else -> getScreenshotsByTagUseCase(selectedTag)
                    }
                }
                .collect { list ->
                    _uiState.update { it.copy(screenshots = list) }
                }
        }
    }
}
