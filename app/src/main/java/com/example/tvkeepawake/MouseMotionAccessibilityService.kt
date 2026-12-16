package com.example.tvkeepawake

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

/**
 * Sends a very small touch swipe periodically.
 * This is NOT a real mouse-cursor movement. It may interact with the app underneath.
 */
class MouseMotionAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val intervalMs = 5 * 60 * 1000L

    private val pulse = object : Runnable {
        override fun run() {
            dispatchTinySwipe()
            handler.postDelayed(this, intervalMs)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.removeCallbacks(pulse)
        handler.postDelayed(pulse, intervalMs)
    }

    private fun dispatchTinySwipe() {
        val path = Path().apply {
            // A short movement in the extreme upper-left corner.
            // Even this can affect some apps/system overlays; test cautiously.
            moveTo(2f, 2f)
            lineTo(8f, 2f)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 180))
            .build()
        dispatchGesture(gesture, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(pulse)
        super.onDestroy()
    }
}
