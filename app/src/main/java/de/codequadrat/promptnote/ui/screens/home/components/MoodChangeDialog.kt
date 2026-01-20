/**
 * MoodChangeDialog.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Dialog zum Ändern des aktuellen Moods.
 */

package de.codequadrat.promptnote.ui.screens.home.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme

// MARK: - MoodChangeDialog
/**
 * Dialog zum Ändern des aktuellen Moods.
 *
 * @param currentMood Der aktuell ausgewählte Mood
 * @param onMoodSelected Callback wenn ein Mood ausgewählt wird
 * @param onDismiss Callback wenn der Dialog geschlossen wird
 */
@Composable
fun MoodChangeDialog(
    currentMood: Mood,
    onMoodSelected: (Mood) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMood by remember { mutableStateOf(currentMood) }
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                Text(
                    text = "Wie fühlst du dich?",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Text(
                    text = "Wähle deinen aktuellen Mood",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Mood Grid (2x2)
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MoodOption(
                            mood = Mood.FOCUSED,
                            isSelected = selectedMood == Mood.FOCUSED,
                            onClick = { selectedMood = Mood.FOCUSED },
                            modifier = Modifier.weight(1f)
                        )
                        MoodOption(
                            mood = Mood.CREATIVE,
                            isSelected = selectedMood == Mood.CREATIVE,
                            onClick = { selectedMood = Mood.CREATIVE },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MoodOption(
                            mood = Mood.STRESSED,
                            isSelected = selectedMood == Mood.STRESSED,
                            onClick = { selectedMood = Mood.STRESSED },
                            modifier = Modifier.weight(1f)
                        )
                        MoodOption(
                            mood = Mood.NEUTRAL,
                            isSelected = selectedMood == Mood.NEUTRAL,
                            onClick = { selectedMood = Mood.NEUTRAL },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Abbrechen",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    TextButton(
                        onClick = { onMoodSelected(selectedMood) }
                    ) {
                        Text(
                            text = "Speichern",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

// MARK: - MoodOption
/**
 * Einzelne Mood-Option im Dialog.
 */
@Composable
private fun MoodOption(
    mood: Mood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.15f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "containerColor"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) mood.color else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "borderColor"
    )
    
    Card(
        modifier = modifier
            .height(90.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) borderColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = mood.icon,
                fontSize = 28.sp
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = mood.displayName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) mood.color else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true)
@Composable
private fun MoodChangeDialogPreview() {
    PromptNoteTheme {
        MoodChangeDialog(
            currentMood = Mood.FOCUSED,
            onMoodSelected = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MoodChangeDialogDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        MoodChangeDialog(
            currentMood = Mood.CREATIVE,
            onMoodSelected = {},
            onDismiss = {}
        )
    }
}
