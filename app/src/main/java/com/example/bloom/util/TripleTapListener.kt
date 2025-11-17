package com.example.bloom.util

import android.content.Context
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import androidx.core.view.GestureDetectorCompat

class TripleTapListener(
    context: Context,
    private val onTripleTap: () -> Unit
) : GestureDetector.SimpleOnGestureListener() {

    private var tapCount = 0
    private var lastTapTime = 0L
    private val tapTimeout = 800L // milliseconds
    private val TAG = "TripleTapListener"

    override fun onDown(e: MotionEvent): Boolean {
        Log.d(TAG, "onDown detected")
        return true
    }

    override fun onSingleTapUp(e: MotionEvent): Boolean {
        val currentTime = System.currentTimeMillis()
        val timeSinceLastTap = if (lastTapTime > 0) currentTime - lastTapTime else 0
        
        Log.d(TAG, "onSingleTapUp detected - tapCount: $tapCount, timeSinceLastTap: ${timeSinceLastTap}ms")
        
        // Reset if taps are too far apart
        if (timeSinceLastTap > tapTimeout) {
            tapCount = 0
            Log.d(TAG, "Tap count reset (timeout: ${timeSinceLastTap}ms)")
        }
        
        tapCount++
        lastTapTime = currentTime
        
        Log.d(TAG, "Tap #$tapCount detected")
        
        if (tapCount == 3) {
            Log.d(TAG, "✅✅✅ TRIPLE TAP CONFIRMED!")
            onTripleTap()
            tapCount = 0
            lastTapTime = 0
        }
        
        return true
    }
    
    override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
        Log.d(TAG, "onSingleTapConfirmed")
        return super.onSingleTapConfirmed(e)
    }
}

