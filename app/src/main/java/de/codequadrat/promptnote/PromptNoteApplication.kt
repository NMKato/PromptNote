/**
 * PromptNoteApplication.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Application-Klasse für PromptNote.
 * Initialisiert globale Abhängigkeiten wie Database und DataStore.
 */

package de.codequadrat.promptnote

import android.app.Application

// MARK: - Application Class
/**
 * Haupt-Application-Klasse für PromptNote.
 * Wird beim App-Start als erstes initialisiert.
 */
class PromptNoteApplication : Application() {

    // MARK: - Lifecycle
    override fun onCreate() {
        super.onCreate()
        
        // Initialisierungen werden hier später hinzugefügt:
        // - Database
        // - DataStore
        // - Notification Channel
    }
}
