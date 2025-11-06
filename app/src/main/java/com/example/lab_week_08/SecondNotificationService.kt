package com.example.lab_week_08

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.*
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class SecondNotificationService : Service() {

    private lateinit var builder: NotificationCompat.Builder
    private lateinit var handler: Handler

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()

        builder = startForegroundService()
        val thread = HandlerThread("SecondNotifThread").apply { start() }
        handler = Handler(thread.looper)
    }

    private fun startForegroundService(): NotificationCompat.Builder {
        val pendingIntent = getPendingIntent()
        val channelId = createNotificationChannel()

        val notification = buildNotification(pendingIntent, channelId)
        startForeground(NOTIF_ID, notification.build())
        return notification
    }

    private fun getPendingIntent(): PendingIntent {
        val flag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            PendingIntent.FLAG_IMMUTABLE else 0

        return PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), flag
        )
    }

    private fun createNotificationChannel(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val id = "002"
            val name = "Second Channel"
            val priority = NotificationManager.IMPORTANCE_DEFAULT

            val channel = NotificationChannel(id, name, priority)
            val manager = ContextCompat.getSystemService(
                this, NotificationManager::class.java
            )!!
            manager.createNotificationChannel(channel)

            id
        } else ""

    private fun buildNotification(
        pending: PendingIntent,
        channelId: String
    ) = NotificationCompat.Builder(this, channelId)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle("Third worker is done")
        .setContentText("Final notification running...")
        .setOngoing(true)
        .setContentIntent(pending)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val id = intent?.getStringExtra(EXTRA_ID)
            ?: error("Channel ID required")

        handler.post {
            countdown(builder)
            notifyCompletion(id)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }

        return START_NOT_STICKY
    }

    private fun countdown(builder: NotificationCompat.Builder) {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        for (i in 5 downTo 0) {
            Thread.sleep(1000L)
            builder.setContentText("$i seconds remaining...").setSilent(true)
            manager.notify(NOTIF_ID, builder.build())
        }
    }

    private fun notifyCompletion(id: String) {
        Handler(Looper.getMainLooper()).post {
            mutableID.value = id
        }
    }

    companion object {
        const val NOTIF_ID = 0xBB2
        const val EXTRA_ID = "SecondID"

        private val mutableID = MutableLiveData<String>()
        val trackingCompletion: LiveData<String> = mutableID
    }
}
