package com.example.bloom.dialogs

import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.bloom.R
import com.example.bloom.util.ApiKeyLoader
import com.example.bloom.util.OpenAIApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AiAssistantDialog : DialogFragment() {

    private lateinit var questionInput: EditText
    private lateinit var aiResult: TextView
    private lateinit var aiResultScroll: View
    private lateinit var sendButton: TextView
    private lateinit var closeButton: TextView
    
    private var apiClient: OpenAIApiClient? = null

    companion object {
        fun newInstance(): AiAssistantDialog {
            return AiAssistantDialog()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialogStyle)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setDimAmount(0.5f)
            setGravity(Gravity.CENTER)
        }
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_ai_assistant, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            questionInput = view.findViewById(R.id.question_input)
            aiResult = view.findViewById(R.id.ai_result)
            aiResultScroll = view.findViewById(R.id.ai_result_scroll)
            sendButton = view.findViewById(R.id.send_button)
            closeButton = view.findViewById(R.id.close_button)
            
            // Initialize API client
            val apiKey = ApiKeyLoader.loadApiKey()
            if (apiKey != null) {
                apiClient = OpenAIApiClient(apiKey)
            } else {
                Log.w("AiAssistantDialog", "OpenAI API key not found. AI feature will not work.")
            }

            sendButton.setOnClickListener {
                val question = questionInput.text.toString().trim()
                if (question.isNotEmpty()) {
                    sendQuestionToAI(question)
                } else {
                    Log.w("AiAssistantDialog", "Empty question submitted")
                }
            }

            closeButton.setOnClickListener {
                dismiss()
            }
        } catch (e: Exception) {
            Log.e("AiAssistantDialog", "Error in onViewCreated: ${e.message}", e)
        }
    }
    
    private fun sendQuestionToAI(question: String) {
        if (apiClient == null) {
            Log.e("AiAssistantDialog", "API key not configured. Please add OPENAI_KEY to local.properties")
            return
        }
        
        if (!::sendButton.isInitialized || !::aiResult.isInitialized || !::aiResultScroll.isInitialized) {
            Log.e("AiAssistantDialog", "Views not initialized")
            return
        }
        
        // Show loading state
        sendButton.isEnabled = false
        sendButton.text = "Sending..."
        aiResultScroll.visibility = View.GONE
        aiResult.text = ""
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    apiClient?.askQuestion(question)
                }
                
                // Check if fragment is still attached
                if (!isAdded || view == null) {
                    Log.w("AiAssistantDialog", "Fragment not attached, skipping UI update")
                    return@launch
                }
                
                // Reset button state
                if (::sendButton.isInitialized) {
                    sendButton.isEnabled = true
                    sendButton.text = "Send"
                }
                
                if (response != null && ::aiResult.isInitialized && ::aiResultScroll.isInitialized) {
                    // Display response in the TextView
                    aiResult.text = response
                    aiResultScroll.visibility = View.VISIBLE
                } else {
                    Log.e("AiAssistantDialog", "Failed to get response from AI")
                }
            } catch (e: Exception) {
                if (isAdded && view != null && ::sendButton.isInitialized) {
                    sendButton.isEnabled = true
                    sendButton.text = "Send"
                }
                Log.e("AiAssistantDialog", "Error getting AI response: ${e.message}", e)
            }
        }
    }

}

