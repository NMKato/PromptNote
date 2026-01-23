/**
 * ReminderDialog.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 23.01.26 - Responsive Design fuer alle Bildschirmgroessen
 *
 * Beschreibung: Dialog fuer Reminder-Erstellung.
 * Kompaktes, responsives Design das auf allen Geraeten funktioniert.
 * Separate Dialoge fuer Datum und Uhrzeit.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.glassColors
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// =============================================================================
// MARK: - ReminderDialog
// =============================================================================

/**
 * Kompakter, responsiver Reminder-Dialog.
 * Verwendet separate Dialoge fuer Datum und Uhrzeit.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderDialog(
    initialReminder: LocalDateTime?,
    onDismiss: () -> Unit,
    onSave: (LocalDateTime) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val zoneId = ZoneId.systemDefault()
    val now = LocalDateTime.now()
    val configuration = LocalConfiguration.current
    val isCompact = configuration.screenHeightDp < 700
    
    val glassTheme = MaterialTheme.glassColors
    val isDarkTheme = isSystemInDarkTheme()
    
    // State fuer ausgewaehltes Datum und Uhrzeit
    var selectedDate by remember { 
        mutableStateOf(initialReminder?.toLocalDate() ?: LocalDate.now()) 
    }
    var selectedTime by remember { 
        mutableStateOf(initialReminder?.toLocalTime() ?: LocalTime.of(now.hour, now.minute)) 
    }
    
    // Dialog States
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    
    // Berechneter DateTime
    val selectedDateTime = remember(selectedDate, selectedTime) {
        LocalDateTime.of(selectedDate, selectedTime)
    }
    
    val isPast = remember(selectedDateTime) {
        selectedDateTime.isBefore(LocalDateTime.now())
    }
    
    // Formatter
    val dateFormatter = remember { 
        DateTimeFormatter.ofPattern("EEEE, d. MMMM yyyy", Locale.GERMAN) 
    }
    val timeFormatter = remember { 
        DateTimeFormatter.ofPattern("HH:mm", Locale.GERMAN) 
    }
    
    // Background
    val dialogBackground = if (isDarkTheme) {
        Color(0xFF1A1F2C)
    } else {
        Color.White
    }
    
    // DatePicker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()
        )
        
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(zoneId)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Abbrechen")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    
    // TimePicker Dialog
    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            is24Hour = true
        )
        
        TimePickerDialog(
            onDismiss = { showTimePicker = false },
            onConfirm = {
                selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                showTimePicker = false
            }
        ) {
            TimePicker(
                state = timePickerState,
                layoutType = if (isCompact) {
                    TimePickerLayoutType.Vertical
                } else {
                    TimePickerLayoutType.Vertical
                }
            )
        }
    }
    
    // Main Dialog
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .background(dialogBackground)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            GlassPrimary.copy(alpha = 0.3f),
                            glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GlassPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = GlassPrimary
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = "Reminder",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = glassTheme.textPrimary
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Datum Auswahl
                Text(
                    text = "Datum",
                    style = MaterialTheme.typography.labelMedium,
                    color = glassTheme.textSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                SelectionCard(
                    icon = Icons.Default.CalendarMonth,
                    label = selectedDate.format(dateFormatter),
                    onClick = { showDatePicker = true },
                    isDarkTheme = isDarkTheme
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Uhrzeit Auswahl
                Text(
                    text = "Uhrzeit",
                    style = MaterialTheme.typography.labelMedium,
                    color = glassTheme.textSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                SelectionCard(
                    icon = Icons.Default.AccessTime,
                    label = selectedTime.format(timeFormatter) + " Uhr",
                    onClick = { showTimePicker = true },
                    isDarkTheme = isDarkTheme
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Schnellauswahl
                Text(
                    text = "Schnellauswahl",
                    style = MaterialTheme.typography.labelMedium,
                    color = glassTheme.textSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickChip(
                        label = "In 1 Std.",
                        onClick = {
                            val dt = LocalDateTime.now().plusHours(1)
                            selectedDate = dt.toLocalDate()
                            selectedTime = dt.toLocalTime()
                        }
                    )
                    
                    QuickChip(
                        label = "Morgen 9:00",
                        onClick = {
                            selectedDate = LocalDate.now().plusDays(1)
                            selectedTime = LocalTime.of(9, 0)
                        }
                    )
                    
                    QuickChip(
                        label = "In 1 Woche",
                        onClick = {
                            selectedDate = LocalDate.now().plusDays(7)
                            selectedTime = LocalTime.of(9, 0)
                        }
                    )
                }
                
                // Warnung bei vergangenem Datum
                if (isPast) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Bitte wähle einen Zeitpunkt in der Zukunft.",
                        color = GlassError,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Loeschen Button (nur wenn vorhanden)
                    if (onDelete != null && initialReminder != null) {
                        TextButton(
                            onClick = onDelete
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = GlassError
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Löschen",
                                color = GlassError
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    // Abbrechen
                    TextButton(onClick = onDismiss) {
                        Text("Abbrechen")
                    }
                    
                    // Speichern
                    TextButton(
                        enabled = !isPast,
                        onClick = { onSave(selectedDateTime) }
                    ) {
                        Text(
                            text = "Speichern",
                            fontWeight = FontWeight.SemiBold,
                            color = if (!isPast) GlassPrimary else glassTheme.textTertiary
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// MARK: - SelectionCard
// =============================================================================

/**
 * Karte fuer Datum/Uhrzeit Auswahl.
 */
@Composable
private fun SelectionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    isDarkTheme: Boolean
) {
    val glassTheme = MaterialTheme.glassColors
    
    val cardBackground = if (isDarkTheme) {
        Color(0xFF252B3B)
    } else {
        Color(0xFFF5F7FA)
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cardBackground)
            .border(
                width = 1.dp,
                color = glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = GlassPrimary
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = glassTheme.textPrimary
        )
    }
}

// =============================================================================
// MARK: - QuickChip
// =============================================================================

/**
 * Kompakter Chip fuer Schnellauswahl.
 */
@Composable
private fun QuickChip(
    label: String,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { 
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            ) 
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = GlassPrimary.copy(alpha = 0.1f),
            labelColor = GlassPrimary
        ),
        border = AssistChipDefaults.assistChipBorder(
            borderColor = GlassPrimary.copy(alpha = 0.3f),
            enabled = true
        )
    )
}

// =============================================================================
// MARK: - TimePickerDialog
// =============================================================================

/**
 * Custom Dialog fuer TimePicker.
 */
@Composable
private fun TimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val glassTheme = MaterialTheme.glassColors
    
    val dialogBackground = if (isDarkTheme) {
        Color(0xFF1A1F2C)
    } else {
        Color.White
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .background(dialogBackground)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            GlassPrimary.copy(alpha = 0.3f),
                            glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Uhrzeit wählen",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = glassTheme.textPrimary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                content()
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Abbrechen")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    TextButton(onClick = onConfirm) {
                        Text(
                            text = "OK",
                            fontWeight = FontWeight.SemiBold,
                            color = GlassPrimary
                        )
                    }
                }
            }
        }
    }
}
