/**
 * PIIMapEntity.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Room Entity fuer lokale PII-Speicherung.
 * WICHTIG: Diese Daten werden NUR lokal gespeichert und NIE an externe APIs gesendet!
 * Dient zur Re-Hydrierung von Platzhaltern in der UI.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import de.codequadrat.promptnote.domain.model.PIIMapping
import de.codequadrat.promptnote.domain.model.PIIPlaceholder

// MARK: - PIIMapEntity
/**
 * Lokale Speicherung von PII-Platzhalter-Mappings.
 *
 * PRIVACY:
 * - Wird NUR lokal auf dem Geraet gespeichert
 * - Wird NIE an OpenAI oder andere externe Services gesendet
 * - Wird automatisch geloescht wenn die Notiz geloescht wird (CASCADE)
 *
 * Beispiel:
 * - placeholder: "[PERSON_1]"
 * - originalValue: "Max Mustermann"
 * - type: "PERSON"
 */
@Entity(
    tableName = "pii_map",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["note_id"]),
        Index(value = ["note_id", "placeholder"], unique = true)
    ]
)
data class PIIMapEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "note_id")
    val noteId: Long,
    
    @ColumnInfo(name = "placeholder")
    val placeholder: String,  // z.B. "[PERSON_1]"
    
    @ColumnInfo(name = "original_value")
    val originalValue: String,  // z.B. "Max Mustermann"
    
    @ColumnInfo(name = "type")
    val type: String,  // PIIPlaceholder.name
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
) {
    
    // MARK: - Conversion to Domain Model
    
    /**
     * Konvertiert Entity zu Domain Model.
     */
    fun toDomainModel(): PIIMapping {
        return PIIMapping(
            noteId = noteId,
            placeholder = placeholder,
            originalValue = originalValue,
            type = PIIPlaceholder.entries.find { it.name == type } ?: PIIPlaceholder.ID
        )
    }
    
    // MARK: - Companion Object
    
    companion object {
        /**
         * Erstellt Entity aus Domain Model.
         */
        fun fromDomainModel(mapping: PIIMapping): PIIMapEntity {
            return PIIMapEntity(
                noteId = mapping.noteId,
                placeholder = mapping.placeholder,
                originalValue = mapping.originalValue,
                type = mapping.type.name
            )
        }
    }
}

// MARK: - PIIMapDao
@Dao
interface PIIMapDao {
    
    // =========================================================================
    // MARK: - Insert Operations
    // =========================================================================
    
    /**
     * Fuegt ein neues Mapping ein.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mapping: PIIMapEntity): Long
    
    /**
     * Fuegt mehrere Mappings ein.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mappings: List<PIIMapEntity>)
    
    // =========================================================================
    // MARK: - Query Operations
    // =========================================================================
    
    /**
     * Holt alle Mappings fuer eine Notiz.
     */
    @Query("SELECT * FROM pii_map WHERE note_id = :noteId")
    suspend fun getAllForNote(noteId: Long): List<PIIMapEntity>
    
    /**
     * Holt ein spezifisches Mapping anhand des Platzhalters.
     */
    @Query("SELECT * FROM pii_map WHERE note_id = :noteId AND placeholder = :placeholder")
    suspend fun getByPlaceholder(noteId: Long, placeholder: String): PIIMapEntity?
    
    /**
     * Holt den Originalwert fuer einen Platzhalter.
     */
    @Query("SELECT original_value FROM pii_map WHERE note_id = :noteId AND placeholder = :placeholder")
    suspend fun getOriginalValue(noteId: Long, placeholder: String): String?
    
    // =========================================================================
    // MARK: - Delete Operations
    // =========================================================================
    
    /**
     * Loescht ein Mapping.
     */
    @Delete
    suspend fun delete(mapping: PIIMapEntity)
    
    /**
     * Loescht alle Mappings fuer eine Notiz.
     */
    @Query("DELETE FROM pii_map WHERE note_id = :noteId")
    suspend fun deleteAllForNote(noteId: Long)
    
    /**
     * Loescht alle Mappings (fuer Reset/Testing).
     */
    @Query("DELETE FROM pii_map")
    suspend fun deleteAll()
    
    // =========================================================================
    // MARK: - Utility Operations
    // =========================================================================
    
    /**
     * Zaehlt Mappings fuer eine Notiz.
     */
    @Query("SELECT COUNT(*) FROM pii_map WHERE note_id = :noteId")
    suspend fun countForNote(noteId: Long): Int
    
    /**
     * Prueft ob ein Platzhalter existiert.
     */
    @Query("SELECT EXISTS(SELECT 1 FROM pii_map WHERE note_id = :noteId AND placeholder = :placeholder)")
    suspend fun exists(noteId: Long, placeholder: String): Boolean
}
