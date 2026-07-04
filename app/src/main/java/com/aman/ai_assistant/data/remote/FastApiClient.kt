package com.aman.ai_assistant.data.remote

import com.aman.ai_assistant.data.local.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

class FastApiClient @Inject constructor(
    private val client: OkHttpClient,
    private val config: FastApiConfig,
    private val sessionManager: SessionManager,
) {
    suspend fun register(email: String, password: String, fullName: String?): UserDto {
        return request("auth/register", "POST", authBody(email, password, fullName), authorized = false) {
            it.toUser()
        }
    }

    suspend fun login(email: String, password: String): TokenDto {
        return request("auth/login", "POST", authBody(email, password, null), authorized = false) {
            it.toToken()
        }.also { sessionManager.saveTokens(it.accessToken, it.refreshToken) }
    }

    suspend fun refresh(refreshToken: String = sessionManager.refreshToken.orEmpty()): TokenDto {
        return request("auth/refresh", "POST", JSONObject().put("refresh_token", refreshToken).asBody(), authorized = false) {
            it.toToken()
        }.also { sessionManager.saveTokens(it.accessToken, it.refreshToken) }
    }

    suspend fun logout(): ApiMessage {
        val refreshToken = sessionManager.refreshToken.orEmpty()
        return request("auth/logout", "POST", JSONObject().put("refresh_token", refreshToken).asBody()) {
            sessionManager.clear()
            ApiMessage(it.optString("message", "Logged out successfully"))
        }
    }

    suspend fun forgotPassword(email: String): ApiMessage {
        return request("auth/forgot-password", "POST", JSONObject().put("email", email).asBody(), authorized = false) {
            ApiMessage(it.optString("message"))
        }
    }

    suspend fun resetPassword(token: String, newPassword: String): ApiMessage {
        return request(
            "auth/reset-password",
            "POST",
            JSONObject().put("token", token).put("new_password", newPassword).asBody(),
            authorized = false,
        ) {
            ApiMessage(it.optString("message"))
        }
    }

    suspend fun verifyEmail(token: String): ApiMessage {
        return request("auth/verify", "POST", JSONObject().put("token", token).asBody(), authorized = false) {
            ApiMessage(it.optString("message"))
        }
    }

    suspend fun getProfile(): UserDto = request("users/me", "GET") { it.toUser() }

    suspend fun updateProfile(email: String?, fullName: String?, password: String?): UserDto {
        val body = JSONObject()
        email?.takeIf(String::isNotBlank)?.let { body.put("email", it) }
        fullName?.takeIf(String::isNotBlank)?.let { body.put("full_name", it) }
        password?.takeIf(String::isNotBlank)?.let { body.put("password", it) }
        return request("users/me", "PATCH", body.asBody()) { it.toUser() }
    }

    suspend fun sendChatMessage(message: String): ChatResponseDto {
        return request("chat", "POST", JSONObject().put("message", message).asBody()) {
            ChatResponseDto(
                intent = it.optString("intent"),
                reply = it.optString("reply"),
                structuredData = it.optJSONObject("structured_data")?.toStringMap().orEmpty(),
            )
        }
    }

    suspend fun getTasks(status: String? = null): List<TaskDto> {
        val path = if (status.isNullOrBlank()) "tasks" else "tasks?task_status=$status"
        return requestArray(path, "GET") { it.toTask() }
    }

    suspend fun getTask(taskId: Int): TaskDto = request("tasks/$taskId", "GET") { it.toTask() }

    suspend fun createTask(
        title: String,
        description: String?,
        dueDate: String?,
        priority: String,
        status: String,
        categoryId: Int?,
        isRecurring: Boolean,
    ): TaskDto {
        return request("tasks", "POST", taskBody(title, description, dueDate, priority, status, categoryId, isRecurring).asBody()) {
            it.toTask()
        }
    }

    suspend fun updateTask(
        taskId: Int,
        title: String?,
        description: String?,
        dueDate: String?,
        priority: String?,
        status: String?,
        categoryId: Int?,
        isRecurring: Boolean?,
    ): TaskDto {
        val body = JSONObject()
        title?.takeIf(String::isNotBlank)?.let { body.put("title", it) }
        description?.takeIf(String::isNotBlank)?.let { body.put("description", it) }
        dueDate?.takeIf(String::isNotBlank)?.let { body.put("due_date", it) }
        priority?.takeIf(String::isNotBlank)?.let { body.put("priority", it) }
        status?.takeIf(String::isNotBlank)?.let { body.put("status", it) }
        categoryId?.let { body.put("category_id", it) }
        isRecurring?.let { body.put("is_recurring", it) }
        return request("tasks/$taskId", "PATCH", body.asBody()) { it.toTask() }
    }

    suspend fun deleteTask(taskId: Int): ApiMessage {
        return request("tasks/$taskId", "DELETE") { ApiMessage(it.optString("message")) }
    }

    suspend fun createCategory(name: String, color: String?): CategoryDto {
        val body = JSONObject().put("name", name)
        color?.takeIf(String::isNotBlank)?.let { body.put("color", it) }
        return request("tasks/categories", "POST", body.asBody()) { it.toCategory() }
    }

    suspend fun search(query: String, limit: Int = 5): SearchResponseDto {
        return request("search", "POST", JSONObject().put("query", query).put("limit", limit).asBody()) {
            SearchResponseDto(
                query = it.optString("query"),
                results = it.optJSONArray("results").toList { item -> item.toSearchResult() },
            )
        }
    }

    suspend fun getMemories(): List<MemoryDto> = requestArray("memory", "GET") { it.toMemory() }

    suspend fun addMemory(conversation: String, summary: String, importanceScore: Double): MemoryDto {
        return request(
            "memory",
            "POST",
            JSONObject()
                .put("conversation", conversation.ifBlank { "[Manual Entry]" })
                .put("summary", summary)
                .put("importance_score", importanceScore)
                .asBody(),
        ) {
            it.toMemory()
        }
    }

    suspend fun getCalendarEvents(startDate: String? = null, endDate: String? = null): List<TaskDto> {
        val params = listOfNotNull(
            startDate?.takeIf(String::isNotBlank)?.let { "start_date=$it" },
            endDate?.takeIf(String::isNotBlank)?.let { "end_date=$it" },
        ).joinToString("&")
        val path = if (params.isBlank()) "calendar" else "calendar?$params"
        return requestArray(path, "GET") { it.toTask() }
    }

    suspend fun getAnalytics(): AnalyticsDto {
        return request("analytics", "GET") {
            val metrics = it.getJSONObject("metrics")
            AnalyticsDto(
                totalTasks = metrics.optInt("total_tasks"),
                completedTasks = metrics.optInt("completed_tasks"),
                pendingTasks = metrics.optInt("pending_tasks"),
                completionRate = metrics.optDouble("completion_rate"),
                categoryDistribution = metrics.optJSONObject("category_distribution").toIntMap(),
                priorityDistribution = metrics.optJSONObject("priority_distribution").toIntMap(),
            )
        }
    }

    private suspend fun <T> request(
        path: String,
        method: String,
        body: RequestBody? = null,
        authorized: Boolean = true,
        mapper: (JSONObject) -> T,
    ): T = withContext(Dispatchers.IO) {
        val builder = Request.Builder().url(config.baseUrl.trimEnd('/') + "/" + path)
        if (authorized) {
            val token = sessionManager.accessToken.orEmpty()
            check(token.isNotBlank()) { "Please login first." }
            builder.addHeader("Authorization", "Bearer $token")
        }

        val request = builder.method(method, if (method == "GET") null else body ?: EMPTY_BODY).build()
        client.newCall(request).execute().use { response ->
            val responseBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IllegalStateException(parseError(responseBody, response.code))
            mapper(JSONObject(responseBody.ifBlank { "{}" }))
        }
    }

    private suspend fun <T> requestArray(
        path: String,
        method: String,
        body: RequestBody? = null,
        mapper: (JSONObject) -> T,
    ): List<T> = withContext(Dispatchers.IO) {
        val token = sessionManager.accessToken.orEmpty()
        check(token.isNotBlank()) { "Please login first." }

        val request = Request.Builder()
            .url(config.baseUrl.trimEnd('/') + "/" + path)
            .addHeader("Authorization", "Bearer $token")
            .method(method, if (method == "GET") null else body ?: EMPTY_BODY)
            .build()

        client.newCall(request).execute().use { response ->
            val responseBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IllegalStateException(parseError(responseBody, response.code))
            JSONArray(responseBody).toList(mapper)
        }
    }

    private fun authBody(email: String, password: String, fullName: String?): RequestBody {
        val body = JSONObject().put("email", email).put("password", password)
        fullName?.takeIf(String::isNotBlank)?.let { body.put("full_name", it) }
        return body.asBody()
    }

    private fun taskBody(
        title: String,
        description: String?,
        dueDate: String?,
        priority: String,
        status: String,
        categoryId: Int?,
        isRecurring: Boolean,
    ): JSONObject {
        val body = JSONObject()
            .put("title", title)
            .put("priority", priority)
            .put("status", status)
            .put("is_recurring", isRecurring)
        description?.takeIf(String::isNotBlank)?.let { body.put("description", it) }
        dueDate?.takeIf(String::isNotBlank)?.let { body.put("due_date", it) }
        categoryId?.let { body.put("category_id", it) }
        return body
    }

    private fun parseError(body: String, code: Int): String {
        return runCatching {
            val detail = JSONObject(body).opt("detail")
            when (detail) {
                is String -> detail
                null -> "Request failed with HTTP $code"
                else -> detail.toString()
            }
        }.getOrDefault("Request failed with HTTP $code")
    }

    private fun JSONObject.asBody(): RequestBody = toString().toRequestBody(JSON_MEDIA_TYPE)

    private fun JSONObject.toToken(): TokenDto {
        return TokenDto(
            accessToken = getString("access_token"),
            refreshToken = getString("refresh_token"),
            tokenType = optString("token_type", "bearer"),
        )
    }

    private fun JSONObject.toUser(): UserDto {
        return UserDto(
            id = getInt("id"),
            email = getString("email"),
            fullName = optNullableString("full_name"),
            role = optString("role", "user"),
            isActive = optBoolean("is_active"),
            isVerified = optBoolean("is_verified"),
            createdAt = optString("created_at"),
        )
    }

    private fun JSONObject.toCategory(): CategoryDto {
        return CategoryDto(
            id = getInt("id"),
            userId = getInt("user_id"),
            name = getString("name"),
            color = optNullableString("color"),
        )
    }

    private fun JSONObject.toReminder(): ReminderDto {
        return ReminderDto(
            id = getInt("id"),
            userId = getInt("user_id"),
            taskId = optNullableInt("task_id"),
            title = getString("title"),
            reminderTime = optString("reminder_time"),
            method = optString("method", "notification"),
            isSent = optBoolean("is_sent"),
            createdAt = optString("created_at"),
        )
    }

    private fun JSONObject.toRecurringTask(): RecurringTaskDto {
        return RecurringTaskDto(
            id = getInt("id"),
            taskId = getInt("task_id"),
            recurrencePattern = getString("recurrence_pattern"),
            interval = optInt("interval", 1),
            dayOfWeek = optNullableInt("day_of_week"),
            dayOfMonth = optNullableInt("day_of_month"),
        )
    }

    private fun JSONObject.toAttachment(): AttachmentDto {
        return AttachmentDto(
            id = getInt("id"),
            filename = getString("filename"),
            filePath = getString("file_path"),
            contentType = optNullableString("content_type"),
            createdAt = optString("created_at"),
        )
    }

    private fun JSONObject.toTask(): TaskDto {
        return TaskDto(
            id = getInt("id"),
            userId = getInt("user_id"),
            title = getString("title"),
            description = optNullableString("description"),
            dueDate = optNullableString("due_date"),
            priority = optString("priority", "normal"),
            status = optString("status", "pending"),
            categoryId = optNullableInt("category_id"),
            isRecurring = optBoolean("is_recurring"),
            createdAt = optString("created_at"),
            updatedAt = optString("updated_at"),
            category = optJSONObject("category")?.toCategory(),
            reminders = optJSONArray("reminders").toList { it.toReminder() },
            recurringRules = optJSONArray("recurring_rules").toList { it.toRecurringTask() },
            attachments = optJSONArray("attachments").toList { it.toAttachment() },
        )
    }

    private fun JSONObject.toSearchResult(): SearchResultDto {
        return SearchResultDto(
            type = optString("type"),
            id = getInt("id"),
            title = optString("title"),
            description = optNullableString("description"),
            similarity = optDouble("similarity"),
            timestamp = optString("timestamp"),
        )
    }

    private fun JSONObject.toMemory(): MemoryDto {
        return MemoryDto(
            id = getInt("id"),
            userId = getInt("user_id"),
            conversation = optString("conversation"),
            summary = optString("summary"),
            importanceScore = optDouble("importance_score", 1.0),
            createdAt = optString("created_at"),
            updatedAt = optString("updated_at"),
        )
    }

    private fun JSONObject?.toIntMap(): Map<String, Int> {
        if (this == null) return emptyMap()
        return keys().asSequence().associateWith { key -> optInt(key) }
    }

    private fun JSONObject.toStringMap(): Map<String, String> {
        return keys().asSequence().associateWith { key -> opt(key)?.toString().orEmpty() }
    }

    private fun JSONObject.optNullableString(name: String): String? {
        return if (isNull(name)) null else optString(name)
    }

    private fun JSONObject.optNullableInt(name: String): Int? {
        return if (isNull(name)) null else optInt(name)
    }

    private fun <T> JSONArray?.toList(mapper: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        return List(length()) { index -> mapper(getJSONObject(index)) }
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        val EMPTY_BODY = ByteArray(0).toRequestBody(JSON_MEDIA_TYPE)
    }
}
