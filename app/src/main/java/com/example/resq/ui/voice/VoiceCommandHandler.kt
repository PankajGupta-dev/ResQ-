package com.example.resq.ui.voice

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.example.resq.data.model.VitalType

class VoiceCommandHandler(
    private val context: Context,
    private val onCommandRecognized: (VoiceCommand) -> Unit
) {
    private var speechLauncher: ActivityResultLauncher<Intent>? = null
    
    fun initialize(activity: ComponentActivity) {
        speechLauncher = activity.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val results = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!results.isNullOrEmpty()) {
                val spokenText = results[0].lowercase()
                parseCommand(spokenText)?.let { command ->
                    onCommandRecognized(command)
                }
            }
        }
    }
    
    fun startListening() {
        if (speechLauncher == null && context is ComponentActivity) {
            initialize(context)
        }
        
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a command...")
        }
        
        if (speechLauncher != null) {
            speechLauncher?.launch(intent)
        } else {
            // Fallback: try to start activity directly
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun parseCommand(text: String): VoiceCommand? {
        return when {
            text.contains("heart rate") || text.contains("heartrate") -> 
                VoiceCommand.NavigateToVital(VitalType.HEART_RATE)
            text.contains("blood pressure") || text.contains("bp") -> 
                VoiceCommand.NavigateToVital(VitalType.BLOOD_PRESSURE)
            text.contains("temperature") || text.contains("temp") -> 
                VoiceCommand.NavigateToVital(VitalType.TEMPERATURE)
            text.contains("oxygen") || text.contains("spo2") -> 
                VoiceCommand.NavigateToVital(VitalType.OXYGEN)
            text.contains("dashboard") || text.contains("home") -> 
                VoiceCommand.NavigateToDashboard
            text.contains("emergency") || text.contains("help") || text.contains("call emergency") -> 
                VoiceCommand.Emergency
            else -> null
        }
    }
}

sealed class VoiceCommand {
    object NavigateToDashboard : VoiceCommand()
    data class NavigateToVital(val type: VitalType) : VoiceCommand()
    object Emergency : VoiceCommand()
}

