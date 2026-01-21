/**
 * FilterChips.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 20.01.26 - Ultra Thin Glass Design
 * Updated: 21.01.26 - Custom Icons statt Emojis
 *
 * Beschreibung: Filter-Chips mit Glass Design fuer Mood und Favoriten.
 * Features: Toggle-Verhalten, "X" zum Entfernen, visuelle Hervorhebung.
 * Verwendet Custom Icons aus drawable.
 */

package de.codequadrat.promptnote.ui.screens.noteslist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.FavoriteActive
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - FilterChipsRow

/**
 * Horizontale Reihe mit allen Filter-Chips (Glass Design).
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
        GlassFavoriteChip(
            isSelected = favoritesOnly,
            onClick = onFavoritesClick
        )
        
        Spacer(modifier = Modifier.width(4.dp))
        
        // Mood Filter Chips
        Mood.entries.forEach { mood ->
            GlassMoodChip(
                mood = mood,
                isSelected = selectedMood == mood,
                onClick = { onMoodClick(mood) }
            )
        }
    }
}

// MARK: - GlassFavoriteChip

/**
 * Glass Filter-Chip fuer Favoriten.
 */
@Composable
private fun GlassFavoriteChip(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val chipShape = RoundedCornerShape(12.dp)
    
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            FavoriteActive.copy(alpha = 0.15f)
        } else {
            glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha * 0.5f)
        },
        animationSpec = tween(200),
        label = "favorite_chip_bg"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            FavoriteActive.copy(alpha = 0.4f)
        } else {
            glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f)
        },
        animationSpec = tween(200),
        label = "favorite_chip_border"
    )
    
    Box(
        modifier = modifier
            .clip(chipShape)
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = chipShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (isSelected) FavoriteActive else glassTheme.iconDefault
            )
            
            Text(
                text = "Favoriten",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                color = if (isSelected) FavoriteActive else glassTheme.textSecondary
            )
            
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Filter entfernen",
                    modifier = Modifier.size(14.dp),
                    tint = FavoriteActive
                )
            }
        }
    }
}

// MARK: - GlassMoodChip

/**
 * Glass Filter-Chip fuer einen Mood.
 * Verwendet Custom Icon aus drawable.
 */
@Composable
private fun GlassMoodChip(
    mood: Mood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val chipShape = RoundedCornerShape(12.dp)
    
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.15f)
        } else {
            glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha * 0.5f)
        },
        animationSpec = tween(200),
        label = "mood_chip_bg"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.4f)
        } else {
            glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f)
        },
        animationSpec = tween(200),
        label = "mood_chip_border"
    )
    
    Box(
        modifier = modifier
            .clip(chipShape)
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = chipShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Custom Mood Icon (Original PNG mit Details)
            Image(
                painter = painterResource(id = mood.iconResId),
                contentDescription = mood.displayName,
                modifier = Modifier.size(32.dp),
                contentScale = ContentScale.Fit
            )
            
            Text(
                text = mood.displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                color = if (isSelected) mood.color else glassTheme.textSecondary
            )
            
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Filter entfernen",
                    modifier = Modifier.size(14.dp),
                    tint = mood.color
                )
            }
        }
    }
}

// MARK: - Active Filters Row

/**
 * Zeigt aktive Filter als Glass Chips an (zum schnellen Entfernen).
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
    val glassTheme = MaterialTheme.glassColors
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
            color = glassTheme.textTertiary
        )
        
        // Such-Filter Chip
        if (searchQuery.isNotBlank()) {
            GlassActiveFilterChip(
                label = "\"$searchQuery\"",
                onRemove = onClearSearch
            )
        }
        
        // Mood-Filter Chip mit Icon
        if (selectedMood != null) {
            GlassActiveFilterChipWithIcon(
                mood = selectedMood,
                onRemove = onClearMood
            )
        }
        
        // Favoriten-Filter Chip
        if (favoritesOnly) {
            GlassActiveFilterChip(
                label = "Favoriten",
                onRemove = onClearFavorites,
                color = FavoriteActive
            )
        }
    }
}

// MARK: - GlassActiveFilterChip

/**
 * Glass Chip fuer einen aktiven Filter mit "X" zum Entfernen.
 */
@Composable
private fun GlassActiveFilterChip(
    label: String,
    onRemove: () -> Unit,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val chipShape = RoundedCornerShape(10.dp)
    
    Box(
        modifier = modifier
            .clip(chipShape)
            .background(color.copy(alpha = 0.15f))
            .border(
                width = 0.5.dp,
                color = color.copy(alpha = 0.3f),
                shape = chipShape
            )
            .clickable(onClick = onRemove)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
            
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Filter entfernen",
                modifier = Modifier.size(12.dp),
                tint = color
            )
        }
    }
}

// MARK: - GlassActiveFilterChipWithIcon

/**
 * Glass Chip fuer aktiven Mood-Filter mit Custom Icon.
 */
@Composable
private fun GlassActiveFilterChipWithIcon(
    mood: Mood,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chipShape = RoundedCornerShape(10.dp)
    
    Box(
        modifier = modifier
            .clip(chipShape)
            .background(mood.color.copy(alpha = 0.15f))
            .border(
                width = 0.5.dp,
                color = mood.color.copy(alpha = 0.3f),
                shape = chipShape
            )
            .clickable(onClick = onRemove)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Custom Mood Icon (Original PNG)
            Image(
                painter = painterResource(id = mood.iconResId),
                contentDescription = mood.displayName,
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Fit
            )
            
            Text(
                text = mood.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = mood.color
            )
            
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Filter entfernen",
                modifier = Modifier.size(12.dp),
                tint = mood.color
            )
        }
    }
}
