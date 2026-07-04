package com.aman.ai_assistant.domain.repository

import com.aman.ai_assistant.data.remote.AnalyticsDto
import com.aman.ai_assistant.data.remote.ApiMessage
import com.aman.ai_assistant.data.remote.CategoryDto
import com.aman.ai_assistant.data.remote.ChatResponseDto
import com.aman.ai_assistant.data.remote.MemoryDto
import com.aman.ai_assistant.data.remote.SearchResponseDto
import com.aman.ai_assistant.data.remote.TaskDto
import com.aman.ai_assistant.data.remote.TokenDto
import com.aman.ai_assistant.data.remote.UserDto

interface FastApiRepository {
    suspend fun register(email: String, password: String, fullName: String?): Result<UserDto>
    suspend fun login(email: String, password: String): Result<TokenDto>
    suspend fun refresh(): Result<TokenDto>
    suspend fun logout(): Result<ApiMessage>
    suspend fun forgotPassword(email: String): Result<ApiMessage>
    suspend fun resetPassword(token: String, newPassword: String): Result<ApiMessage>
    suspend fun verifyEmail(token: String): Result<ApiMessage>
    suspend fun getProfile(): Result<UserDto>
    suspend fun updateProfile(email: String?, fullName: String?, password: String?): Result<UserDto>
    suspend fun sendChatMessage(message: String): Result<ChatResponseDto>
    suspend fun getTasks(status: String? = null): Result<List<TaskDto>>
    suspend fun getTask(taskId: Int): Result<TaskDto>
    suspend fun createTask(
        title: String,
        description: String?,
        dueDate: String?,
        priority: String,
        status: String,
        categoryId: Int?,
        isRecurring: Boolean,
    ): Result<TaskDto>
    suspend fun updateTask(
        taskId: Int,
        title: String?,
        description: String?,
        dueDate: String?,
        priority: String?,
        status: String?,
        categoryId: Int?,
        isRecurring: Boolean?,
    ): Result<TaskDto>
    suspend fun deleteTask(taskId: Int): Result<ApiMessage>
    suspend fun createCategory(name: String, color: String?): Result<CategoryDto>
    suspend fun search(query: String, limit: Int): Result<SearchResponseDto>
    suspend fun getMemories(): Result<List<MemoryDto>>
    suspend fun addMemory(conversation: String, summary: String, importanceScore: Double): Result<MemoryDto>
    suspend fun getCalendarEvents(startDate: String?, endDate: String?): Result<List<TaskDto>>
    suspend fun getAnalytics(): Result<AnalyticsDto>
}
