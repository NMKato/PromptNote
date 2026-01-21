/**
 * MoodHeader.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 20.01.26 - Ultra Thin Glass Design
 *
 * Beschreibung: Header-Komponente fuer den Home-Screen mit Glass Design.
 * Zeigt Beguessung und aktuellen Mood mit Aendern-Option.
 */

package de.codequadrat.promptnote.ui.screens.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - MoodHeader
/**
 * Header mit Beguessung und aktuellem Mood im Glass Design.
 *
 * @param greeting Beguessungstext (z.B. "Guten Morgen")
 * @param currentMood Der aktuelle Mood
 * @param onMoodChangeClick Callback wenn auf Mood-Aendern geklickt wird
 * @param modifier Optionaler Modifier
 */
@Composable
fun MoodHeader(
    greeting: String,
    currentMood: Mood,
    onMoodChangeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassTheme = MaterialTheme.glassColors
    val cardShape = RoundedCornerShape(20.dp)
    
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // MARK: - Greeting
        Text(
            text = greeting,
            style = MaterialTheme.typography.titleMedium,
            color = glassTheme.textSecondary
        )
        
        Text(
            text = "Wie geht's dir heute?",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold
            ),
            color = glassTheme.textPrimary
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // MARK: - Mood Card (Glass Design)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // Glow Effect
                .shadow(
                    elevation = 8.dp,
                    shape = cardShape,
                    ambientColor = currentMood.color.copy(alpha = 0.2f),
                    spotColor = currentMood.color.copy(alpha = 0.15f)
                )
                .clip(cardShape)
                // Glass Background mit Mood-Tint
                .background(
                    color = glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha)
                )
                // Gradient Border
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            currentMood.color.copy(alpha = 0.4f),
                            glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                            currentMood.color.copy(alpha = 0.2f)
                        )
                    ),
                    shape = cardShape
                )
                .clickable { onMoodChangeClick() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mood Icon mit Glass Container
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(currentMood.color.copy(alpha = 0.15f))
                        .border(
                            width = 1.dp,
                            color = currentMood.color.copy(alpha = 0.3f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Custom Mood Icon (Original PNG mit Details)
                    Image(
                        painter = painterResource(id = currentMood.iconResId),
                        contentDescription = currentMood.displayName,
                        modifier = Modifier.size(48.dp),
                        contentScale = ContentScale.Fit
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
                        color = glassTheme.textTertiary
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
                        color = glassTheme.textSecondary
                    )
                }
                
                // Edit Button (Glass)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha * 0.7f)
                        )
                        .border(
                            width = 0.5.dp,
                            color = glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha * 0.5f),
                            shape = CircleShape
                        )
                        .clickable { onMoodChangeClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Mood aendern",
                        tint = glassTheme.iconDefault,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF)
@Composable
private fun MoodHeaderLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        MoodHeader(
            greeting = "Guten Morgen",
            currentMood = Mood.FOCUSED,
            onMoodChangeClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun MoodHeaderDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        MoodHeader(
            greeting = "Guten Abend",
            currentMood = Mood.CREATIVE,
            onMoodChangeClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun MoodHeaderStressedPreview() {
    PromptNoteTheme(darkTheme = true) {
        MoodHeader(
            greeting = "Nachmittag",
            currentMood = Mood.STRESSED,
            onMoodChangeClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
