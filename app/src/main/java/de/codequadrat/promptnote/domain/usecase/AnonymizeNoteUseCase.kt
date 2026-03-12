/**
 * AnonymizeNoteUseCase.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Use Case fuer die Anonymisierung einer Notiz.
 * Orchestriert PII-Detection und erstellt anonymisierten Digest.
 *
 * Flow:
 * 1. Empfange Note
 * 2. Extrahiere Text (Title + Body)
 * 3. Erkenne PII mit PIIDetector
 * 4. Erstelle AnonymizedDigest
 * 5. Speichere PIIMap lokal (optional)
 */

package de.codequadrat.promptnote.domain.usecase

import android.content.Context
import de.codequadrat.promptnote.data.local.database.PIIMapDao
import de.codequadrat.promptnote.data.local.database.PIIMapEntity
import de.codequadrat.promptnote.domain.model.AnonymizedDigest
import de.codequadrat.promptnote.domain.model.Note
import de.codequadrat.promptnote.domain.model.PIIMapping
import de.codequadrat.promptnote.utils.PIIDetectionResult
import de.codequadrat.promptnote.utils.PIIDetector

// MARK: - AnonymizeNoteResult
/**
 * Ergebnis der Notiz-Anonymisierung.
 */
sealed class AnonymizeNoteResult {
    /**
     * Erfolgreiche Anonymisierung.
     *
     * @property digest Anonymisierter Digest
     * @property piiCount Anzahl erkannter PII-Elemente
     * @property mappings Liste der PII-Mappings (fuer lokale Speicherung)
     */
    data class Success(
        val digest: AnonymizedDigest,
        val piiCount: Int,
        val mappings: List<PIIMapping>
    ) : AnonymizeNoteResult()
    
    /**
     * Fehler bei der Anonymisierung.
     */
    data class Error(val message: String) : AnonymizeNoteResult()
    
    /**
     * Notiz hat zu wenig Inhalt.
     */
    data object InsufficientContent : AnonymizeNoteResult()
}

// MARK: - AnonymizeNoteUseCase
/**
 * Use Case fuer die  Anonymisierung einer Notiz.
 *
 * @property context Application Context fuer PIIDetector
 * @property piiMapDao Optional: DAO fuer PIIMap Speicherung
 */
class AnonymizeNoteUseCase(
    private val context: Context,
    private val piiMapDao: PIIMapDao? = null
) {
    
    private val piiDetector = PIIDetector.getInstance(context)
    
    // =========================================================================
    // MARK: - Execute
    // =========================================================================
    
    /**
     * Fuehrt die Anonymisierung einer Notiz aus.
     *
     * @param note Die zu anonymisierende Notiz
     * @param saveMappings Ob PIIMap lokal gespeichert werden soll
     * @return AnonymizeNoteResult mit Digest oder Fehler
     */
    suspend fun execute(
        note: Note,
        saveMappings: Boolean = true
    ): AnonymizeNoteResult {
        
        // Pruefe minimalen Inhalt
        if (!hasMinimalContent(note)) {
            return AnonymizeNoteResult.InsufficientContent
        }
        
        return try {
            // Kombiniere Title und Body fuer Analyse
            val fullText = buildFullText(note)
            
            // Erkenne und anonymisiere PII
            val piiResult = piiDetector.detectAndAnonymize(
                noteId = note.id,
                text = fullText
            )
            
            // Erstelle Digest
            val digest = createDigest(note, piiResult)
            
            // Speichere PIIMap wenn gewuenscht
            if (saveMappings && piiResult.hasPII && piiMapDao != null) {
                savePIIMappings(piiResult.mappings)
            }
            
            AnonymizeNoteResult.Success(
                digest = digest,
                piiCount = piiResult.detectedCount,
                mappings = piiResult.mappings
            )
            
        } catch (e: Exception) {
            AnonymizeNoteResult.Error(
                message = "Anonymisierung fehlgeschlagen: ${e.localizedMessage}"
            )
        }
    }
    
    // =========================================================================
    // MARK: - Helper Functions
    // =========================================================================
    
    /**
     * Prueft ob die Notiz minimalen Inhalt hat.
     */
    private fun hasMinimalContent(note: Note): Boolean {
        val textLength = (note.title?.length ?: 0) + note.body.length
        val bulletCount = note.body.lines().count { it.trimStart().startsWith("•") }
        
        return textLength >= AnonymizedDigest.MIN_CONTENT_LENGTH || 
               bulletCount >= AnonymizedDigest.MIN_BULLET_COUNT
    }
    
    /**
     * Kombiniert Title und Body fuer Analyse.
     */
    private fun buildFullText(note: Note): String {
        return buildString {
            note.title?.let { 
                append(it)
                append("\n\n")
            }
            append(note.body)
        }
    }
    
    /**
     * Erstellt AnonymizedDigest aus Note und PII-Ergebnis.
     */
    private fun createDigest(note: Note, piiResult: PIIDetectionResult): AnonymizedDigest {
        // Extrahiere anonymisierten Title
        val anonymizedTitle = note.title?.let { title ->
            // Finde anonymisierten Title im Gesamttext
            val titleEnd = title.length
            if (piiResult.anonymizedText.length >= titleEnd) {
                extractAnonymizedTitle(piiResult.anonymizedText, title)
            } else {
                title
            }
        }
        
        // Extrahiere anonymisierten Body
        val anonymizedBody = if (note.title != null) {
            // Body beginnt nach Title + 2 Newlines
            val bodyStart = (note.title?.length ?: 0) + 2
            if (piiResult.anonymizedText.length > bodyStart) {
                piiResult.anonymizedText.substring(bodyStart)
            } else {
                piiResult.anonymizedText
            }
        } else {
            piiResult.anonymizedText
        }
        
        // Extrahiere Key Points (erste 3 Saetze oder Bullets)
        val keyPoints = extractKeyPoints(anonymizedBody)
        
        // Extrahiere Checklist Items (Bullets mit [ ] oder [x])
        val checklistItems = extractChecklistItems(anonymizedBody)
        
        // Berechne Statistiken
        val wordCount = anonymizedBody.split(Regex("\\s+")).size
        val bulletCount = anonymizedBody.lines().count { it.trimStart().startsWith("•") }
        
        return AnonymizedDigest(
            noteId = note.id,
            anonymizedTitle = anonymizedTitle,
            anonymizedBody = anonymizedBody,
            keyPoints = keyPoints,
            checklistItems = checklistItems,
            tags = note.tags.map { it.name },
            mood = note.mood,
            hasDeadline = note.reminderAt != null,
            wordCount = wordCount,
            bulletCount = bulletCount
        )
    }
    
    /**
     * Extrahiert anonymisierten Title aus Gesamttext.
     */
    private fun extractAnonymizedTitle(fullText: String, originalTitle: String): String {
        // Suche nach erstem Newline
        val newlineIndex = fullText.indexOf("\n")
        return if (newlineIndex > 0) {
            fullText.substring(0, newlineIndex)
        } else if (fullText.length >= originalTitle.length) {
            fullText.substring(0, originalTitle.length)
        } else {
            fullText
        }
    }
    
    /**
     * Extrahiert Key Points aus dem Body.
     */
    private fun extractKeyPoints(body: String): List<String> {
        val lines = body.lines().filter { it.isNotBlank() }
        
        // Prioritaet: Bullets > Saetze
        val bullets = lines.filter { it.trimStart().startsWith("•") }
        if (bullets.isNotEmpty()) {
            return bullets.take(5).map { it.trim().removePrefix("•").trim() }
        }
        
        // Fallback: Erste Saetze
        val sentences = body.split(Regex("[.!?]"))
            .map { it.trim() }
            .filter { it.length > 10 }
        
        return sentences.take(5)
    }
    
    /**
     * Extrahiert Checklist Items aus dem Body.
     */
    private fun extractChecklistItems(body: String): List<String> {
        val checkboxPattern = Regex("\\[([ x])\\]\\s*(.+)")
        
        return body.lines()
            .mapNotNull { line ->
                checkboxPattern.find(line.trim())?.let { match ->
                    val isChecked = match.groupValues[1] == "x"
                    val text = match.groupValues[2].trim()
                    if (!isChecked) text else null // Nur offene Items
                }
            }
            .take(5)
    }
    
    /**
     * Speichert PIIMappings in der Datenbank.
     */
    private suspend fun savePIIMappings(mappings: List<PIIMapping>) {
        val entities = mappings.map { PIIMapEntity.fromDomainModel(it) }
        piiMapDao?.insertAll(entities)
    }
    
    // =========================================================================
    // MARK: - Companion Object
    // =========================================================================
    
    companion object {
        /**
         * Erstellt eine Instanz des Use Cases.
         */
        fun create(context: Context, piiMapDao: PIIMapDao? = null): AnonymizeNoteUseCase {
            return AnonymizeNoteUseCase(context, piiMapDao)
        }
    }
}
