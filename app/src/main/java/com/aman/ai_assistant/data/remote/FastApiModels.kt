package com.aman.ai_assistant.data.remote

data class ApiMessage(val message: String)

data class TokenDto(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
)

data class UserDto(
    val id: Int,
    val email: String,
    val fullName: String?,
    val role: String,
    val isActive: Boolean,
    val isVerified: Boolean,
    val createdAt: String,
)

data class CategoryDto(
    val id: Int,
    val userId: Int,
    val name: String,
    val color: String?,
)

data class ReminderDto(
    val id: Int,
    val userId: Int,
    val taskId: Int?,
    val title: String,
    val reminderTime: String,
    val method: String,
    val isSent: Boolean,
    val createdAt: String,
)

data class RecurringTaskDto(
    val id: Int,
    val taskId: Int,
    val recurrencePattern: String,
    val interval: Int,
    val dayOfWeek: Int?,
    val dayOfMonth: Int?,
)

data class AttachmentDto(
    val id: Int,
    val filename: String,
    val filePath: String,
    val contentType: String?,
    val createdAt: String,
)

data class TaskDto(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String?,
    val dueDate: String?,
    val priority: String,
    val status: String,
    val categoryId: Int?,
    val isRecurring: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val category: CategoryDto?,
    val reminders: List<ReminderDto>,
    val recurringRules: List<RecurringTaskDto>,
    val attachments: List<AttachmentDto>,
)

data class ChatResponseDto(
    val intent: String,
    val reply: String,
    val structuredData: Map<String, String>,
)

data class SearchResultDto(
    val type: String,
    val id: Int,
    val title: String,
    val description: String?,
    val similarity: Double,
    val timestamp: String,
)

data class SearchResponseDto(
    val query: String,
    val results: List<SearchResultDto>,
)

data class MemoryDto(
    val id: Int,
    val userId: Int,
    val conversation: String,
    val summary: String,
    val importanceScore: Double,
    val createdAt: String,
    val updatedAt: String,
)

data class AnalyticsDto(
    val totalTasks: Int,
    val completedTasks: Int,
    val pendingTasks: Int,
    val completionRate: Double,
    val categoryDistribution: Map<String, Int>,
    val priorityDistribution: Map<String, Int>,
)
