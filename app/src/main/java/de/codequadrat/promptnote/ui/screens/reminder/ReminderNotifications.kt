/**
 * ReminderNotifications.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung:
 * - Erstellt Notification-Channel (Android 8+)
 * - Zeigt Reminder-Notification an
 * - Deep-Link: Tap oeffnet Note Detail
 *
 * Wichtig:
 * - Ohne Channel kommt oft nichts (Android O+)
 * - Ohne smallIcon kann Notification fehlschlagen
 */

package de.codequadrat.promptnote.ui.screens.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import de.codequadrat.promptnote.MainActivity
import de.codequadrat.promptnote.R
import de.codequadrat.promptnote.data.local.datastore.UserPreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

object ReminderNotifications {

    // MARK: - Konstanten

    private const val CHANNEL_ID = "promptnote_reminders"
    private const val CHANNEL_NAME = "Reminder"
    private const val CHANNEL_DESC = "Erinnerungen fuer Notizen"
    
    // Deep-Link Extra Key
    const val EXTRA_NOTE_ID = "extra_note_id"

    // MARK: - Public API

    /**
     * Zeigt eine Reminder-Notification an.
     * Tap oeffnet die Notiz im Detail Screen (Deep-Link).
     *
     * @param context Context
     * @param notificationId Eindeutige ID fuer die Notification
     * @param noteId ID der Notiz (fuer Deep-Link)
     * @param title Titel der Notification
     * @param body Body der Notification
     */
    fun showReminder(
        context: Context,
        notificationId: Int,
        noteId: Long,
        title: String,
        body: String
    ) {
        // 1) Channel sicherstellen (Android 8+)
        ensureChannel(context)

        // 2) Deep-Link Intent bauen
        val deepLinkIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NOTE_ID, noteId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            noteId.toIntSafe(),
            deepLinkIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 3) Prüfe ob Sound aktiviert ist
        val soundEnabled = try {
            val dataStore = UserPreferencesDataStore.getInstance(context)
            runBlocking {
                dataStore.userPreferences.first().reminderSoundEnabled
            }
        } catch (e: Exception) {
            true // Fallback: Sound aktiviert
        }
        
        // 4) Notification bauen
        val safeTitle = if (title.isBlank()) "PromptNote Reminder" else title
        val safeBody = if (body.isBlank()) "Du hast eine Erinnerung." else body
        
        // Standard-Notification-Sound
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(safeTitle)
            .setContentText(safeBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(safeBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 200, 100, 200))
            .setContentIntent(pendingIntent) // Deep-Link
        
        // Sound nur wenn aktiviert
        if (soundEnabled) {
            notificationBuilder.setSound(defaultSoundUri)
        } else {
            notificationBuilder.setSilent(true)
        }
        
        val notification = notificationBuilder.build()

        // 4) Anzeigen
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS Permission fehlt (Android 13+)
            android.util.Log.e("ReminderNotifications", "Permission denied: ${e.message}")
        }
    }
    
    /**
     * Ueberladen fuer Rueckwaertskompatibilitaet (ohne noteId).
     */
    fun showReminder(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ) {
        showReminder(
            context = context,
            notificationId = notificationId,
            noteId = notificationId.toLong(),
            title = title,
            body = body
        )
    }

    // MARK: - Intern

    /**
     * Erstellt den Channel einmalig (Android O+).
     */
    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESC
            enableVibration(true)
        }

        manager.createNotificationChannel(channel)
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
