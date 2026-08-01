package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.atomic.AtomicInteger

object NotificationHelper {
    const val CHANNEL_ID = "fs_battle_notifications"
    private const val CHANNEL_NAME = "FS Battle Tournaments & Matches"
    private const val CHANNEL_DESC = "Notifications for new matches, slides, and categories"
    private val notificationIdCounter = AtomicInteger(100)

    private var isListening = false
    private var isFirstMatchSync = true
    private var isFirstCategorySync = true
    private var isFirstSliderSync = true

    fun createNotificationChannel(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val importance = NotificationManager.IMPORTANCE_HIGH
                val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                    description = CHANNEL_DESC
                    enableVibration(true)
                    enableLights(true)
                }
                val notificationManager: NotificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(channel)
            }
        } catch (e: Exception) {
            Log.e("NotificationHelper", "Failed to create notification channel: ${e.message}")
        }
    }

    fun sendNotification(context: Context, title: String, message: String) {
        try {
            createNotificationChannel(context)

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent: PendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(context).notify(notificationIdCounter.incrementAndGet(), builder.build())
            }
        } catch (e: Exception) {
            Log.e("NotificationHelper", "Failed to send notification: ${e.message}")
        }
    }

    fun startRealtimeMatchListener(context: Context) {
        if (isListening) return
        isListening = true

        val appContext = context.applicationContext

        try {
            val db = FirebaseFirestore.getInstance()

            // Listen for new/updated matches
            db.collection("matches").addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener
                if (isFirstMatchSync) {
                    isFirstMatchSync = false
                    return@addSnapshotListener
                }
                for (dc in snapshot.documentChanges) {
                    try {
                        if (dc.type == DocumentChange.Type.ADDED) {
                            val title = dc.document.getString("title") ?: "New Tournament Match"
                            val entryFee = dc.document.get("entryFee")?.toString()?.toLongOrNull() ?: 0L
                            sendNotification(
                                appContext,
                                "🔥 New Match Available!",
                                "$title - Entry Fee: $entryFee Coins. Join now & win!"
                            )
                        }
                    } catch (err: Exception) {
                        Log.e("NotificationHelper", "Error processing match change: ${err.message}")
                    }
                }
            }

            // Listen for new categories
            db.collection("categories").addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener
                if (isFirstCategorySync) {
                    isFirstCategorySync = false
                    return@addSnapshotListener
                }
                for (dc in snapshot.documentChanges) {
                    try {
                        if (dc.type == DocumentChange.Type.ADDED) {
                            val catName = dc.document.getString("name") ?: "New Category"
                            sendNotification(
                                appContext,
                                "🎮 New Category Added!",
                                "Explore new matches in $catName category."
                            )
                        }
                    } catch (err: Exception) {
                        Log.e("NotificationHelper", "Error processing category change: ${err.message}")
                    }
                }
            }

            // Listen for new sliders
            db.collection("sliders").addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener
                if (isFirstSliderSync) {
                    isFirstSliderSync = false
                    return@addSnapshotListener
                }
                for (dc in snapshot.documentChanges) {
                    try {
                        if (dc.type == DocumentChange.Type.ADDED) {
                            val title = dc.document.getString("title") ?: "Special Announcement"
                            sendNotification(
                                appContext,
                                "📢 FS Battle Announcement",
                                title
                            )
                        }
                    } catch (err: Exception) {
                        Log.e("NotificationHelper", "Error processing slider change: ${err.message}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("NotificationHelper", "Failed to start realtime listeners: ${e.message}")
        }
    }
}
