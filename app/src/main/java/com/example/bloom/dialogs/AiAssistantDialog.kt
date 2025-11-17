package com.example.bloom.dialogs

import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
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

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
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
                Toast.makeText(requireContext(), "Please enter a question", Toast.LENGTH_SHORT).show()
            }
        }

        closeButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun sendQuestionToAI(question: String) {
        if (apiClient == null) {
            Toast.makeText(requireContext(), "API key not configured. Please add OPENAI_KEY to local.properties", Toast.LENGTH_LONG).show()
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
                
                // Reset button state
                sendButton.isEnabled = true
                sendButton.text = "Send"
                
                if (response != null) {
                    // Display response in the TextView
                    aiResult.text = response
                    aiResultScroll.visibility = View.VISIBLE
                } else {
                    Toast.makeText(requireContext(), "Failed to get response. Please try again.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                sendButton.isEnabled = true
                sendButton.text = "Send"
                Log.e("AiAssistantDialog", "Error getting AI response: ${e.message}", e)
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}

