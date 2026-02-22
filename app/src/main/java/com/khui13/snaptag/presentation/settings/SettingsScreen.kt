package com.khui13.snaptag.presentation.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.khui13.snaptag.presentation.settings.component.FavoriteTagSelector

private val DISMISS_OPTIONS = listOf(10, 30, 60)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("설정") },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "뒤로")
                }
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            Text(
                "자동 감지",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text("스크린샷 자동 감지", modifier = Modifier.weight(1f))
                Switch(
                    checked = uiState.isAutoDetectEnabled,
                    onCheckedChange = { viewModel.onEvent(SettingsUiEvent.ToggleAutoDetect(it)) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "알림 자동 해제 (초)",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                DISMISS_OPTIONS.forEachIndexed { index, seconds ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = DISMISS_OPTIONS.size),
                        selected = uiState.notificationDismissSeconds == seconds,
                        onClick = { viewModel.onEvent(SettingsUiEvent.SetNotificationDismissTime(seconds)) },
                        label = { Text("${seconds}초") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "즐겨찾기 태그 (알림에 표시, 최대 3개)",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            FavoriteTagSelector(
                allTags = uiState.allTags,
                favoriteTags = uiState.favoriteTags,
                onToggleFavorite = { viewModel.onEvent(SettingsUiEvent.ToggleFavoriteTag(it)) }
            )
        }
    }
}
