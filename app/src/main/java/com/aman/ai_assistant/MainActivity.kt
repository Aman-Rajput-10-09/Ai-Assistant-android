package com.aman.ai_assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aman.ai_assistant.ui.assistant.AssistantRoute
import com.aman.ai_assistant.ui.theme.Ai_AssistantTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ai_AssistantTheme {
                AssistantRoute()
            }
        }
    }
}
