package com.aman.ai_assistant.data.repository

import com.aman.ai_assistant.data.remote.FastApiClient
import com.aman.ai_assistant.domain.repository.FastApiRepository
import javax.inject.Inject

class FastApiRepositoryImpl @Inject constructor(
    private val api: FastApiClient,
) : FastApiRepository {
    override suspend fun register(email: String, password: String, fullName: String?) =
        runCatching { api.register(email, password, fullName) }

    override suspend fun login(email: String, password: String) =
        runCatching { api.login(email, password) }

    override suspend fun refresh() = runCatching { api.refresh() }

    override suspend fun logout() = runCatching { api.logout() }

    override suspend fun forgotPassword(email: String) = runCatching { api.forgotPassword(email) }

    override suspend fun resetPassword(token: String, newPassword: String) =
        runCatching { api.resetPassword(token, newPassword) }

    override suspend fun verifyEmail(token: String) = runCatching { api.verifyEmail(token) }

    override suspend fun getProfile() = runCatching { api.getProfile() }

    override suspend fun updateProfile(email: String?, fullName: String?, password: String?) =
        runCatching { api.updateProfile(email, fullName, password) }

    override suspend fun sendChatMessage(message: String) = runCatching { api.sendChatMessage(message) }

    override suspend fun getTasks(status: String?) = runCatching { api.getTasks(status) }

    override suspend fun getTask(taskId: Int) = runCatching { api.getTask(taskId) }

    override suspend fun createTask(
        title: String,
        description: String?,
        dueDate: String?,
        priority: String,
        status: String,
        categoryId: Int?,
        isRecurring: Boolean,
    ) = runCatching { api.createTask(title, description, dueDate, priority, status, categoryId, isRecurring) }

    override suspend fun updateTask(
        taskId: Int,
        title: String?,
        description: String?,
        dueDate: String?,
        priority: String?,
        status: String?,
        categoryId: Int?,
        isRecurring: Boolean?,
    ) = runCatching { api.updateTask(taskId, title, description, dueDate, priority, status, categoryId, isRecurring) }

    override suspend fun deleteTask(taskId: Int) = runCatching { api.deleteTask(taskId) }

    override suspend fun createCategory(name: String, color: String?) =
        runCatching { api.createCategory(name, color) }

    override suspend fun search(query: String, limit: Int) = runCatching { api.search(query, limit) }

    override suspend fun getMemories() = runCatching { api.getMemories() }

    override suspend fun addMemory(conversation: String, summary: String, importanceScore: Double) =
        runCatching { api.addMemory(conversation, summary, importanceScore) }

    override suspend fun getCalendarEvents(startDate: String?, endDate: String?) =
        runCatching { api.getCalendarEvents(startDate, endDate) }

    override suspend fun getAnalytics() = runCatching { api.getAnalytics() }
}
