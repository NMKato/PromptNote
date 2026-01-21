/**
 * OnboardingScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Onboarding-Screen für Erstnutzer.
 * Ermöglicht die Auswahl des initialen Moods.
 */

package de.codequadrat.promptnote.ui.screens.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.components.AppBackground
import de.codequadrat.promptnote.ui.theme.MoodCreative
import de.codequadrat.promptnote.ui.theme.MoodFocused
import de.codequadrat.promptnote.ui.theme.MoodNeutral
import de.codequadrat.promptnote.ui.theme.MoodStressed
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme

// MARK: - OnboardingScreen
/**
 * Onboarding-Screen für die Mood-Auswahl.
 *
 * @param viewModel ViewModel für State und Actions
 * @param onOnboardingComplete Callback wenn Onboarding abgeschlossen
 */
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onOnboardingComplete: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Navigiere zu Home wenn Onboarding abgeschlossen
    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            onOnboardingComplete()
        }
    }
    
    OnboardingContent(
        selectedMood = uiState.selectedMood,
        isLoading = uiState.isLoading,
        onMoodSelected = viewModel::selectMood,
        onContinue = viewModel::completeOnboarding,
        onSkip = viewModel::skipOnboarding
    )
}

// MARK: - OnboardingContent
/**
 * Stateless Content für den Onboarding-Screen.
 */
@Composable
private fun OnboardingContent(
    selectedMood: Mood?,
    isLoading: Boolean,
    onMoodSelected: (Mood) -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit
) {
    // App Background mit automatischem Light/Dark Mode
    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            
            // MARK: - Header
            Text(
                text = "Willkommen bei",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Text(
                text = "PromptNote",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Wie fühlst du dich gerade?",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "Wähle deinen aktuellen Mood aus",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // MARK: - Mood Cards Grid (2x2)
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MoodCard(
                        mood = Mood.FOCUSED,
                        isSelected = selectedMood == Mood.FOCUSED,
                        onClick = { onMoodSelected(Mood.FOCUSED) },
                        modifier = Modifier.weight(1f)
                    )
                    MoodCard(
                        mood = Mood.CREATIVE,
                        isSelected = selectedMood == Mood.CREATIVE,
                        onClick = { onMoodSelected(Mood.CREATIVE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MoodCard(
                        mood = Mood.STRESSED,
                        isSelected = selectedMood == Mood.STRESSED,
                        onClick = { onMoodSelected(Mood.STRESSED) },
                        modifier = Modifier.weight(1f)
                    )
                    MoodCard(
                        mood = Mood.NEUTRAL,
                        isSelected = selectedMood == Mood.NEUTRAL,
                        onClick = { onMoodSelected(Mood.NEUTRAL) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // MARK: - Buttons
            Button(
                onClick = onContinue,
                enabled = selectedMood != null && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Weiter",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedButton(
                onClick = onSkip,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = "Überspringen",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// MARK: - MoodCard
/**
 * Karte für einen einzelnen Mood.
 *
 * @param mood Der anzuzeigende Mood
 * @param isSelected Ob dieser Mood ausgewählt ist
 * @param onClick Callback bei Klick
 * @param modifier Optionaler Modifier
 */
@Composable
private fun MoodCard(
    mood: Mood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animierte Werte
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "scale"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) mood.color else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "borderColor"
    )
    
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.15f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "containerColor"
    )
    
    Card(
        modifier = modifier
            .height(140.dp)
            .scale(scale)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) borderColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Custom Mood Icon (Original PNG mit Details)
            Image(
                painter = painterResource(id = mood.iconResId),
                contentDescription = mood.displayName,
                modifier = Modifier.size(40.dp),
                contentScale = ContentScale.Fit
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Mood Name
            Text(
                text = mood.displayName,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) mood.color else MaterialTheme.colorScheme.onSurface
            )
            
            // Mood Beschreibung
            Text(
                text = mood.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// MARK: - Previews
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OnboardingScreenPreview() {
    PromptNoteTheme {
        OnboardingContent(
            selectedMood = Mood.FOCUSED,
            isLoading = false,
            onMoodSelected = {},
            onContinue = {},
            onSkip = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OnboardingScreenDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        OnboardingContent(
            selectedMood = Mood.CREATIVE,
            isLoading = false,
            onMoodSelected = {},
            onContinue = {},
            onSkip = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingScreenNoSelectionPreview() {
    PromptNoteTheme {
        OnboardingContent(
            selectedMood = null,
            isLoading = false,
            onMoodSelected = {},
            onContinue = {},
            onSkip = {}
        )
    }
}
