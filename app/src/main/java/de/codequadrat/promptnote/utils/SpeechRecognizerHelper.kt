/**
 * SpeechRecognizerHelper.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Utility-Klasse für Android SpeechRecognizer.
 * Ermöglicht Spracheingabe für schnelle Notizen (< 60 Sekunden).
 * Verwendet Android's eingebauten SpeechRecognizer (kostenlos, offline-fähig).
 */

package de.codequadrat.promptnote.utils

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

// MARK: - Speech Recognition State
/**
 * State für die Spracherkennung.
 */
sealed class SpeechRecognitionState {
    /**
     * Bereit für Aufnahme.
     */
    data object Idle : SpeechRecognitionState()
    
    /**
     * Aufnahme läuft.
     */
    data object Listening : SpeechRecognitionState()
    
    /**
     * Spracherkennung verarbeitet.
     */
    data object Processing : SpeechRecognitionState()
    
    /**
     * Ergebnis verfügbar.
     *
     * @property text Der erkannte Text
     * @property isPartial Ob es ein Zwischenergebnis ist
     */
    data class Result(
        val text: String,
        val isPartial: Boolean = false
    ) : SpeechRecognitionState()
    
    /**
     * Fehler aufgetreten.
     *
     * @property message Die Fehlermeldung
     * @property errorCode Der Fehlercode
     */
    data class Error(
        val message: String,
        val errorCode: Int
    ) : SpeechRecognitionState()
}

// MARK: - SpeechRecognizerHelper
/**
 * Helper-Klasse für Android SpeechRecognizer.
 *
 * Features:
 * - Live-Transkription (Partial Results)
 * - Deutsch als Sprache (de-DE)
 * - Timeout nach 60 Sekunden
 * - Offline-fähig (wenn Offline-Sprachpaket installiert)
 *
 * @property context Application Context
 */
class SpeechRecognizerHelper(
    private val context: Context
) {
    
    // MARK: - Properties
    
    private var speechRecognizer: SpeechRecognizer? = null
    
    private val _state = MutableStateFlow<SpeechRecognitionState>(SpeechRecognitionState.Idle)
    val state: StateFlow<SpeechRecognitionState> = _state.asStateFlow()
    
    private val _partialResult = MutableStateFlow("")
    val partialResult: StateFlow<String> = _partialResult.asStateFlow()
    
    // MARK: - Public Methods
    
    /**
     * Prüft ob Spracherkennung verfügbar ist.
     */
    fun isAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }
    
    /**
     * Startet die Spracherkennung.
     */
    fun startListening() {
        if (!isAvailable()) {
            _state.value = SpeechRecognitionState.Error(
                message = "Spracherkennung nicht verfügbar",
                errorCode = -1
            )
            return
        }
        
        // Alten Recognizer aufräumen
        stopListening()
        
        // Neuen Recognizer erstellen
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(createRecognitionListener())
        }
        
        // Intent für Spracherkennung
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            // Sprachmodell
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            // Sprache: Deutsch
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "de-DE")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "de-DE")
            // Partial Results aktivieren
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            // Max Ergebnisse
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            // Prompt (wird nicht angezeigt, da wir eigene UI haben)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Sprich jetzt...")
        }
        
        _state.value = SpeechRecognitionState.Listening
        _partialResult.value = ""
        
        speechRecognizer?.startListening(intent)
    }
    
    /**
     * Stoppt die Spracherkennung.
     */
    fun stopListening() {
        speechRecognizer?.apply {
            stopListening()
            cancel()
            destroy()
        }
        speechRecognizer = null
    }
    
    /**
     * Setzt den State zurück.
     */
    fun reset() {
        stopListening()
        _state.value = SpeechRecognitionState.Idle
        _partialResult.value = ""
    }
    
    /**
     * Gibt Ressourcen frei.
     */
    fun destroy() {
        stopListening()
    }
    
    // MARK: - Private Methods
    
    /**
     * Erstellt den RecognitionListener.
     */
    private fun createRecognitionListener(): RecognitionListener {
        return object : RecognitionListener {
            
            override fun onReadyForSpeech(params: Bundle?) {
                _state.value = SpeechRecognitionState.Listening
            }
            
            override fun onBeginningOfSpeech() {
                // Benutzer hat angefangen zu sprechen
            }
            
            override fun onRmsChanged(rmsdB: Float) {
                // Lautstärke-Änderung (für Animation)
            }
            
            override fun onBufferReceived(buffer: ByteArray?) {
                // Audio-Buffer empfangen
            }
            
            override fun onEndOfSpeech() {
                _state.value = SpeechRecognitionState.Processing
            }
            
            override fun onError(error: Int) {
                val message = getErrorMessage(error)
                _state.value = SpeechRecognitionState.Error(
                    message = message,
                    errorCode = error
                )
            }
            
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                
                _state.value = SpeechRecognitionState.Result(
                    text = text,
                    isPartial = false
                )
            }
            
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                
                _partialResult.value = text
                
                _state.value = SpeechRecognitionState.Result(
                    text = text,
                    isPartial = true
                )
            }
            
            override fun onEvent(eventType: Int, params: Bundle?) {
                // Zusätzliche Events
            }
        }
    }
    
    /**
     * Gibt eine lesbare Fehlermeldung zurück.
     */
    private fun getErrorMessage(errorCode: Int): String {
        return when (errorCode) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio-Aufnahme fehlgeschlagen"
            SpeechRecognizer.ERROR_CLIENT -> "Client-Fehler"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Keine Mikrofon-Berechtigung"
            SpeechRecognizer.ERROR_NETWORK -> "Netzwerkfehler"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Netzwerk-Timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> "Keine Sprache erkannt"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Spracherkennung beschäftigt"
            SpeechRecognizer.ERROR_SERVER -> "Server-Fehler"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Keine Spracheingabe erkannt"
            else -> "Unbekannter Fehler ($errorCode)"
        }
    }
    
    // MARK: - Companion
    
    companion object {
        /**
         * Timeout für Spracherkennung in Millisekunden.
         */
        const val SPEECH_TIMEOUT_MS = 60_000L // 60 Sekunden
    }
}
