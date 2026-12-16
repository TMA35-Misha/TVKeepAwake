package com.example.tvkeepawake

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.view.KeyEvent

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var start: Button
    private lateinit var stop: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refresh()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 36, 48, 36)
            setBackgroundColor(Color.rgb(16, 24, 32))
        }
        val title = TextView(this).apply {
            text = "TV KEEP AWAKE"
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Режим поддержания активности Android TV"
            textSize = 18f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 30)
        }
        status = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.rgb(128, 203, 196))
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 28)
        }
        start = Button(this).apply {
            text = "START — поддерживать активность"
            textSize = 18f
            isFocusable = true
            setOnClickListener {
                val i = Intent(this@MainActivity, KeepAwakeService::class.java).setAction(KeepAwakeService.ACTION_START)
                startForegroundService(i)
                getSharedPreferences("state", MODE_PRIVATE).edit().putBoolean("running", true).apply()
                refresh()
            }
        }
        stop = Button(this).apply {
            text = "STOP"
            textSize = 18f
            isFocusable = true
            setOnClickListener {
                val i = Intent(this@MainActivity, KeepAwakeService::class.java).setAction(KeepAwakeService.ACTION_STOP)
                startService(i)
                getSharedPreferences("state", MODE_PRIVATE).edit().putBoolean("running", false).apply()
                refresh()
            }
        }
        val note = TextView(this).apply {
            text = "Без звуков и аудиопотоков.\nСистемный режим: удержание экрана и питания активными."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(start, LinearLayout.LayoutParams(520, 76).apply { bottomMargin = 14 })
        root.addView(stop, LinearLayout.LayoutParams(520, 76))
        root.addView(note)
        setContentView(root)
        start.requestFocus()
    }

    private fun refresh() {
        val running = getSharedPreferences("state", MODE_PRIVATE).getBoolean("running", false)
        status.text = if (running) "СТАТУС: РАБОТАЕТ" else "СТАТУС: ОСТАНОВЛЕНО"
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refresh()
    }
}
