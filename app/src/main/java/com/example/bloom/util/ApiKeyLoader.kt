package com.example.bloom.util

import android.util.Log
import com.example.bloom.BuildConfig

object ApiKeyLoader {
    
    private const val TAG = "ApiKeyLoader"
    
    /**
     * Loads the OpenAI API key from BuildConfig (injected from local.properties at build time)
     * @return The API key or null if not found
     */
    fun loadApiKey(): String? {
        return try {
            val apiKey: String = BuildConfig.OPENAI_API_KEY
            if (apiKey.isBlank()) {
                Log.w(TAG, "OPENAI_API_KEY not found in BuildConfig. Please add OPENAI_KEY to local.properties")
                null
            } else {
                Log.d(TAG, "API key loaded successfully from BuildConfig")
                apiKey.trim()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading API key: ${e.message}", e)
            null
        }
    }
}

