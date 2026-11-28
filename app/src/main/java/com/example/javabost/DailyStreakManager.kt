package com.example.javabost

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate

object DailyStreakManager {
    private const val PREFS_NAME = "JavaBoostPrefs"
    private const val KEY_STREAK_COUNT = "DAILY_CHALLENGE_STREAK"
    private const val KEY_LAST_COMPLETED_DATE = "DAILY_CHALLENGE_LAST_DATE"
    private const val CHANNEL_STREAK = "javabost_daily_challenge_streak"
    private const val NOTIFICATION_STREAK_ID = 2002

    fun getCurrentStreak(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastDateStr = prefs.getString(KEY_LAST_COMPLETED_DATE, null) ?: return 0
        val lastDate = runCatching { LocalDate.parse(lastDateStr) }.getOrNull() ?: return 0
        val today = LocalDate.now()

        return if (lastDate == today || lastDate == today.minusDays(1)) {
            prefs.getInt(KEY_STREAK_COUNT, 0)
        } else {
            0
        }
    }

    fun isCompletedToday(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastDateStr = prefs.getString(KEY_LAST_COMPLETED_DATE, null) ?: return false
        return lastDateStr == LocalDate.now().toString()
    }

    fun recordChallengeCompletedToday(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = LocalDate.now()
        val lastDateStr = prefs.getString(KEY_LAST_COMPLETED_DATE, null)
        val lastDate = lastDateStr?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

        val updatedStreak = when {
            lastDate == today -> prefs.getInt(KEY_STREAK_COUNT, 1).coerceAtLeast(1)
            lastDate == today.minusDays(1) -> (prefs.getInt(KEY_STREAK_COUNT, 0) + 1)
            else -> 1
        }

        prefs.edit()
            .putInt(KEY_STREAK_COUNT, updatedStreak)
            .putString(KEY_LAST_COMPLETED_DATE, today.toString())
            .apply()

        return updatedStreak
    }

    fun notifyIfChallengePending(context: Context) {
        if (!PracticeReminderScheduler.isNotificationsEnabled(context)) return
        if (isCompletedToday(context)) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_STREAK,
                "Racha de Retos Diarios",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Recordatorios para completar al menos un reto diario y conservar tu racha"
            }
            manager.createNotificationChannel(channel)
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lang = prefs.getString("APP_LANG", "es") ?: "es"
        val streak = getCurrentStreak(context)

        val title = if (lang == "en") {
            "Don't lose your $streak-day streak!"
        } else {
            "¡No pierdas tu racha de $streak día(s)!"
        }

        val text = if (lang == "en") {
            "Complete today's Java OOP daily challenge and pass all test cases."
        } else {
            "Completa el reto diario de POO en Java y pasa todas las pruebas hoy."
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            2002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_STREAK)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_STREAK_ID, notification)
    }
}