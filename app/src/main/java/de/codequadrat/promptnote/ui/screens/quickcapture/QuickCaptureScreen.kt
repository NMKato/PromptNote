/**
 * QuickCaptureScreen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 22.01.26 - Fix: Keyboard schiebt Content nicht mehr unter Header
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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import de.codequadrat.promptnote.domain.model.Mood
import de.codequadrat.promptnote.ui.components.AppBackground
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
    
    // Speech Recognition Available Check (mit Logging)
    val isSpeechAvailable = remember {
        val available = speechRecognizerHelper.isAvailable()
        android.util.Log.d("QuickCapture", "Speech Recognition available: $available")
        available
    }
    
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
    
    // Voice Button State - Permission sollte nicht UNAVAILABLE setzen
    val voiceButtonState = when {
        !isSpeechAvailable -> VoiceRecordingState.UNAVAILABLE
        speechState is SpeechRecognitionState.Listening -> VoiceRecordingState.RECORDING
        speechState is SpeechRecognitionState.Processing -> VoiceRecordingState.PROCESSING
        else -> VoiceRecordingState.IDLE  // IDLE auch ohne Permission - klick fragt dann
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { innerPadding ->
        // App Background mit automatischem Light/Dark Mode
        AppBackground {
            QuickCaptureContent(
                uiState = uiState,
                partialResult = partialResult,
                voiceButtonState = voiceButtonState,
                isListening = speechState is SpeechRecognitionState.Listening,
                onTitleChange = viewModel::updateNoteTitle,
                onTextChange = viewModel::updateNoteText,
                onMoodChange = viewModel::changeMood,
                onSave = viewModel::saveNote,
                onClose = onNavigateBack,
                onVoiceButtonClick = {
                    android.util.Log.d("QuickCapture", "Voice button clicked. State: $voiceButtonState, Permission: $hasAudioPermission")
                    when (voiceButtonState) {
                        VoiceRecordingState.IDLE -> {
                            if (hasAudioPermission) {
                                android.util.Log.d("QuickCapture", "Starting speech recognition...")
                                speechRecognizerHelper.startListening()
                            } else {
                                android.util.Log.d("QuickCapture", "Requesting audio permission...")
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                        VoiceRecordingState.RECORDING -> {
                            android.util.Log.d("QuickCapture", "Stopping speech recognition...")
                            speechRecognizerHelper.stopListening()
                        }
                        VoiceRecordingState.UNAVAILABLE -> {
                            android.util.Log.d("QuickCapture", "Speech unavailable, requesting permission anyway...")
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                        else -> {}
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

// MARK: - QuickCaptureContent
/**
 * Stateless Content fuer Quick Capture.
 * Fix: Scrollbares Layout damit Keyboard den Content nicht unter Header schiebt.
 */
@Composable
private fun QuickCaptureContent(
    uiState: QuickCaptureUiState,
    partialResult: String,
    voiceButtonState: VoiceRecordingState,
    isListening: Boolean,
    onTitleChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onMoodChange: (Mood) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onVoiceButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    
    // Auto-Focus und Keyboard oeffnen (nur wenn nicht in Voice-Modus)
    LaunchedEffect(Unit) {
        if (!isListening) {
            delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }
    
    // Transparente Farben fuer TextField ohne Hintergrund
    val transparentColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    // Hauptcontainer - nimmt den gesamten Bildschirm ein
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Scrollbarer Content-Bereich
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .imePadding() // Wichtig: imePadding auf dem scrollbaren Content
                .navigationBarsPadding()
        ) {
            // MARK: - Header (nicht scrollbar, bleibt oben)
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
                        contentDescription = "Schliessen",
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
            
            // MARK: - Title Input (optional)
            TextField(
                value = uiState.noteTitle,
                onValueChange = onTitleChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                placeholder = {
                    Text(
                        text = "Titel (optional)",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                    autoCorrect = false
                ),
                singleLine = true,
                colors = transparentColors
            )
            
            // MARK: - Text Input (Hauptbereich)
            // Mindesthöhe für das Textfeld, damit es sichtbar bleibt
            TextField(
                value = uiState.noteText,
                onValueChange = onTextChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp) // Feste Mindesthöhe statt weight
                    .padding(horizontal = 8.dp)
                    .focusRequester(focusRequester),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground
                ),
                placeholder = {
                    if (partialResult.isEmpty()) {
                        Text(
                            text = "Was beschäftigt dich gerade?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Default,
                    autoCorrect = false
                ),
                colors = transparentColors
            )
            
            // Spacer für Content unter dem Textfeld
            Spacer(modifier = Modifier.height(16.dp))
            
            // MARK: - Bottom Bar with Voice Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mood Hint mit Custom Icon (Original PNG)
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = uiState.currentMood.iconResId),
                        contentDescription = uiState.currentMood.displayName,
                        modifier = Modifier.size(40.dp),
                        contentScale = ContentScale.Fit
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
            
            // Extra Spacer am Ende für Keyboard
            Spacer(modifier = Modifier.height(100.dp))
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
        // Custom Mood Icon (Original PNG mit Details)
        Image(
            painter = painterResource(id = mood.iconResId),
            contentDescription = mood.displayName,
            modifier = Modifier.size(40.dp),
            contentScale = ContentScale.Fit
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
                noteTitle = "",
                noteText = "",
                currentMood = Mood.FOCUSED
            ),
            partialResult = "",
            voiceButtonState = VoiceRecordingState.IDLE,
            isListening = false,
            onTitleChange = {},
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
                noteTitle = "",
                noteText = "Das ist der bisherige Text.",
                currentMood = Mood.CREATIVE
            ),
            partialResult = "Und ich diktiere weiter...",
            voiceButtonState = VoiceRecordingState.RECORDING,
            isListening = true,
            onTitleChange = {},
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
                noteTitle = "Nachtgedanken",
                noteText = "Ein ruhiger Abend...",
                currentMood = Mood.NEUTRAL
            ),
            partialResult = "",
            voiceButtonState = VoiceRecordingState.IDLE,
            isListening = false,
            onTitleChange = {},
            onTextChange = {},
            onMoodChange = {},
            onSave = {},
            onClose = {},
            onVoiceButtonClick = {}
        )
    }
}
