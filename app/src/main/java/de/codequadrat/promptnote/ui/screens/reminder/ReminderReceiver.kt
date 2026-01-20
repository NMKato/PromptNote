/**
 * ReminderReceiver.kt
 * PromptNote
 *
 * Beschreibung:
 * - Wird vom AlarmManager ausgelöst
 * - Baut Notification-Inhalt aus Extras
 * - Zeigt Notification an
 */

package de.codequadrat.promptnote.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getLongExtra(EXTRA_NOTE_ID, 0L)
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()

        // Debug: siehst du in Logcat (Filter: ReminderReceiver)
        Log.d("ReminderReceiver", "onReceive noteId=$noteId title=$title")

        // Notification-ID: stabil pro Notiz
        val notificationId = noteId.toIntSafe()

        ReminderNotifications.showReminder(
            context = context,
            notificationId = notificationId,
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
 * Hilfsfunktion: verhindert Crash bei großen Longs.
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