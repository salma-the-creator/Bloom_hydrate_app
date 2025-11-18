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
            val consumed = handleMultiTouch(event)
            consumed // Return true if we consumed the event (3 fingers detected), false otherwise
        }
    }

    private fun handleMultiTouch(event: MotionEvent): Boolean {
        val pointerCount = event.pointerCount
        val action = event.actionMasked

        // Always log when we have 2+ fingers for debugging
        if (pointerCount >= 2) {
            Log.d("TripleTap", "Touch event: action=${actionToString(action)}, pointerCount=$pointerCount")
        }

        var eventConsumed = false

        when (action) {
            MotionEvent.ACTION_POINTER_DOWN -> {
                // Check when a new pointer is added (this is the most reliable way)
                if (pointerCount == 3) {
                    val now = System.currentTimeMillis()
                    // Prevent multiple triggers in quick succession
                    if (now - lastTripleFingerTime > tripleFingerCooldown) {
                        Log.d("TripleTap", "🔥🔥🔥 3 FINGERS DETECTED on ACTION_POINTER_DOWN! Executing callback...")
                        lastTripleFingerTime = now
                        tripleFingerDetected = true
                        onTripleTap()
                        eventConsumed = true
                    } else {
                        Log.d("TripleTap", "3 fingers detected but in cooldown period (${now - lastTripleFingerTime}ms)")
                    }
                }
            }
            MotionEvent.ACTION_MOVE -> {
                // Also check during move events in case we missed the pointer down
                if (pointerCount == 3 && !tripleFingerDetected) {
                    val now = System.currentTimeMillis()
                    if (now - lastTripleFingerTime > tripleFingerCooldown) {
                        Log.d("TripleTap", "🔥🔥🔥 3 FINGERS DETECTED on ACTION_MOVE! Executing callback...")
                        lastTripleFingerTime = now
                        tripleFingerDetected = true
                        onTripleTap()
                        eventConsumed = true
                    }
                }
            }
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_POINTER_UP,
            MotionEvent.ACTION_CANCEL -> {
                if (pointerCount <= 2) {
                    tripleFingerDetected = false
                }
            }
        }

        return eventConsumed
    }

    // Keep the old gesture detector methods for backward compatibility
    override fun onDown(e: MotionEvent): Boolean {
        return true
    }
    
    private fun actionToString(action: Int): String {
        return when (action) {
            MotionEvent.ACTION_DOWN -> "ACTION_DOWN"
            MotionEvent.ACTION_UP -> "ACTION_UP"
            MotionEvent.ACTION_MOVE -> "ACTION_MOVE"
            MotionEvent.ACTION_CANCEL -> "ACTION_CANCEL"
            MotionEvent.ACTION_POINTER_DOWN -> "ACTION_POINTER_DOWN"
            MotionEvent.ACTION_POINTER_UP -> "ACTION_POINTER_UP"
            else -> "ACTION_$action"
        }
    }
}