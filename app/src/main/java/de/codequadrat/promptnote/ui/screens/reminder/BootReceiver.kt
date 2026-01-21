/**
 * BootReceiver.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung:
 * - Wird nach Geraete-Neustart ausgeloest
 * - Plant alle aktiven Reminder neu
 * - Verwendet Room Database um Notizen mit Reminder zu laden
 *
 * Wichtig:
 * - Benoetigt RECEIVE_BOOT_COMPLETED Permission
 * - Muss im Manifest registriert sein
 */

package de.codequadrat.promptnote.ui.screens.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import de.codequadrat.promptnote.data.local.database.PromptNoteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class BootReceiver : BroadcastReceiver() {
    
    // Eigener Scope fuer Background-Arbeit
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        
        Log.d("BootReceiver", "Device booted - rescheduling reminders")
        
        // Async: Alle Reminder neu planen
        val pendingResult = goAsync()
        
        scope.launch {
            try {
                rescheduleAllReminders(context)
            } catch (e: Exception) {
                Log.e("BootReceiver", "Failed to reschedule: ${e.message}")
            } finally {
                pendingResult.finish()
            }
        }
    }
    
    /**
     * Laedt alle Notizen mit aktivem Reminder und plant sie neu.
     */
    private suspend fun rescheduleAllReminders(context: Context) {
        val database = PromptNoteDatabase.getInstance(context)
        val noteDao = database.noteDao()
        
        // Alle Notizen mit Reminder in der Zukunft
        val currentTimeMillis = System.currentTimeMillis()
        
        // Direkte Query ohne Flow (einmalig)
        val notesWithReminders = noteDao.getNotesWithActiveRemindersOnce(currentTimeMillis)
        
        Log.d("BootReceiver", "Found ${notesWithReminders.size} active reminders")
        
        notesWithReminders.forEach { noteWithTags ->
            val note = noteWithTags.note
            val reminderAtMillis = note.reminderAt ?: return@forEach
            
            // Millis -> LocalDateTime
            val reminderAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(reminderAtMillis),
                ZoneId.systemDefault()
            )
            
            // Nur wenn in der Zukunft
            if (reminderAt.isAfter(LocalDateTime.now())) {
                Log.d("BootReceiver", "Rescheduling reminder for noteId=${note.id} at $reminderAt")
                
                ReminderScheduler.schedule(
                    context = context,
                    noteId = note.id,
                    reminderAt = reminderAt,
                    title = note.title,
                    body = note.body
                )
            }
        }
    }
}
