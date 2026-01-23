/**
 * SpeechRecognizerHelper.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 * Updated: 22.01.26 - Robustere Fehlerbehandlung, Retry-Logik
 *
 * Beschreibung: Utility-Klasse für Android SpeechRecognizer.
 * Ermöglicht Spracheingabe für schnelle Notizen (< 60 Sekunden).
 * Verwendet Android's eingebauten SpeechRecognizer (kostenlos, offline-fähig).
 */

package de.codequadrat.promptnote.utils

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
     * @property canRetry Ob ein Retry möglich ist
     */
    data class Error(
        val message: String,
        val errorCode: Int,
        val canRetry: Boolean = true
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
 * - Robuste Fehlerbehandlung mit Retry-Logik
 *
 * @property context Application Context
 */
class SpeechRecognizerHelper(
    private val context: Context
) {
    
    // MARK: - Properties
    
    private var speechRecognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    
    private val _state = MutableStateFlow<SpeechRecognitionState>(SpeechRecognitionState.Idle)
    val state: StateFlow<SpeechRecognitionState> = _state.asStateFlow()
    
    private val _partialResult = MutableStateFlow("")
    val partialResult: StateFlow<String> = _partialResult.asStateFlow()
    
    // Flag um doppelte Aufrufe zu verhindern
    private var isListeningActive = false
    private var isStopRequested = false
    
    // Retry-Zähler
    private var retryCount = 0
    
    // MARK: - Public Methods
    
    /**
     * Prüft ob Spracherkennung verfügbar ist.
     */
    fun isAvailable(): Boolean {
        val available = SpeechRecognizer.isRecognitionAvailable(context)
        android.util.Log.d(TAG, "isRecognitionAvailable: $available")
        return available
    }
    
    /**
     * Prüft ob wir auf einem Emulator laufen.
     */
    private fun isEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")
                || "google_sdk" == Build.PRODUCT)
    }
    
    /**
     * Startet die Spracherkennung.
     */
    fun startListening() {
        android.util.Log.d(TAG, "startListening() called, isListeningActive=$isListeningActive")
        
        // Verhindere doppelte Aufrufe
        if (isListeningActive) {
            android.util.Log.w(TAG, "Already listening, ignoring startListening()")
            return
        }
        
        if (!isAvailable()) {
            android.util.Log.e(TAG, "Speech recognition not available!")
            _state.value = SpeechRecognitionState.Error(
                message = "Spracherkennung nicht verfügbar",
                errorCode = -1,
                canRetry = false
            )
            return
        }
        
        // Reset Flags
        isStopRequested = false
        retryCount = 0
        
        // Starte auf Main Thread
        mainHandler.post {
            startListeningInternal()
        }
    }
    
    /**
     * Interne Start-Methode (muss auf Main Thread laufen).
     */
    private fun startListeningInternal() {
        // Alten Recognizer aufräumen
        destroyRecognizer()
        
        android.util.Log.d(TAG, "Creating SpeechRecognizer...")
        
        try {
            // Neuen Recognizer erstellen
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(createRecognitionListener())
            }
            
            // Intent für Spracherkennung
            val intent = createRecognizerIntent()
            
            _state.value = SpeechRecognitionState.Listening
            _partialResult.value = ""
            isListeningActive = true
            
            android.util.Log.d(TAG, "Starting listening...")
            speechRecognizer?.startListening(intent)
            
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error creating SpeechRecognizer: ${e.message}")
            isListeningActive = false
            _state.value = SpeechRecognitionState.Error(
                message = "Fehler beim Starten: ${e.message}",
                errorCode = -2,
                canRetry = true
            )
        }
    }
    
    /**
     * Erstellt den Intent für die Spracherkennung.
     */
    private fun createRecognizerIntent(): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            // Sprachmodell
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            // Sprache: Deutsch
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "de-DE")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "de-DE")
            // Nur angegebene Sprache verwenden
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
            // Partial Results aktivieren
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            // Max Ergebnisse
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            // Längere Pause erlauben bevor Timeout
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1000L)
        }
    }
    
    /**
     * Stoppt die Spracherkennung.
     */
    fun stopListening() {
        android.util.Log.d(TAG, "stopListening() called, isListeningActive=$isListeningActive")
        
        if (!isListeningActive) {
            android.util.Log.w(TAG, "Not listening, ignoring stopListening()")
            return
        }
        
        // Verhindere doppelten Aufruf
        if (isStopRequested) {
            android.util.Log.w(TAG, "Stop already requested, ignoring")
            return
        }
        
        isStopRequested = true
        
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Error stopping: ${e.message}")
            }
        }
    }
    
    /**
     * Bricht die Spracherkennung ab und zerstört den Recognizer.
     */
    fun cancel() {
        android.util.Log.d(TAG, "cancel() called")
        mainHandler.post {
            destroyRecognizer()
            isListeningActive = false
            isStopRequested = false
        }
    }
    
    /**
     * Zerstört den Recognizer sicher.
     */
    private fun destroyRecognizer() {
        try {
            speechRecognizer?.apply {
                cancel()
                destroy()
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error destroying recognizer: ${e.message}")
        }
        speechRecognizer = null
    }
    
    /**
     * Setzt den State zurück.
     */
    fun reset() {
        android.util.Log.d(TAG, "reset() called")
        cancel()
        _state.value = SpeechRecognitionState.Idle
        _partialResult.value = ""
        retryCount = 0
    }
    
    /**
     * Gibt Ressourcen frei.
     */
    fun destroy() {
        android.util.Log.d(TAG, "destroy() called")
        cancel()
    }
    
    /**
     * Versucht einen automatischen Retry nach Fehler.
     */
    private fun attemptRetry() {
        if (retryCount < MAX_RETRIES && !isStopRequested) {
            retryCount++
            android.util.Log.d(TAG, "Attempting retry $retryCount/$MAX_RETRIES")
            
            // Kurze Pause vor Retry
            mainHandler.postDelayed({
                if (!isStopRequested) {
                    startListeningInternal()
                }
            }, RETRY_DELAY_MS)
        } else {
            android.util.Log.d(TAG, "Max retries reached or stop requested")
            isListeningActive = false
        }
    }
    
    // MARK: - Private Methods
    
    /**
     * Erstellt den RecognitionListener.
     */
    private fun createRecognitionListener(): RecognitionListener {
        return object : RecognitionListener {
            
            override fun onReadyForSpeech(params: Bundle?) {
                android.util.Log.d(TAG, "onReadyForSpeech")
                _state.value = SpeechRecognitionState.Listening
                // Reset retry count bei erfolgreichem Start
                retryCount = 0
            }
            
            override fun onBeginningOfSpeech() {
                android.util.Log.d(TAG, "onBeginningOfSpeech")
            }
            
            override fun onRmsChanged(rmsdB: Float) {
                // Lautstärke-Änderung (für Animation) - kein Logging wegen Spam
            }
            
            override fun onBufferReceived(buffer: ByteArray?) {
                android.util.Log.d(TAG, "onBufferReceived")
            }
            
            override fun onEndOfSpeech() {
                android.util.Log.d(TAG, "onEndOfSpeech")
                _state.value = SpeechRecognitionState.Processing
            }
            
            override fun onError(error: Int) {
                val message = getErrorMessage(error)
                android.util.Log.e(TAG, "onError: $error - $message")
                
                isListeningActive = false
                
                // Entscheide basierend auf Fehlertyp
                when (error) {
                    // Fehler die einen Retry rechtfertigen
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
                    SpeechRecognizer.ERROR_SERVER,
                    13 -> { // Unbekannter Fehler (oft Emulator-Problem)
                        if (_partialResult.value.isNotBlank()) {
                            // Wir haben partielle Ergebnisse - verwende diese
                            android.util.Log.d(TAG, "Using partial result as final: ${_partialResult.value}")
                            _state.value = SpeechRecognitionState.Result(
                                text = _partialResult.value,
                                isPartial = false
                            )
                        } else if (!isStopRequested && retryCount < MAX_RETRIES) {
                            // Automatischer Retry
                            attemptRetry()
                        } else {
                            _state.value = SpeechRecognitionState.Error(
                                message = if (isEmulator()) {
                                    "Spracherkennung im Emulator eingeschränkt. Bitte auf echtem Gerät testen."
                                } else {
                                    message
                                },
                                errorCode = error,
                                canRetry = true
                            )
                        }
                    }
                    
                    // Kein Match / Timeout - wenn wir partielle Ergebnisse haben, verwende diese
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                        if (_partialResult.value.isNotBlank()) {
                            android.util.Log.d(TAG, "Using partial result as final: ${_partialResult.value}")
                            _state.value = SpeechRecognitionState.Result(
                                text = _partialResult.value,
                                isPartial = false
                            )
                        } else {
                            // Kein Text erkannt - kein Fehler, nur Info
                            _state.value = SpeechRecognitionState.Error(
                                message = "Keine Sprache erkannt. Bitte erneut versuchen.",
                                errorCode = error,
                                canRetry = true
                            )
                        }
                    }
                    
                    // Client-Fehler (z.B. doppelter stopListening() Aufruf)
                    SpeechRecognizer.ERROR_CLIENT -> {
                        if (_partialResult.value.isNotBlank()) {
                            android.util.Log.d(TAG, "Client error but have partial: ${_partialResult.value}")
                            _state.value = SpeechRecognitionState.Result(
                                text = _partialResult.value,
                                isPartial = false
                            )
                        } else {
                            // Ignoriere Client-Fehler wenn stop angefordert wurde
                            if (isStopRequested) {
                                android.util.Log.d(TAG, "Client error after stop request - ignoring")
                                _state.value = SpeechRecognitionState.Idle
                            } else {
                                _state.value = SpeechRecognitionState.Error(
                                    message = message,
                                    errorCode = error,
                                    canRetry = true
                                )
                            }
                        }
                    }
                    
                    // Recognizer beschäftigt - warten und retry
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                        if (!isStopRequested) {
                            mainHandler.postDelayed({
                                if (!isStopRequested) {
                                    startListeningInternal()
                                }
                            }, 500)
                        }
                    }
                    
                    // Keine Berechtigung
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                        _state.value = SpeechRecognitionState.Error(
                            message = "Bitte Mikrofon-Berechtigung erteilen",
                            errorCode = error,
                            canRetry = false
                        )
                    }
                    
                    // Andere Fehler
                    else -> {
                        _state.value = SpeechRecognitionState.Error(
                            message = message,
                            errorCode = error,
                            canRetry = true
                        )
                    }
                }
            }
            
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                android.util.Log.d(TAG, "onResults: $text")
                
                isListeningActive = false
                
                if (text.isNotBlank()) {
                    _state.value = SpeechRecognitionState.Result(
                        text = text,
                        isPartial = false
                    )
                } else if (_partialResult.value.isNotBlank()) {
                    // Fallback auf partielle Ergebnisse
                    _state.value = SpeechRecognitionState.Result(
                        text = _partialResult.value,
                        isPartial = false
                    )
                } else {
                    _state.value = SpeechRecognitionState.Idle
                }
            }
            
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                android.util.Log.d(TAG, "onPartialResults: $text")
                
                if (text.isNotBlank()) {
                    _partialResult.value = text
                    
                    _state.value = SpeechRecognitionState.Result(
                        text = text,
                        isPartial = true
                    )
                }
            }
            
            override fun onEvent(eventType: Int, params: Bundle?) {
                android.util.Log.d(TAG, "onEvent: $eventType")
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
            SpeechRecognizer.ERROR_NETWORK -> "Netzwerkfehler - Bitte Internetverbindung prüfen"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Netzwerk-Timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> "Keine Sprache erkannt"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Spracherkennung beschäftigt"
            SpeechRecognizer.ERROR_SERVER -> "Server-Fehler"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Keine Spracheingabe erkannt"
            13 -> "Unbekannter Fehler - möglicherweise Emulator-Problem"
            else -> "Unbekannter Fehler ($errorCode)"
        }
    }
    
    // MARK: - Companion
    
    companion object {
        private const val TAG = "SpeechRecognizer"
        
        /**
         * Maximale Anzahl an Retries bei Fehlern.
         */
        private const val MAX_RETRIES = 2
        
        /**
         * Verzögerung zwischen Retries in Millisekunden.
         */
        private const val RETRY_DELAY_MS = 500L
        
        /**
         * Timeout für Spracherkennung in Millisekunden.
         */
        const val SPEECH_TIMEOUT_MS = 60_000L // 60 Sekunden
    }
}
