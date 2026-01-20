/**
 * QuickCaptureScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Quick Capture Screen für schnelle Notiz-Erfassung.
 * Ziel: < 3 Sekunden von Tap bis gespeicherte Notiz.
 * Unterstützt Spracheingabe für schnelle Diktat-Notizen.
 */

package de.codequadrat.promptnote.ui.screens.quickcapture

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.components.VoiceRecordingButton
import de.codequadrat.promptnote.ui.components.VoiceRecordingState
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.utils.SpeechRecognitionState
import de.codequadrat.promptnote.utils.SpeechRecognizerHelper
import kotlinx.coroutines.delay

// MARK: - QuickCaptureScreen
/**
 * Quick Capture Screen für schnelle Notiz-Erfassung.
 *
 * @param viewModel ViewModel für State und Actions
 * @param onNavigateBack Callback zum Zurücknavigieren
 * @param onNoteSaved Callback wenn Notiz gespeichert wurde (mit noteId)
 */
@Composable
fun QuickCaptureScreen(
    viewModel: QuickCaptureViewModel,
    onNavigateBack: () -> Unit,
    onNoteSaved: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    
    // Speech Recognizer
    val speechRecognizerHelper = remember { SpeechRecognizerHelper(context) }
    val speechState by speechRecognizerHelper.state.collectAsState()
    val partialResult by speechRecognizerHelper.partialResult.collectAsState()
    
    // Permission State
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    
    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (isGranted) {
            speechRecognizerHelper.startListening()
        }
    }
    
    // Cleanup
    DisposableEffect(Unit) {
        onDispose {
            speechRecognizerHelper.destroy()
        }
    }
    
    // Handle Speech Recognition Results
    LaunchedEffect(speechState) {
        when (val state = speechState) {
            is SpeechRecognitionState.Result -> {
                if (!state.isPartial) {
                    // Finales Ergebnis - Text übernehmen
                    val currentText = uiState.noteText
                    val newText = if (currentText.isBlank()) {
                        state.text
                    } else {
                        "$currentText ${state.text}"
                    }
                    viewModel.updateNoteText(newText)
                    speechRecognizerHelper.reset()
                }
            }
            is SpeechRecognitionState.Error -> {
                // Fehler nur anzeigen wenn nicht "Keine Sprache erkannt"
                if (state.errorCode != 7) { // ERROR_NO_MATCH
                    snackbarHostState.showSnackbar(state.message)
                }
                speechRecognizerHelper.reset()
            }
            else -> {}
        }
    }
    
    // Navigiere zurück wenn gespeichert
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            uiState.savedNoteId?.let { noteId ->
                onNoteSaved(noteId)
            }
            onNavigateBack()
        }
    }
    
    // Zeige Fehlermeldung
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }
    
    // Voice Button State
    val voiceButtonState = when {
        !hasAudioPermission -> VoiceRecordingState.UNAVAILABLE
        speechState is SpeechRecognitionState.Listening -> VoiceRecordingState.RECORDING
        speechState is SpeechRecognitionState.Processing -> VoiceRecordingState.PROCESSING
        else -> VoiceRecordingState.IDLE
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        QuickCaptureContent(
            uiState = uiState,
            partialResult = partialResult,
            voiceButtonState = voiceButtonState,
            isListening = speechState is SpeechRecognitionState.Listening,
            onTextChange = viewModel::updateNoteText,
            onMoodChange = viewModel::changeMood,
            onSave = viewModel::saveNote,
            onClose = onNavigateBack,
            onVoiceButtonClick = {
                when (voiceButtonState) {
                    VoiceRecordingState.IDLE -> {
                        if (hasAudioPermission) {
                            speechRecognizerHelper.startListening()
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                    VoiceRecordingState.RECORDING -> {
                        speechRecognizerHelper.stopListening()
                    }
                    VoiceRecordingState.UNAVAILABLE -> {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                    else -> {}
                }
            },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

// MARK: - QuickCaptureContent
/**
 * Stateless Content für Quick Capture.
 */
@Composable
private fun QuickCaptureContent(
    uiState: QuickCaptureUiState,
    partialResult: String,
    voiceButtonState: VoiceRecordingState,
    isListening: Boolean,
    onTextChange: (String) -> Unit,
    onMoodChange: (Mood) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onVoiceButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    
    // Auto-Focus und Keyboard öffnen (nur wenn nicht in Voice-Modus)
    LaunchedEffect(Unit) {
        if (!isListening) {
            delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // MARK: - Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Close Button
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Schließen",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Title
            Text(
                text = "Schnelle Notiz",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            
            // Save Button
            IconButton(
                onClick = onSave,
                enabled = uiState.canSave
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Speichern",
                        tint = if (uiState.canSave) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        }
                    )
                }
            }
        }
        
        // MARK: - Mood Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mood:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Mood.entries.forEach { mood ->
                MoodPill(
                    mood = mood,
                    isSelected = uiState.currentMood == mood,
                    onClick = { onMoodChange(mood) }
                )
            }
        }
        
        // MARK: - Voice Recording Indicator
        AnimatedVisibility(
            visible = isListening,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.error)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (partialResult.isNotBlank()) partialResult else "Ich höre zu...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        // MARK: - Text Input
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
        ) {
            BasicTextField(
                value = uiState.noteText,
                onValueChange = onTextChange,
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(focusRequester),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (uiState.noteText.isEmpty() && partialResult.isEmpty()) {
                            Text(
                                text = "Was beschäftigt dich gerade?",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
        
        // MARK: - Bottom Bar with Voice Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mood Hint
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiState.currentMood.icon,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Wird als ${uiState.currentMood.displayName} gespeichert",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Voice Recording Button
            VoiceRecordingButton(
                state = voiceButtonState,
                onClick = onVoiceButtonClick,
                size = 48.dp
            )
        }
    }
}

// MARK: - MoodPill
/**
 * Kleine Mood-Auswahl Komponente.
 */
@Composable
private fun MoodPill(
    mood: Mood,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color.copy(alpha = 0.2f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(200),
        label = "backgroundColor"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            mood.color
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        },
        animationSpec = tween(200),
        label = "borderColor"
    )
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mood.icon,
            fontSize = 18.sp
        )
    }
}

// MARK: - Previews
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun QuickCaptureScreenPreview() {
    PromptNoteTheme {
        QuickCaptureContent(
            uiState = QuickCaptureUiState(
                noteText = "",
                currentMood = Mood.FOCUSED
            ),
            partialResult = "",
            voiceButtonState = VoiceRecordingState.IDLE,
            isListening = false,
            onTextChange = {},
            onMoodChange = {},
            onSave = {},
            onClose = {},
            onVoiceButtonClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun QuickCaptureScreenRecordingPreview() {
    PromptNoteTheme {
        QuickCaptureContent(
            uiState = QuickCaptureUiState(
                noteText = "Das ist der bisherige Text.",
                currentMood = Mood.CREATIVE
            ),
            partialResult = "Und ich diktiere weiter...",
            voiceButtonState = VoiceRecordingState.RECORDING,
            isListening = true,
            onTextChange = {},
            onMoodChange = {},
            onSave = {},
            onClose = {},
            onVoiceButtonClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun QuickCaptureScreenDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        QuickCaptureContent(
            uiState = QuickCaptureUiState(
                noteText = "Nachtgedanken...",
                currentMood = Mood.NEUTRAL
            ),
            partialResult = "",
            voiceButtonState = VoiceRecordingState.IDLE,
            isListening = false,
            onTextChange = {},
            onMoodChange = {},
            onSave = {},
            onClose = {},
            onVoiceButtonClick = {}
        )
    }
}
