/**
 * SettingsScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Einstellungen Screen mit Glass Design.
 * Features:
 * - Theme-Auswahl (System, Light, Dark)
 * - Auto-Save Toggle
 * - Reminder-Sound Toggle
 * - App-Info Sektion
 */

package de.codequadrat.promptnote.ui.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - SettingsScreen

/**
 * Settings Screen mit Glass Design.
 *
 * @param viewModel SettingsViewModel
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val glassTheme = MaterialTheme.glassColors
    
    // App Background mit automatischem Light/Dark Mode
    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // MARK: - Header
        
        Text(
            text = "Einstellungen",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = glassTheme.textPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // MARK: - Theme Section
        
        SettingsSection(title = "Erscheinungsbild") {
            ThemeSelector(
                selectedTheme = uiState.selectedTheme,
                onThemeSelected = { viewModel.setTheme(it) }
            )
        }
        
        // MARK: - App Behavior Section
        
        SettingsSection(title = "Verhalten") {
            SettingsToggleItem(
                icon = Icons.Default.Save,
                title = "Auto-Save",
                subtitle = "Notizen automatisch speichern",
                isChecked = uiState.autoSaveEnabled,
                onCheckedChange = { viewModel.setAutoSaveEnabled(it) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            SettingsToggleItem(
                icon = Icons.Default.Notifications,
                title = "Erinnerungs-Sounds",
                subtitle = "Ton bei Erinnerungen abspielen",
                isChecked = uiState.reminderSoundEnabled,
                onCheckedChange = { viewModel.setReminderSoundEnabled(it) }
            )
        }
        
        // MARK: - App Info Section
        
        SettingsSection(title = "Über die App") {
            SettingsInfoItem(
                icon = Icons.Default.Info,
                title = "PromptNote",
                subtitle = "Version 1.0.0 (MVP)"
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// MARK: - Settings Section

/**
 * Einstellungs-Sektion mit Titel und Glass Card.
 */
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = glassTheme.textSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    color = glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha)
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                            glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {
            Column {
                content()
            }
        }
    }
}

// MARK: - Theme Selector

/**
 * Theme-Auswahl mit 3 Optionen: System, Light, Dark.
 */
@Composable
private fun ThemeSelector(
    selectedTheme: ThemeOption,
    onThemeSelected: (ThemeOption) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ThemeOption.entries.forEach { theme ->
            ThemeOptionCard(
                theme = theme,
                isSelected = selectedTheme == theme,
                onClick = { onThemeSelected(theme) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Einzelne Theme-Option Card.
 */
@Composable
private fun ThemeOptionCard(
    theme: ThemeOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            GlassPrimary.copy(alpha = 0.15f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 200),
        label = "theme_bg"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            GlassPrimary.copy(alpha = 0.5f)
        } else {
            glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "theme_border"
    )
    
    val icon = when (theme) {
        ThemeOption.SYSTEM -> Icons.Default.BrightnessMedium
        ThemeOption.LIGHT -> Icons.Default.LightMode
        ThemeOption.DARK -> Icons.Default.DarkMode
    }
    
    val label = when (theme) {
        ThemeOption.SYSTEM -> "System"
        ThemeOption.LIGHT -> "Hell"
        ThemeOption.DARK -> "Dunkel"
    }
    
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Icon mit Kreis-Hintergrund
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) GlassPrimary.copy(alpha = 0.2f)
                    else glassTheme.glassBackground.copy(alpha = 0.3f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) GlassPrimary else glassTheme.textSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) GlassPrimary else glassTheme.textPrimary
        )
    }
}

// MARK: - Settings Toggle Item

/**
 * Einstellungs-Item mit Toggle Switch.
 */
@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(GlassPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GlassPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Text
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = glassTheme.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = glassTheme.textSecondary
            )
        }
        
        // Switch
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = GlassPrimary,
                uncheckedThumbColor = glassTheme.textSecondary,
                uncheckedTrackColor = glassTheme.glassBackground
            )
        )
    }
}

// MARK: - Settings Info Item

/**
 * Einstellungs-Item nur mit Info (ohne Toggle).
 */
@Composable
private fun SettingsInfoItem(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val glassTheme = MaterialTheme.glassColors
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(GlassPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GlassPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Text
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = glassTheme.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = glassTheme.textSecondary
            )
        }
    }
}
