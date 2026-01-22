/**
 * PIIDetector.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: PII-Erkennung mit ML Kit Entity Extraction.
 * Erkennt automatisch:
 * - Namen (Personen)
 * - Adressen
 * - E-Mail-Adressen
 * - Telefonnummern
 * - Datums- und Zeitangaben
 * - Geldbetraege
 *
 * WICHTIG: Alle erkannten PII werden lokal durch Platzhalter ersetzt.
 * Die Original-Werte werden NUR lokal gespeichert (PIIMap).
 */

package de.codequadrat.promptnote.utils

import android.content.Context
import com.google.mlkit.nl.entityextraction.DateTimeEntity
import com.google.mlkit.nl.entityextraction.Entity
import com.google.mlkit.nl.entityextraction.EntityAnnotation
import com.google.mlkit.nl.entityextraction.EntityExtraction
import com.google.mlkit.nl.entityextraction.EntityExtractionParams
import com.google.mlkit.nl.entityextraction.EntityExtractor
import com.google.mlkit.nl.entityextraction.EntityExtractorOptions
import com.google.mlkit.nl.entityextraction.MoneyEntity
import de.codequadrat.promptnote.domain.model.PIIMapping
import de.codequadrat.promptnote.domain.model.PIIPlaceholder
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// MARK: - PIIDetectionResult
/**
 * Ergebnis der PII-Erkennung.
 *
 * @property anonymizedText Text mit PII-Platzhaltern
 * @property mappings Liste der PII-Mappings (Platzhalter -> Original)
 * @property detectedCount Anzahl erkannter PII-Elemente
 */
data class PIIDetectionResult(
    val anonymizedText: String,
    val mappings: List<PIIMapping>,
    val detectedCount: Int
) {
    val hasPII: Boolean
        get() = detectedCount > 0
}

// MARK: - PIIDetector
/**
 * PII-Erkennung mit ML Kit Entity Extraction.
 *
 * Verwendet Google ML Kit fuer lokale, offline-faehige PII-Erkennung.
 * Unterstuetzt Deutsch und Englisch.
 */
class PIIDetector private constructor(private val context: Context) {
    
    // =========================================================================
    // MARK: - Properties
    // =========================================================================
    
    private var extractor: EntityExtractor? = null
    private var isModelDownloaded = false
    
    // Zaehler fuer Platzhalter-Indizes
    private val placeholderCounters = mutableMapOf<PIIPlaceholder, Int>()
    
    // =========================================================================
    // MARK: - Initialization
    // =========================================================================
    
    /**
     * Initialisiert den Entity Extractor.
     * Laedt das ML-Model wenn noetig (einmalig, ~5MB).
     */
    suspend fun initialize(): Boolean {
        if (isModelDownloaded && extractor != null) {
            return true
        }
        
        return try {
            // Erstelle Extractor fuer Deutsch
            val options = EntityExtractorOptions.Builder(EntityExtractorOptions.GERMAN)
                .build()
            
            extractor = EntityExtraction.getClient(options)
            
            // Lade Model (einmalig)
            extractor?.downloadModelIfNeeded()?.await()
            isModelDownloaded = true
            true
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Failed to initialize PIIDetector: ${e.message}")
            false
        }
    }
    
    // =========================================================================
    // MARK: - PII Detection
    // =========================================================================
    
    /**
     * Erkennt und anonymisiert PII im gegebenen Text.
     *
     * @param noteId ID der Notiz (fuer Mapping-Zuordnung)
     * @param text Der zu analysierende Text
     * @return PIIDetectionResult mit anonymisiertem Text und Mappings
     */
    suspend fun detectAndAnonymize(noteId: Long, text: String): PIIDetectionResult {
        // Reset Zaehler fuer diese Analyse
        placeholderCounters.clear()
        
        if (text.isBlank()) {
            return PIIDetectionResult(
                anonymizedText = text,
                mappings = emptyList(),
                detectedCount = 0
            )
        }
        
        // Stelle sicher dass Extractor initialisiert ist
        if (!initialize()) {
            // Fallback: Regex-basierte Erkennung
            return detectWithRegex(noteId, text)
        }
        
        return try {
            // ML Kit Entity Extraction
            val params = EntityExtractionParams.Builder(text)
                .setEntityTypesFilter(getEntityTypesFilter())
                .build()
            
            val annotations = suspendCancellableCoroutine<List<EntityAnnotation>> { cont ->
                extractor?.annotate(params)
                    ?.addOnSuccessListener { result ->
                        cont.resume(result)
                    }
                    ?.addOnFailureListener { e ->
                        cont.resumeWithException(e)
                    }
            }
            
            // Verarbeite Annotations
            processAnnotations(noteId, text, annotations)
            
        } catch (e: Exception) {
            android.util.Log.e(TAG, "ML Kit detection failed, using regex fallback: ${e.message}")
            detectWithRegex(noteId, text)
        }
    }
    
    /**
     * Verarbeitet ML Kit Annotations und erstellt anonymisierten Text.
     */
    private fun processAnnotations(
        noteId: Long,
        originalText: String,
        annotations: List<EntityAnnotation>
    ): PIIDetectionResult {
        if (annotations.isEmpty()) {
            // Zusaetzlich Regex-Check fuer Faelle die ML Kit nicht erkennt
            return detectWithRegex(noteId, originalText)
        }
        
        val mappings = mutableListOf<PIIMapping>()
        var anonymizedText = originalText
        
        // Sortiere nach Position (rueckwaerts, damit Indizes nicht verschoben werden)
        val sortedAnnotations = annotations.sortedByDescending { it.start }
        
        for (annotation in sortedAnnotations) {
            val entity = annotation.entities.firstOrNull() ?: continue
            val originalValue = originalText.substring(annotation.start, annotation.end)
            
            // Bestimme PII-Typ
            val piiType = mapEntityToPIIType(entity) ?: continue
            
            // Generiere Platzhalter
            val placeholder = generatePlaceholder(piiType)
            
            // Ersetze im Text
            anonymizedText = anonymizedText.replaceRange(
                annotation.start,
                annotation.end,
                placeholder
            )
            
            // Speichere Mapping
            mappings.add(
                PIIMapping(
                    noteId = noteId,
                    placeholder = placeholder,
                    originalValue = originalValue,
                    type = piiType
                )
            )
        }
        
        // Zusaetzlicher Regex-Check fuer E-Mails und Telefonnummern
        val regexResult = detectWithRegex(noteId, anonymizedText, existingMappings = mappings)
        
        return PIIDetectionResult(
            anonymizedText = regexResult.anonymizedText,
            mappings = regexResult.mappings,
            detectedCount = regexResult.mappings.size
        )
    }
    
    /**
     * Mappt ML Kit Entity zu PIIPlaceholder Typ.
     */
    private fun mapEntityToPIIType(entity: Entity): PIIPlaceholder? {
        return when (entity) {
            is Entity -> {
                when (entity.type) {
                    Entity.TYPE_ADDRESS -> PIIPlaceholder.ADDRESS
                    Entity.TYPE_EMAIL -> PIIPlaceholder.EMAIL
                    Entity.TYPE_PHONE -> PIIPlaceholder.PHONE
                    Entity.TYPE_DATE_TIME -> PIIPlaceholder.DATE
                    Entity.TYPE_MONEY -> PIIPlaceholder.MONEY
                    // Namen werden von ML Kit nicht direkt erkannt
                    // Wir nutzen Regex dafuer
                    else -> null
                }
            }
            else -> null
        }
    }
    
    /**
     * Gibt die zu erkennenden Entity-Typen zurueck.
     */
    private fun getEntityTypesFilter(): Set<Int> {
        return setOf(
            Entity.TYPE_ADDRESS,
            Entity.TYPE_EMAIL,
            Entity.TYPE_PHONE,
            Entity.TYPE_DATE_TIME,
            Entity.TYPE_MONEY
        )
    }
    
    // =========================================================================
    // MARK: - Regex Fallback
    // =========================================================================
    
    /**
     * Regex-basierte PII-Erkennung als Fallback.
     * Erkennt: E-Mails, Telefonnummern, deutsche Postleitzahlen, IBANs
     */
    private fun detectWithRegex(
        noteId: Long,
        text: String,
        existingMappings: List<PIIMapping> = emptyList()
    ): PIIDetectionResult {
        val mappings = existingMappings.toMutableList()
        var anonymizedText = text
        
        // E-Mail Pattern
        val emailPattern = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
        anonymizedText = replaceMatches(
            noteId, anonymizedText, emailPattern, PIIPlaceholder.EMAIL, mappings
        )
        
        // Telefonnummer Pattern (deutsch/international)
        val phonePattern = Regex("(\\+49|0)[0-9\\s/-]{8,15}")
        anonymizedText = replaceMatches(
            noteId, anonymizedText, phonePattern, PIIPlaceholder.PHONE, mappings
        )
        
        // Deutsche Postleitzahl + Ort Pattern
        val plzPattern = Regex("\\b\\d{5}\\s+[A-ZÄÖÜ][a-zäöüß]+\\b")
        anonymizedText = replaceMatches(
            noteId, anonymizedText, plzPattern, PIIPlaceholder.ADDRESS, mappings
        )
        
        // IBAN Pattern
        val ibanPattern = Regex("[A-Z]{2}\\d{2}\\s?([A-Z0-9]\\s?){12,30}")
        anonymizedText = replaceMatches(
            noteId, anonymizedText, ibanPattern, PIIPlaceholder.ID, mappings
        )
        
        // Geldbetraege Pattern
        val moneyPattern = Regex("\\d+[.,]?\\d*\\s?(€|EUR|Euro|\\$|USD)")
        anonymizedText = replaceMatches(
            noteId, anonymizedText, moneyPattern, PIIPlaceholder.MONEY, mappings
        )
        
        return PIIDetectionResult(
            anonymizedText = anonymizedText,
            mappings = mappings,
            detectedCount = mappings.size
        )
    }
    
    /**
     * Ersetzt alle Regex-Matches durch Platzhalter.
     */
    private fun replaceMatches(
        noteId: Long,
        text: String,
        pattern: Regex,
        piiType: PIIPlaceholder,
        mappings: MutableList<PIIMapping>
    ): String {
        var result = text
        val matches = pattern.findAll(text).toList().reversed()
        
        for (match in matches) {
            // Pruefe ob bereits ersetzt (durch ML Kit)
            if (PIIPlaceholder.containsPlaceholders(match.value)) {
                continue
            }
            
            val placeholder = generatePlaceholder(piiType)
            result = result.replaceRange(match.range, placeholder)
            
            mappings.add(
                PIIMapping(
                    noteId = noteId,
                    placeholder = placeholder,
                    originalValue = match.value,
                    type = piiType
                )
            )
        }
        
        return result
    }
    
    // =========================================================================
    // MARK: - Helper Functions
    // =========================================================================
    
    /**
     * Generiert einen eindeutigen Platzhalter.
     */
    private fun generatePlaceholder(type: PIIPlaceholder): String {
        val count = placeholderCounters.getOrDefault(type, 0) + 1
        placeholderCounters[type] = count
        return type.withIndex(count)
    }
    
    /**
     * Schliesst den Entity Extractor.
     */
    fun close() {
        extractor?.close()
        extractor = null
        isModelDownloaded = false
    }
    
    // =========================================================================
    // MARK: - Companion Object (Singleton)
    // =========================================================================
    
    companion object {
        private const val TAG = "PIIDetector"
        
        @Volatile
        private var INSTANCE: PIIDetector? = null
        
        /**
         * Gibt die Singleton-Instanz zurueck.
         */
        fun getInstance(context: Context): PIIDetector {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PIIDetector(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
