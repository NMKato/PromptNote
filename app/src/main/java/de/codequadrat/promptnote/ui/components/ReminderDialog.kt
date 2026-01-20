package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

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

    val initialDateMillis = remember(initialReminder) {
        initialReminder?.atZone(zoneId)?.toInstant()?.toEpochMilli()
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDateMillis
    )

    val timePickerState = rememberTimePickerState(
        initialHour = initialReminder?.hour ?: now.hour,
        initialMinute = initialReminder?.minute ?: now.minute,
        is24Hour = true
    )

    // Wenn kein initialReminder existiert, setze Default: heute
    LaunchedEffect(initialReminder) {
        if (initialReminder == null && datePickerState.selectedDateMillis == null) {
            val todayMillis = LocalDate.now()
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()
            datePickerState.selectedDateMillis = todayMillis
        }
    }

    fun toLocalDateTime(dateMillis: Long?, hour: Int, minute: Int): LocalDateTime? {
        if (dateMillis == null) return null
        val date = Instant.ofEpochMilli(dateMillis).atZone(zoneId).toLocalDate()
        return LocalDateTime.of(date, LocalTime.of(hour, minute))
    }

    val selectedDateTime = remember {
        derivedStateOf {
            toLocalDateTime(
                datePickerState.selectedDateMillis,
                timePickerState.hour,
                timePickerState.minute
            )
        }
    }

    val isPast = remember {
        derivedStateOf {
            val dt = selectedDateTime.value ?: return@derivedStateOf true
            dt.isBefore(LocalDateTime.now())
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Text("Datum wählen", style = MaterialTheme.typography.labelLarge)
                DatePicker(state = datePickerState)

                Text("Uhrzeit wählen", style = MaterialTheme.typography.labelLarge)
                TimePicker(state = timePickerState)

                Text("Schnellauswahl", style = MaterialTheme.typography.labelLarge)

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = {
                            val dt = LocalDateTime.now().plusHours(1)
                            val millis = dt.toLocalDate()
                                .atStartOfDay(zoneId)
                                .toInstant()
                                .toEpochMilli()

                            datePickerState.selectedDateMillis = millis
                            timePickerState.hour = dt.hour
                            timePickerState.minute = dt.minute
                        },
                        label = { Text("In 1 Stunde") },
                        colors = AssistChipDefaults.assistChipColors()
                    )

                    AssistChip(
                        onClick = {
                            val dt = LocalDate.now().plusDays(1).atTime(9, 0)
                            val millis = dt.toLocalDate()
                                .atStartOfDay(zoneId)
                                .toInstant()
                                .toEpochMilli()

                            datePickerState.selectedDateMillis = millis
                            timePickerState.hour = 9
                            timePickerState.minute = 0
                        },
                        label = { Text("Morgen 09:00") }
                    )

                    AssistChip(
                        onClick = {
                            val dt = LocalDate.now().plusDays(7).atTime(9, 0)
                            val millis = dt.toLocalDate()
                                .atStartOfDay(zoneId)
                                .toInstant()
                                .toEpochMilli()

                            datePickerState.selectedDateMillis = millis
                            timePickerState.hour = 9
                            timePickerState.minute = 0
                        },
                        label = { Text("Nächste Woche") }
                    )
                }

                if (isPast.value) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Bitte wähle einen Zeitpunkt in der Zukunft.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isPast.value && selectedDateTime.value != null,
                onClick = { selectedDateTime.value?.let(onSave) }
            ) { Text("Speichern") }
        },
        dismissButton = {
            Column {
                if (onDelete != null && initialReminder != null) {
                    TextButton(onClick = onDelete) { Text("Reminder löschen") }
                }
                TextButton(onClick = onDismiss) { Text("Abbrechen") }
            }
        }
    )
}

