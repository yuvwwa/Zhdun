package com.example.zhdun

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var printText: TextView
    private var minuteCount = 0

    // Таймер вместо TIME_TICK
    private val handler = Handler(Looper.getMainLooper())
    private val tickRunnable = object : Runnable {
        override fun run() {
            minuteCount++
            printText.text = "Время созерцания: $minuteCount мин."
            handler.postDelayed(this, 60_000L)
        }
    }

    // BroadcastReceiver для состояния зарядки (4б)
    private val chargingReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_POWER_CONNECTED -> {
                    printText.text = "Ждун заряжается, доволен..."
                }
                Intent.ACTION_POWER_DISCONNECTED -> {
                    printText.text = "Накормите Ждуна, силы на исходе!"
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        printText = findViewById(R.id.print)

        // Запускаем таймер
        handler.postDelayed(tickRunnable, 60_000L)

        // Подписка на состояние зарядки
        val chargingFilter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        registerReceiver(chargingReceiver, chargingFilter)
    }

    @Suppress("UNUSED_PARAMETER")
    fun cancel_wait(view: android.view.View) {
        handler.removeCallbacks(tickRunnable)
        Toast.makeText(this, getString(R.string.toast_text), Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(tickRunnable)
        unregisterReceiver(chargingReceiver)
    }
}