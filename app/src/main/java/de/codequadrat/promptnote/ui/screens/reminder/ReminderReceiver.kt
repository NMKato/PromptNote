/**
 * ReminderReceiver.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung:
 * - Wird vom AlarmManager ausgeloest
 * - Baut Notification-Inhalt aus Extras
 * - Zeigt Notification mit Deep-Link an
 */

package de.codequadrat.promptnote.ui.screens.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getLongExtra(EXTRA_NOTE_ID, 0L)
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()

        Log.d("ReminderReceiver", "onReceive noteId=$noteId title=$title")

        // Notification-ID: stabil pro Notiz
        val notificationId = noteId.toIntSafe()

        ReminderNotifications.showReminder(
            context = context,
            notificationId = notificationId,
            noteId = noteId,
            title = title,
            body = body
        )
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
    }
}

/**
 * Hilfsfunktion: verhindert Crash bei grossen Longs.
 */
private fun Long.toIntSafe(): Int {
    val max = Int.MAX_VALUE.toLong()
    val min = Int.MIN_VALUE.toLong()
    return when {
        this > max -> Int.MAX_VALUE
        this < min -> Int.MIN_VALUE
        else -> this.toInt()
    }
}
