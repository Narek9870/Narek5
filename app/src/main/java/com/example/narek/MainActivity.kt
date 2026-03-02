//5 Задание
package com.example.narek

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvTimer: TextView
    private val TAG = "TIMER_DEBUG"

    // Приемник данных от сервиса
    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val seconds = intent?.getIntExtra("seconds", 0) ?: 0
            Log.d(TAG, "Activity получила секунды: $seconds") // ЛОГ
            tvTimer.text = seconds.toString()
        }
    }

    // Лаунчер для запроса разрешений (Android 13+)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startTimerService()
        } else {
            Toast.makeText(this, "Нужно разрешение для уведомлений!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTimer = findViewById(R.id.tvTimer)
        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)

        btnStart.setOnClickListener {
            Log.d(TAG, "Нажата кнопка Старт")
            checkPermissionsAndStart()
        }

        btnStop.setOnClickListener {
            Log.d(TAG, "Нажата кнопка Стоп")
            val serviceIntent = Intent(this, TimeService::class.java)
            stopService(serviceIntent)
            tvTimer.text = "0"
        }
    }

    private fun checkPermissionsAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                startTimerService()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            startTimerService()
        }
    }

    private fun startTimerService() {
        val serviceIntent = Intent(this, TimeService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
            Log.d(TAG, "Вызван startForegroundService")
        } else {
            startService(serviceIntent)
            Log.d(TAG, "Вызван startService")
        }
    }

    override fun onResume() {
        super.onResume()
        // Регистрируем с флагом EXPORTED (или NOT_EXPORTED), важно для безопасности
        val filter = IntentFilter("com.example.narek.TIMER_UPDATE")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(timerReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(timerReceiver, filter)
        }
        Log.d(TAG, "Receiver зарегистрирован")
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(timerReceiver)
        Log.d(TAG, "Receiver удален")
    }
}