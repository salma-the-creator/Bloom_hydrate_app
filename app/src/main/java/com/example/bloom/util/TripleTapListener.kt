package com.example.bloom.util

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.util.Log

class TripleTapListener(
    private val context: Context,
    private val onTripleTap: () -> Unit
) : GestureDetector.SimpleOnGestureListener() {

    private var tripleFingerDetected = false
    private var lastTripleFingerTime = 0L
    private val tripleFingerCooldown = 500L // Prevent multiple triggers within 500ms

    /**
     * Creates a touch listener that detects 3 simultaneous finger touches
     */
    fun createMultiTouchListener(): View.OnTouchListener {
        return View.OnTouchListener { view, event ->
            handleMultiTouch(event)
            false // Don't consume the event, allow other views to receive it
        }
    }

    private fun handleMultiTouch(event: MotionEvent): Boolean {
        val pointerCount = event.pointerCount
        val action = event.actionMasked

        Log.d("TripleTap", "Multi-touch event: action=$action, pointerCount=$pointerCount")

        when (action) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (pointerCount == 3) {
                    val now = System.currentTimeMillis()
                    // Prevent multiple triggers in quick succession
                    if (now - lastTripleFingerTime > tripleFingerCooldown) {
                        Log.d("TripleTap", "🔥🔥🔥 3 FINGERS DETECTED! Executing callback...")
                        lastTripleFingerTime = now
                        tripleFingerDetected = true
                        onTripleTap()
                    } else {
                        Log.d("TripleTap", "3 fingers detected but in cooldown period")
                    }
                }
            }
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_POINTER_UP,
            MotionEvent.ACTION_CANCEL -> {
                if (pointerCount < 3) {
                    tripleFingerDetected = false
                }
            }
        }

        return false
    }

    // Keep the old gesture detector methods for backward compatibility
    override fun onDown(e: MotionEvent): Boolean {
        return true
    }
}