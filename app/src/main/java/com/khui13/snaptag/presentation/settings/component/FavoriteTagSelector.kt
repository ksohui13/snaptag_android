package com.khui13.snaptag.presentation.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khui13.snaptag.domain.model.Tag

@Composable
fun FavoriteTagSelector(
    allTags: List<Tag>,
    favoriteTags: List<Tag>,
    onToggleFavorite: (Tag) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteSet = favoriteTags.map { it.id }.toSet()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        allTags.forEach { tag ->
            val selected = tag.id in favoriteSet
            FilterChip(
                selected = selected,
                onClick = { onToggleFavorite(tag) },
                label = { Text(tag.name) },
                modifier = Modifier.padding(2.dp)
            )
        }
    }
}
