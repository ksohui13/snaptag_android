package com.khui13.snaptag.presentation.tagging

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack as ArrowBackIcon
import androidx.compose.material3.IconButton
import coil.compose.AsyncImage
import com.khui13.snaptag.presentation.tagging.component.TagChip
import com.khui13.snaptag.presentation.tagging.component.TagChipSelectable
import com.khui13.snaptag.presentation.tagging.component.TagInputField
import kotlinx.coroutines.flow.collectLatest

private const val MAX_TAGS = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaggingScreen(
    navController: androidx.navigation.NavController,
    screenshotUri: String?,
    viewModel: TaggingViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.errorMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) navController.popBackStack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("태그 입력") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        androidx.compose.material3.Icon(
                            imageVector = ArrowBackIcon,
                            contentDescription = "뒤로"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            uiState.screenshot?.mediaStoreUri?.let { uri ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    AsyncImage(
                        model = Uri.parse(uri),
                        contentDescription = "스크린샷",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Text(
                "선택된 태그 (최대 $MAX_TAGS개)",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.selectedTags) { tag ->
                    TagChip(
                        tag = tag,
                        onRemove = { viewModel.onEvent(TaggingUiEvent.RemoveTag(tag)) }
                    )
                }
            }

            val canAddMore = uiState.selectedTags.size < MAX_TAGS
            TagInputField(
                value = uiState.inputText,
                onValueChange = { viewModel.onEvent(TaggingUiEvent.UpdateInput(it)) },
                enabled = canAddMore
            )

            if (uiState.availableTags.isNotEmpty()) {
                Text(
                    "자동완성",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                LazyRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.availableTags) { tag ->
                        val selected = tag in uiState.selectedTags
                        TagChipSelectable(
                            tag = tag,
                            selected = selected,
                            onClick = {
                                if (!selected && uiState.selectedTags.size < MAX_TAGS) {
                                    viewModel.onEvent(TaggingUiEvent.SelectTag(tag))
                                }
                            }
                        )
                    }
                }
            }

            if (uiState.recentTags.isNotEmpty()) {
                Text(
                    "최근 태그",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                LazyRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.recentTags) { tag ->
                        val selected = tag in uiState.selectedTags
                        TagChipSelectable(
                            tag = tag,
                            selected = selected,
                            onClick = {
                                if (!selected && uiState.selectedTags.size < MAX_TAGS) {
                                    viewModel.onEvent(TaggingUiEvent.SelectTag(tag))
                                }
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.onEvent(TaggingUiEvent.SaveAsUntagged) },
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isSaving
                ) {
                    Text("미분류 저장")
                }
                Button(
                    onClick = { viewModel.onEvent(TaggingUiEvent.SaveWithTags) },
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isSaving
                ) {
                    Text("태그와 저장")
                }
            }

            if (uiState.isSaving) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
