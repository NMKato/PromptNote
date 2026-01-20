/**
 * FilterChips.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Filter-Chips fuer Mood und Favoriten.
 * Features: Toggle-Verhalten, "X" zum Entfernen, visuelle Hervorhebung.
 */

package de.codequadrat.promptnote.ui.screens.noteslist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.MoodCreative
import de.codequadrat.promptnote.ui.theme.MoodFocused
import de.codequadrat.promptnote.ui.theme.MoodNeutral
import de.codequadrat.promptnote.ui.theme.MoodStressed

// MARK: - FilterChipsRow

/**
 * Horizontale Reihe mit allen Filter-Chips.
 *
 * @param selectedMood Aktuell ausgewaehlter Mood (null = keiner)
 * @param favoritesOnly Ob Favoriten-Filter aktiv ist
 * @param onMoodClick Callback wenn Mood-Chip getippt wird
 * @param onFavoritesClick Callback wenn Favoriten-Chip getippt wird
 * @param modifier Modifier fuer das Layout
 */
@Composable
fun FilterChipsRow(
    selectedMood: Mood?,
    favoritesOnly: Boolean,
    onMoodClick: (Mood) -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Favoriten Filter
        FavoriteFilterChip(
            isSelected = favoritesOnly,
            onClick = onFavoritesClick
        )
        
        Spacer(modifier = Modifier.width(4.dp))
        
        // Mood Filter Chips
        Mood.entries.forEach { mood ->
            MoodFilterChip(
                mood = mood,
                isSelected = selectedMood == mood,
                onClick = { onMoodClick(mood) }
            )
        }
    }
}

// MARK: - FavoriteFilterChip

/**
 * Filter-Chip fuer Favoriten.
 */
@Composable
private fun FavoriteFilterChip(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            FavoriteActive.copy(alpha = 0.15f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(200),
        label = "favorite_chip_color"
    )
    
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Text(
                text = "Favoriten",
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (isSelected) FavoriteActive else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = if (isSelected) {
            {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Filter entfernen",
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            selectedContainerColor = containerColor,
            selectedLabelColor = FavoriteActive,
            selectedLeadingIconColor = FavoriteActive
        ),
        modifier = modifier
    )
}

// MARK: - MoodFilterChip

/**
 * Filter-Chip fuer einen Mood.
 */
@Composable
private fun MoodFilterChip(
    mood: Mood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val moodColor = getMoodColor(mood)
    
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            moodColor.copy(alpha = 0.15f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(200),
        label = "mood_chip_color"
    )
    
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Text(
                text = mood.displayName,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        leadingIcon = {
            Text(
                text = mood.icon,
                modifier = Modifier.padding(end = 2.dp)
            )
        },
        trailingIcon = if (isSelected) {
            {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Filter entfernen",
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            selectedContainerColor = containerColor,
            selectedLabelColor = moodColor,
            selectedLeadingIconColor = moodColor
        ),
        modifier = modifier
    )
}

// MARK: - Active Filters Row

/**
 * Zeigt aktive Filter als Chips an (zum schnellen Entfernen).
 */
@Composable
fun ActiveFiltersRow(
    searchQuery: String,
    selectedMood: Mood?,
    favoritesOnly: Boolean,
    onClearSearch: () -> Unit,
    onClearMood: () -> Unit,
    onClearFavorites: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasActiveFilters = searchQuery.isNotBlank() || selectedMood != null || favoritesOnly
    
    if (!hasActiveFilters) return
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Aktive Filter:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        // Such-Filter Chip
        if (searchQuery.isNotBlank()) {
            ActiveFilterChip(
                label = "\"$searchQuery\"",
                onRemove = onClearSearch
            )
        }
        
        // Mood-Filter Chip
        if (selectedMood != null) {
            ActiveFilterChip(
                label = "${selectedMood.icon} ${selectedMood.displayName}",
                onRemove = onClearMood,
                color = getMoodColor(selectedMood)
            )
        }
        
        // Favoriten-Filter Chip
        if (favoritesOnly) {
            ActiveFilterChip(
                label = "⭐ Favoriten",
                onRemove = onClearFavorites,
                color = FavoriteActive
            )
        }
    }
}

// MARK: - ActiveFilterChip

/**
 * Chip fuer einen aktiven Filter mit "X" zum Entfernen.
 */
@Composable
private fun ActiveFilterChip(
    label: String,
    onRemove: () -> Unit,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = true,
        onClick = onRemove,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall
            )
        },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Filter entfernen",
                modifier = Modifier.size(14.dp)
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.15f),
            selectedLabelColor = color,
            selectedTrailingIconColor = color
        ),
        modifier = modifier
    )
}

// MARK: - Helper

/**
 * Gibt die Farbe fuer einen Mood zurueck.
 */
private fun getMoodColor(mood: Mood): Color {
    return when (mood) {
        Mood.FOCUSED -> MoodFocused
        Mood.CREATIVE -> MoodCreative
        Mood.STRESSED -> MoodStressed
        Mood.NEUTRAL -> MoodNeutral
    }
}
