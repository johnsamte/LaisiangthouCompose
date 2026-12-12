package com.johnsamte.laisiangthou.notification

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.johnsamte.laisiangthou.MainActivity
import com.johnsamte.laisiangthou.R
import com.johnsamte.laisiangthou.data.local.BibleDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DailyVerseReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Reschedule for next day
        DailyVerseScheduler.scheduleDailyNotification(context)

        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                showNotification(context)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val DAILY_VERSE_NOTIFICATION_ID = 1002
        const val CHANNEL_ID = "daily_verse_channel"

        @SuppressLint("MissingPermission")
        suspend fun showNotification(context: Context) {
            val db = BibleDatabase.getDatabase(context)
            val verse = db.bibleDao().getRandomVerse() ?: return
            val book = db.bibleDao().getBookById(verse.bookId)

            createNotificationChannel(context)

            val title = if (book != null) {
                "${book.name} ${verse.chapter}:${verse.verse}"
            } else {
                "Laisiangthou Daily Verse"
            }

            val contentIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("book_id", verse.bookId)
                putExtra("chapter", verse.chapter)
                putExtra("verse", verse.verse)
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                verse.id,
                contentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(verse.text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(verse.text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            try {
                NotificationManagerCompat.from(context).notify(DAILY_VERSE_NOTIFICATION_ID, notification)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun createNotificationChannel(context: Context) {
            val name = "Daily Bible Verse"
            val descriptionText = "Daily Bible verse notifications"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                enableLights(true)
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
