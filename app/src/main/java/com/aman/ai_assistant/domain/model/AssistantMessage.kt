package com.aman.ai_assistant.domain.model

data class AssistantMessage(
    val id: Long = System.nanoTime(),
    val role: MessageRole,
    val content: String,
)

enum class MessageRole {
    User,
    Assistant,
    System,
}
