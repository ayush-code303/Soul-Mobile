package app.soul.mobile.background

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import app.soul.mobile.MainActivity
import app.soul.mobile.R

/**
 * Keeps Soul alive in the background with a persistent status notification,
 * optional partial wake lock, and a one-tap Stop action.
 */
class SoulBackgroundService : Service() {
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        ensureChannel()
        val statusText = intent?.getStringExtra(EXTRA_STATUS) ?: "Soul is ready in the background"
        if (!startForegroundCompat(buildNotification(statusText))) {
            running = false
            stopSelf()
            return START_NOT_STICKY
        }
        running = true
        if (wakeLock == null) {
            val pm = getSystemService(PowerManager::class.java)
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:soul-bg").apply {
                setReferenceCounted(false)
                acquire(30 * 60 * 1000L)
            }
        }
        onStateChanged?.invoke(true)
        return START_STICKY
    }

    private fun startForegroundCompat(notification: Notification): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Soul Background Service",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Keeps Soul responsive while working in the background."
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    private fun buildNotification(text: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = Intent(this, SoulBackgroundService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setSmallIcon(R.drawable.ic_soul_bubble)
            .setContentTitle("Soul Mobile")
            .setContentText(text)
            .setOngoing(true)
            .setContentIntent(openPending)
            .addAction(Notification.Action.Builder(null, "Stop", stopPending).build())
            .build()
    }

    override fun onDestroy() {
        running = false
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        onStateChanged?.invoke(false)
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "soul_background"
        const val NOTIFICATION_ID = 4201
        const val ACTION_STOP = "app.soul.mobile.ACTION_STOP_BACKGROUND"
        const val EXTRA_STATUS = "status_text"

        @Volatile
        var running: Boolean = false
            private set

        @Volatile
        var onStateChanged: ((Boolean) -> Unit)? = null

        fun start(context: Context, status: String = "Soul is ready in the background") {
            val intent = Intent(context, SoulBackgroundService::class.java).putExtra(EXTRA_STATUS, status)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, SoulBackgroundService::class.java))
        }
    }
}
