//5 Задание
package com.example.narek

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import androidx.core.app.NotificationCompat

object NotificationHelper {
    private const val CHANNEL_ID = "TimerChannel"
    private const val CHANNEL_NAME = "Timer Service"

    // 1 функция - создание канала
    fun createNotificationChannel(context: Context) {
        val notificationManager = context.getSystemService(Service.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(channel)
    }

    // 2 функция - создание уведомления
    fun createMessage(context: Context, text: String): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Счётчик времени")
            .setContentText(text) // Сюда будем передавать "Прошло Х секунд"
            .setOnlyAlertOnce(true) // Чтобы не пищало каждую секунду
            .build()
    }
}