/**
 * PromptNoteDatabase.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Room Database Klasse für PromptNote.
 * Zentrale Database-Instanz mit allen Entities und DAOs.
 */

package de.codequadrat.promptnote.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// MARK: - PromptNoteDatabase
/**
 * Room Database für PromptNote.
 *
 * Entities:
 * - NoteEntity: Notizen
 * - TagEntity: Tags
 * - NoteTagCrossRef: Many-to-Many Verknüpfung
 *
 * Version: 1 (Initial)
 */
@Database(
    entities = [
        NoteEntity::class,
        TagEntity::class,
        NoteTagCrossRef::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class PromptNoteDatabase : RoomDatabase() {
    
    // MARK: - DAOs
    
    /**
     * DAO für Notizen-Operationen.
     */
    abstract fun noteDao(): NoteDao
    
    /**
     * DAO für Tag-Operationen.
     */
    abstract fun tagDao(): TagDao
    
    // MARK: - Companion Object (Singleton)
    companion object {
        private const val DATABASE_NAME = "promptnote_database"
        
        @Volatile
        private var INSTANCE: PromptNoteDatabase? = null
        
        /**
         * Gibt die Database-Instanz zurück (Singleton).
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
                    .fallbackToDestructiveMigration()
                    .build()
                
                INSTANCE = instance
                instance
            }
        }
        
        /**
         * Schließt die Database-Verbindung.
         * Sollte nur beim App-Shutdown aufgerufen werden.
         */
        fun closeDatabase() {
            INSTANCE?.close()
            INSTANCE = null
        }
    }
}
