/**
 * MoodHeader.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Header-Komponente für den Home-Screen.
 * Zeigt Begrüßung und aktuellen Mood mit Ändern-Option.
 */

package de.codequadrat.promptnote.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme

// MARK: - MoodHeader
/**
 * Header mit Begrüßung und aktuellem Mood.
 *
 * @param greeting Begrüßungstext (z.B. "Guten Morgen")
 * @param currentMood Der aktuelle Mood
 * @param onMoodChangeClick Callback wenn auf Mood-Ändern geklickt wird
 * @param modifier Optionaler Modifier
 */
@Composable
fun MoodHeader(
    greeting: String,
    currentMood: Mood,
    onMoodChangeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // MARK: - Greeting
        Text(
            text = greeting,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Text(
            text = "Wie geht's dir heute?",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // MARK: - Mood Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onMoodChangeClick() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = currentMood.color.copy(alpha = 0.15f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mood Icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(currentMood.color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentMood.icon,
                        fontSize = 28.sp
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Mood Info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Dein aktueller Mood",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Text(
                        text = currentMood.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = currentMood.color
                    )
                    
                    Text(
                        text = currentMood.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Edit Icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onMoodChangeClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Mood ändern",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true)
@Composable
private fun MoodHeaderPreview() {
    PromptNoteTheme {
        MoodHeader(
            greeting = "Guten Morgen",
            currentMood = Mood.FOCUSED,
            onMoodChangeClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MoodHeaderCreativePreview() {
    PromptNoteTheme {
        MoodHeader(
            greeting = "Guten Abend",
            currentMood = Mood.CREATIVE,
            onMoodChangeClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MoodHeaderDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        MoodHeader(
            greeting = "Gute Nacht",
            currentMood = Mood.STRESSED,
            onMoodChangeClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
