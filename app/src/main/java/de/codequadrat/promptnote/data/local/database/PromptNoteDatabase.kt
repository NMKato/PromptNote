/**
 * PromptNoteDatabase.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 21.01.26 - AI Suggestions Support (Version 2)
 *
 * Beschreibung: Room Database Klasse fuer PromptNote.
 * Zentrale Database-Instanz mit allen Entities und DAOs.
 */

package de.codequadrat.promptnote.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// MARK: - PromptNoteDatabase
/**
 * Room Database fuer PromptNote.
 *
 * Entities:
 * - NoteEntity: Notizen
 * - TagEntity: Tags
 * - NoteTagCrossRef: Many-to-Many Verknuepfung Note-Tag
 * - SuggestionEntity: AI-generierte Suggestions (NEU v2)
 * - PIIMapEntity: Lokale PII-Mappings (NEU v2)
 * - LearningWeightsEntity: Learning Loop Weights (NEU v2)
 * - SuggestionRequestEntity: Request Tracking (NEU v2)
 *
 * Version: 2 (AI Suggestions Support)
 */
@Database(
    entities = [
        NoteEntity::class,
        TagEntity::class,
        NoteTagCrossRef::class,
        SuggestionEntity::class,
        PIIMapEntity::class,
        LearningWeightsEntity::class,
        SuggestionRequestEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class PromptNoteDatabase : RoomDatabase() {

    // =========================================================================
    // MARK: - DAOs
    // =========================================================================

    /**
     * DAO fuer Notizen-Operationen.
     */
    abstract fun noteDao(): NoteDao

    /**
     * DAO fuer Tag-Operationen.
     */
    abstract fun tagDao(): TagDao

    /**
     * DAO fuer Suggestion-Operationen.
     */
    abstract fun suggestionDao(): SuggestionDao

    /**
     * DAO fuer PII-Map-Operationen (lokal only).
     */
    abstract fun piiMapDao(): PIIMapDao

    /**
     * DAO fuer Learning Weights.
     */
    abstract fun learningWeightsDao(): LearningWeightsDao

    /**
     * DAO fuer Suggestion Request Tracking.
     */
    abstract fun suggestionRequestDao(): SuggestionRequestDao

    // =========================================================================
    // MARK: - Companion Object (Singleton)
    // =========================================================================

    companion object {
        private const val DATABASE_NAME = "promptnote_database"

        @Volatile
        private var INSTANCE: PromptNoteDatabase? = null

        /**
         * Gibt die Database-Instanz zurueck (Singleton).
         *
         * @param context Application Context
         * @return Die Database-Instanz
         */
        fun getInstance(context: Context): PromptNoteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PromptNoteDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()

                INSTANCE = instance
                instance
            }
        }

        /**
         * Schliesst die Database-Verbindung.
         * Sollte nur beim App-Shutdown aufgerufen werden.
         */
        fun closeDatabase() {
            INSTANCE?.close()
            INSTANCE = null
        }

        // =====================================================================
        // MARK: - Migrations
        // =====================================================================

        /**
         * Migration von Version 1 zu Version 2.
         * Fuegt AI Suggestions Support hinzu.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // MARK: - Create suggestions table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS suggestions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        note_id INTEGER NOT NULL,
                        type TEXT NOT NULL,
                        title TEXT NOT NULL,
                        suggestion TEXT NOT NULL,
                        why TEXT NOT NULL,
                        effort TEXT NOT NULL,
                        next_step TEXT NOT NULL,
                        prompt_text TEXT NOT NULL,
                        prompt_version TEXT NOT NULL,
                        prompt_hash TEXT NOT NULL,
                        status TEXT NOT NULL,
                        reject_reason_code TEXT,
                        note_mood TEXT NOT NULL,
                        current_mood TEXT NOT NULL,
                        stress_budget INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE
                    )
                """.trimIndent())

                // Indices fuer suggestions
                db.execSQL("CREATE INDEX IF NOT EXISTS index_suggestions_note_id ON suggestions(note_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_suggestions_status ON suggestions(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_suggestions_created_at ON suggestions(created_at)")

                // MARK: - Create pii_map table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS pii_map (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        note_id INTEGER NOT NULL,
                        placeholder TEXT NOT NULL,
                        original_value TEXT NOT NULL,
                        type TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE
                    )
                """.trimIndent())

                // Indices fuer pii_map
                db.execSQL("CREATE INDEX IF NOT EXISTS index_pii_map_note_id ON pii_map(note_id)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_pii_map_note_id_placeholder ON pii_map(note_id, placeholder)")

                // MARK: - Create learning_weights table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS learning_weights (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        mood TEXT NOT NULL,
                        type TEXT NOT NULL,
                        weight REAL NOT NULL DEFAULT 0,
                        accept_count INTEGER NOT NULL DEFAULT 0,
                        reject_count INTEGER NOT NULL DEFAULT 0,
                        ignore_count INTEGER NOT NULL DEFAULT 0,
                        updated_at INTEGER NOT NULL
                    )
                """.trimIndent())

                // Index fuer learning_weights
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_learning_weights_mood_type ON learning_weights(mood, type)")

                // MARK: - Create suggestion_requests table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS suggestion_requests (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        note_id INTEGER NOT NULL,
                        trigger TEXT NOT NULL,
                        status TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        started_at INTEGER,
                        finished_at INTEGER,
                        error_message TEXT,
                        suggestions_count INTEGER NOT NULL DEFAULT 0,
                        FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE
                    )
                """.trimIndent())

                // Indices fuer suggestion_requests
                db.execSQL("CREATE INDEX IF NOT EXISTS index_suggestion_requests_note_id ON suggestion_requests(note_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_suggestion_requests_status ON suggestion_requests(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_suggestion_requests_created_at ON suggestion_requests(created_at)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN isCompleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN completedAt INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_isCompleted ON notes(isCompleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notes_completedAt ON notes(completedAt)")
            }
        }
    }
}
