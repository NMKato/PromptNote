/**
 * ReminderNotifications.kt
 * PromptNote
 *
 * Beschreibung:
 * - Erstellt Notification-Channel (Android 8+)
 * - Zeigt Reminder-Notification an
 *
 * Wichtig:
 * - Ohne Channel kommt oft nichts (Android O+)
 * - Ohne smallIcon kann Notification fehlschlagen
 */

package de.codequadrat.promptnote.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import de.codequadrat.promptnote.R

object ReminderNotifications {

    // MARK: - Konstanten

    private const val CHANNEL_ID = "promptnote_reminders"
    private const val CHANNEL_NAME = "Reminder"
    private const val CHANNEL_DESC = "Erinnerungen für Notizen"

    // MARK: - Public API

    /**
     * Zeigt eine Reminder-Notification an.
     */
    fun showReminder(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ) {
        // 1) Channel sicherstellen (Android 8+)
        ensureChannel(context)

        // 2) Notification bauen
        val safeTitle = if (title.isBlank()) "PromptNote Reminder" else title
        val safeBody = if (body.isBlank()) "Du hast eine Erinnerung." else body

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // ✅ MUSS existieren
            .setContentTitle(safeTitle)
            .setContentText(safeBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(safeBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 200, 100, 200))
            .build()

        // 3) Anzeigen
        NotificationManagerCompat.from(context).notify(notificationId, notification)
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