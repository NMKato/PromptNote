/**
 * LearningWeightsEntity.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Room Entity fuer Learning Loop Weights.
 * Speichert Mood-spezifische Praeferenzen fuer Suggestion-Typen.
 * 
 * Learning Loop:
 * - Accept: weight += 1
 * - Reject: weight -= 1
 * - Ignore: weight -= 0.2
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// MARK: - LearningWeightsEntity
/**
 * Speichert Learning Weights pro Mood und SuggestionType.
 *
 * Beispiel:
 * - mood: "STRESSED"
 * - type: "low_effort_win"
 * - weight: 3.4 (positiv = bevorzugt)
 *
 * Bei Suggestion-Generierung:
 * - Hohe Weights = preferred_types
 * - Niedrige/Negative Weights = avoid_types
 */
@Entity(
    tableName = "learning_weights",
    indices = [
        Index(value = ["mood", "type"], unique = true)
    ]
)
data class LearningWeightsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "mood")
    val mood: String,  // Mood.name
    
    @ColumnInfo(name = "type")
    val type: String,  // SuggestionType.apiValue
    
    @ColumnInfo(name = "weight")
    val weight: Float = 0f,
    
    @ColumnInfo(name = "accept_count")
    val acceptCount: Int = 0,
    
    @ColumnInfo(name = "reject_count")
    val rejectCount: Int = 0,
    
    @ColumnInfo(name = "ignore_count")
    val ignoreCount: Int = 0,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

// MARK: - LearningWeightsDao
@Dao
interface LearningWeightsDao {
    
    // =========================================================================
    // MARK: - Query Operations
    // =========================================================================
    
    /**
     * Holt alle Weights fuer einen Mood.
     */
    @Query("SELECT * FROM learning_weights WHERE mood = :mood ORDER BY weight DESC")
    suspend fun getAllForMood(mood: String): List<LearningWeightsEntity>
    
    /**
     * Holt alle Weights als Flow.
     */
    @Query("SELECT * FROM learning_weights ORDER BY mood, weight DESC")
    fun getAllFlow(): Flow<List<LearningWeightsEntity>>
    
    /**
     * Holt Weight fuer spezifische Mood-Type Kombination.
     */
    @Query("SELECT * FROM learning_weights WHERE mood = :mood AND type = :type")
    suspend fun get(mood: String, type: String): LearningWeightsEntity?
    
    /**
     * Holt Top-N bevorzugte Typen fuer einen Mood.
     */
    @Query("SELECT type FROM learning_weights WHERE mood = :mood AND weight > 0 ORDER BY weight DESC LIMIT :limit")
    suspend fun getPreferredTypes(mood: String, limit: Int = 3): List<String>
    
    /**
     * Holt zu vermeidende Typen fuer einen Mood (negative Weights).
     */
    @Query("SELECT type FROM learning_weights WHERE mood = :mood AND weight < 0 ORDER BY weight ASC LIMIT :limit")
    suspend fun getAvoidTypes(mood: String, limit: Int = 2): List<String>
    
    // =========================================================================
    // MARK: - Insert/Update Operations
    // =========================================================================
    
    /**
     * Fuegt neuen Weight-Eintrag ein oder ersetzt existierenden.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(weight: LearningWeightsEntity)
    
    /**
     * Erhoeht Weight bei Accept (+1).
     */
    @Query("""
        UPDATE learning_weights 
        SET weight = weight + 1, 
            accept_count = accept_count + 1,
            updated_at = :timestamp
        WHERE mood = :mood AND type = :type
    """)
    suspend fun incrementForAccept(mood: String, type: String, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Verringert Weight bei Reject (-1).
     */
    @Query("""
        UPDATE learning_weights 
        SET weight = weight - 1, 
            reject_count = reject_count + 1,
            updated_at = :timestamp
        WHERE mood = :mood AND type = :type
    """)
    suspend fun decrementForReject(mood: String, type: String, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Verringert Weight bei Ignore (-0.2).
     */
    @Query("""
        UPDATE learning_weights 
        SET weight = weight - 0.2, 
            ignore_count = ignore_count + 1,
            updated_at = :timestamp
        WHERE mood = :mood AND type = :type
    """)
    suspend fun decrementForIgnore(mood: String, type: String, timestamp: Long = System.currentTimeMillis())
    
    // =========================================================================
    // MARK: - Initialization
    // =========================================================================
    
    /**
     * Initialisiert alle Mood-Type Kombinationen mit neutralem Weight.
     * Wird beim ersten App-Start aufgerufen.
     */
    @Query("""
        INSERT OR IGNORE INTO learning_weights (mood, type, weight, accept_count, reject_count, ignore_count, updated_at)
        VALUES (:mood, :type, 0, 0, 0, 0, :timestamp)
    """)
    suspend fun initializeWeight(mood: String, type: String, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Prueft ob Weights initialisiert sind.
     */
    @Query("SELECT COUNT(*) FROM learning_weights")
    suspend fun count(): Int
    
    // =========================================================================
    // MARK: - Reset Operations
    // =========================================================================
    
    /**
     * Setzt alle Weights zurueck auf 0.
     */
    @Query("UPDATE learning_weights SET weight = 0, accept_count = 0, reject_count = 0, ignore_count = 0")
    suspend fun resetAll()
    
    /**
     * Loescht alle Weights (fuer Testing).
     */
    @Query("DELETE FROM learning_weights")
    suspend fun deleteAll()
}

// MARK: - LearningPreferences
/**
 * Aggregierte Learning Preferences fuer einen Mood.
 * Wird bei Suggestion-Generierung verwendet.
 */
data class LearningPreferences(
    val mood: String,
    val preferredTypes: List<String>,
    val avoidTypes: List<String>
) {
    /**
     * Konvertiert zu API-Format.
     */
    fun toApiFormat(): Map<String, List<String>> {
        return mapOf(
            "preferred_types" to preferredTypes,
            "avoid_types" to avoidTypes
        )
    }
    
    companion object {
        /**
         * Erstellt leere Preferences (fuer neue User).
         */
        fun empty(mood: String): LearningPreferences {
            return LearningPreferences(
                mood = mood,
                preferredTypes = emptyList(),
                avoidTypes = emptyList()
            )
        }
    }
}
