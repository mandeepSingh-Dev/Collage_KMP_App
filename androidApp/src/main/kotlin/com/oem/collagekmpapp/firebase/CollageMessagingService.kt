package com.oem.collagekmpapp.firebase

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.oem.collagekmpapp.R

class CollageMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d("FCM_Foreground", "Message received in foreground: notification=${remoteMessage.notification?.title}, data=${remoteMessage.data}")

        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "Collage Studio"
        val body = remoteMessage.notification?.body ?: remoteMessage.data["body"] ?: "Check out new features & templates!"

        showNotification(title, body)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_Foreground", "FCM Registration Token updated: $token")
        DeviceTracker.trackDeviceDetails(applicationContext)
    }

    private fun showNotification(title: String, message: String) {
        val channelId = "collage_studio_notifications"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // On Android 8.0+ (API 26+), create channel with IMPORTANCE_HIGH for heads-up foreground banners
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Collage Studio News & Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for Collage Studio updates and features"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Use valid app icon resource (R.mipmap.ic_launcher or applicationInfo.icon)
        val iconRes = if (applicationInfo.icon != 0) applicationInfo.icon else R.mipmap.ic_launcher

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // On Android 13+ (API 33+), verify POST_NOTIFICATIONS permission before notifying
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.w("FCM_Foreground", "Cannot show notification: POST_NOTIFICATIONS permission not granted")
                return
            }
        }

        val notificationId = System.currentTimeMillis().toInt()
        manager.notify(notificationId, notification)
        Log.d("FCM_Foreground", "Foreground notification posted with ID $notificationId: $title - $message")
    }
}
