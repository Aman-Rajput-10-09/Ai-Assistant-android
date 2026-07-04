package com.aman.ai_assistant.ui.assistant

import com.aman.ai_assistant.data.remote.AnalyticsDto
import com.aman.ai_assistant.data.remote.MemoryDto
import com.aman.ai_assistant.data.remote.SearchResultDto
import com.aman.ai_assistant.data.remote.TaskDto
import com.aman.ai_assistant.data.remote.UserDto
import com.aman.ai_assistant.domain.model.AssistantMessage
import com.aman.ai_assistant.domain.model.MessageRole

data class AssistantAppState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val selectedTab: AppTab = AppTab.Chat,
    val authEmail: String = "",
    val authPassword: String = "",
    val authFullName: String = "",
    val tokenInput: String = "",
    val newPassword: String = "",
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val profile: UserDto? = null,
    val messages: List<AssistantMessage> = listOf(
        AssistantMessage(
            role = MessageRole.Assistant,
            content = "Login to your FastAPI backend and I can manage chats, tasks, search, memory, calendar, and analytics.",
        ),
    ),
    val chatInput: String = "",
    val lastIntent: String? = null,
    val tasks: List<TaskDto> = emptyList(),
    val calendarEvents: List<TaskDto> = emptyList(),
    val taskTitle: String = "",
    val taskDescription: String = "",
    val taskDueDate: String = "",
    val taskPriority: String = "normal",
    val taskIdLookup: String = "",
    val categoryName: String = "",
    val categoryColor: String = "#1A7F72",
    val searchQuery: String = "",
    val searchResults: List<SearchResultDto> = emptyList(),
    val memories: List<MemoryDto> = emptyList(),
    val memorySummary: String = "",
    val memoryImportance: String = "1.0",
    val calendarStart: String = "",
    val calendarEnd: String = "",
    val analytics: AnalyticsDto? = null,
)

enum class AppTab(val title: String) {
    Chat("Chat"),
    Tasks("Tasks"),
    Search("Search"),
    Memory("Memory"),
    Calendar("Calendar"),
    Analytics("Analytics"),
    Profile("Profile"),
}
