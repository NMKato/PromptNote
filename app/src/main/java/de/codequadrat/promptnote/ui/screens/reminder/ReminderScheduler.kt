/**
 * ReminderScheduler.kt
 * PromptNote
 *
 * Beschreibung:
 * - Plant Reminder über AlarmManager
 * - Nutzt PendingIntent + BroadcastReceiver
 * - Unterstützt Schedule + Cancel
 *
 * Wichtig:
 * - Exact Alarm kann auf Android 12+ eingeschränkt sein.
 *   -> Fallback auf setAndAllowWhileIdle, wenn Exact nicht erlaubt ist.
 */

package de.codequadrat.promptnote.ui.screens.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import java.time.LocalDateTime
import java.time.ZoneId

object ReminderScheduler {

    // MARK: - Public API

    /**
     * Plant einen Reminder.
     *
     * @param context Context
     * @param noteId ID der Notiz (wird als RequestCode genutzt)
     * @param reminderAt Zeitpunkt der Erinnerung
     * @param title Optionaler Titel (für Notification)
     * @param body Optionaler Body (für Notification)
     */
    fun schedule(
        context: Context,
        noteId: Long,
        reminderAt: LocalDateTime,
        title: String?,
        body: String?
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val triggerAtMillis = reminderAt
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        // ✅ PendingIntent ist NICHT nullable
        val pendingIntent: PendingIntent = buildPendingIntent(
            context = context,
            noteId = noteId,
            title = title,
            body = body,
            flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = try {
            alarmManager.canScheduleExactAlarms()
        } catch (_: Throwable) {
            true
        }

        Log.d("ReminderScheduler", "schedule noteId=$noteId triggerAt=$triggerAtMillis canExact=$canExact")

        // Exakt + auch im Idle (Doze) auslösen (wenn erlaubt)
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            // Fallback (nicht exakt, aber zuverlässig)
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    /**
     * Löscht einen geplanten Reminder.
     *
     * @param context Context
     * @param noteId ID der Notiz (RequestCode)
     */
    fun cancel(context: Context, noteId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // FLAG_NO_CREATE => erzeugt nichts neu, sondern liefert null wenn nicht vorhanden
        val existing: PendingIntent? = getExistingPendingIntent(context, noteId)
        if (existing != null) {
            Log.d("ReminderScheduler", "cancel noteId=$noteId")
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }

    // MARK: - Internal

    /**
     * Baut den PendingIntent für den BroadcastReceiver.
     * ✅ Gibt PendingIntent (non-null) zurück.
     */
    private fun buildPendingIntent(
        context: Context,
        noteId: Long,
        title: String?,
        body: String?,
        flags: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_NOTE_ID, noteId)
            putExtra(ReminderReceiver.EXTRA_TITLE, title ?: "")
            putExtra(ReminderReceiver.EXTRA_BODY, body ?: "")
        }

        val requestCode = noteId.toRequestCode()

        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            flags
        )
    }

    /**
     * Holt einen existierenden PendingIntent (ohne ihn neu zu erstellen).
     */
    private fun getExistingPendingIntent(context: Context, noteId: Long): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java)
        val requestCode = noteId.toRequestCode()

        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * RequestCode muss Int sein. Long -> Int sicher abbilden.
     */
    private fun Long.toRequestCode(): Int = (this % Int.MAX_VALUE).toInt()
}