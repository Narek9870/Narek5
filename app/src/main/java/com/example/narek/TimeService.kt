//5 Задание
package com.example.narek

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log

class TimeService : Service() {

    private val SERVICE_ID = 100
    private var seconds = 0
    private var isRunning = false
    private val handler = Handler(Looper.getMainLooper())
    private val TAG = "TIMER_DEBUG"

    private val runnable = object : Runnable {
        override fun run() {
            if (isRunning) {
                seconds++
                Log.d(TAG, "Сервис тикает: $seconds") // ЛОГ КАЖДУЮ СЕКУНДУ
                updateNotification()
                sendToActivity(seconds)
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate")
        NotificationHelper.createNotificationChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand")

        // Создаем уведомление сразу
        val notification = NotificationHelper.createMessage(this, "Сервис запущен")

        try {
            // Android 14 требует указания типа, если он есть в манифесте, но здесь достаточно просто startForeground
            startForeground(SERVICE_ID, notification)
            Log.d(TAG, "startForeground выполнен успешно")
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка startForeground: ${e.message}")
        }

        if (!isRunning) {
            isRunning = true
            seconds = 0
            handler.post(runnable)
        }

        return START_STICKY
    }

    private fun updateNotification() {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        notificationManager.notify(SERVICE_ID, NotificationHelper.createMessage(this, "Прошло $seconds секунд"))
    }

    private fun sendToActivity(seconds: Int) {
        val intent = Intent("com.example.narek.TIMER_UPDATE") // Уникальный Action
        intent.putExtra("seconds", seconds)
        intent.setPackage(packageName) // ВАЖНО: Явно указываем получателя (наше приложение)
        sendBroadcast(intent)
    }

    override fun onDestroy() {
        Log.d(TAG, "Service onDestroy")
        isRunning = false
        handler.removeCallbacks(runnable)
        super.onDestroy()
    }
}