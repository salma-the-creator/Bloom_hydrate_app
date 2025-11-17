package com.example.bloom.util

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class OpenAIApiClient(private val apiKey: String) {
    
    companion object {
        private const val TAG = "OpenAIApiClient"
        private const val BASE_URL = "https://api.openai.com/v1/chat/completions"
        private const val TIMEOUT_SECONDS = 30L
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()
    
    /**
     * Sends a question to OpenAI API and returns the response
     * @param question The user's question
     * @return The AI response text or null if error
     */
    suspend fun askQuestion(question: String): String? = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Sending question to OpenAI: $question")
            
            // Create request body
            val requestBody = JSONObject().apply {
                put("model", "gpt-4o-mini")
                put("messages", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", question)
                    })
                })
                put("max_tokens", 500)
            }.toString()
            
            // Create request
            val request = Request.Builder()
                .url(BASE_URL)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(requestBody.toRequestBody(JSON_MEDIA_TYPE))
                .build()
            
            // Execute request
            val response = client.newCall(request).execute()
            
            if (!response.isSuccessful) {
                val errorBody = response.body?.string()
                Log.e(TAG, "API request failed: ${response.code} - $errorBody")
                return@withContext null
            }
            
            val responseBody = response.body?.string()
            Log.d(TAG, "API response received")
            
            // Parse response
            val jsonResponse = JSONObject(responseBody ?: "")
            val choices = jsonResponse.getJSONArray("choices")
            if (choices.length() > 0) {
                val message = choices.getJSONObject(0).getJSONObject("message")
                val content = message.getString("content")
                Log.d(TAG, "Response extracted successfully")
                return@withContext content
            }
            
            Log.e(TAG, "No choices in response")
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error calling OpenAI API: ${e.message}", e)
            null
        }
    }
}

