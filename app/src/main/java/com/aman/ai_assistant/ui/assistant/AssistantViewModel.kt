package com.aman.ai_assistant.ui.assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aman.ai_assistant.data.local.SessionManager
import com.aman.ai_assistant.domain.model.AssistantMessage
import com.aman.ai_assistant.domain.model.MessageRole
import com.aman.ai_assistant.domain.repository.FastApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val repository: FastApiRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AssistantAppState(isLoggedIn = sessionManager.isLoggedIn))
    val uiState: StateFlow<AssistantAppState> = _uiState.asStateFlow()

    init {
        if (sessionManager.isLoggedIn) refreshAll()
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab, errorMessage = null, statusMessage = null) }
        when (tab) {
            AppTab.Tasks -> loadTasks()
            AppTab.Memory -> loadMemories()
            AppTab.Calendar -> loadCalendar()
            AppTab.Analytics -> loadAnalytics()
            AppTab.Profile -> loadProfile()
            else -> Unit
        }
    }

    fun updateAuthEmail(value: String) = update { copy(authEmail = value) }
    fun updateAuthPassword(value: String) = update { copy(authPassword = value) }
    fun updateAuthFullName(value: String) = update { copy(authFullName = value) }
    fun updateTokenInput(value: String) = update { copy(tokenInput = value) }
    fun updateNewPassword(value: String) = update { copy(newPassword = value) }
    fun updateChatInput(value: String) = update { copy(chatInput = value) }
    fun updateTaskTitle(value: String) = update { copy(taskTitle = value) }
    fun updateTaskDescription(value: String) = update { copy(taskDescription = value) }
    fun updateTaskDueDate(value: String) = update { copy(taskDueDate = value) }
    fun updateTaskPriority(value: String) = update { copy(taskPriority = value) }
    fun updateTaskIdLookup(value: String) = update { copy(taskIdLookup = value) }
    fun updateCategoryName(value: String) = update { copy(categoryName = value) }
    fun updateCategoryColor(value: String) = update { copy(categoryColor = value) }
    fun updateSearchQuery(value: String) = update { copy(searchQuery = value) }
    fun updateMemorySummary(value: String) = update { copy(memorySummary = value) }
    fun updateMemoryImportance(value: String) = update { copy(memoryImportance = value) }
    fun updateCalendarStart(value: String) = update { copy(calendarStart = value) }
    fun updateCalendarEnd(value: String) = update { copy(calendarEnd = value) }

    fun login() = launchWithLoading {
        repository.login(uiState.value.authEmail.trim(), uiState.value.authPassword)
            .onSuccess {
                _uiState.update { state ->
                    state.copy(
                        isLoggedIn = true,
                        statusMessage = "Logged in",
                        authPassword = "",
                        messages = state.messages + AssistantMessage(
                            role = MessageRole.System,
                            content = "Session connected to FastAPI.",
                        ),
                    )
                }
                refreshAll()
            }
            .applyFailure()
    }

    fun register() = launchWithLoading {
        repository.register(uiState.value.authEmail.trim(), uiState.value.authPassword, uiState.value.authFullName.trim())
            .onSuccess { user ->
                _uiState.update { it.copy(statusMessage = "Registered ${user.email}. You can login now.") }
            }
            .applyFailure()
    }

    fun forgotPassword() = launchWithLoading {
        repository.forgotPassword(uiState.value.authEmail.trim()).onSuccessMessage().applyFailure()
    }

    fun refreshToken() = launchWithLoading {
        repository.refresh()
            .onSuccess { _uiState.update { it.copy(statusMessage = "Access token refreshed") } }
            .applyFailure()
    }

    fun resetPassword() = launchWithLoading {
        repository.resetPassword(uiState.value.tokenInput.trim(), uiState.value.newPassword).onSuccessMessage().applyFailure()
    }

    fun verifyEmail() = launchWithLoading {
        repository.verifyEmail(uiState.value.tokenInput.trim()).onSuccessMessage().applyFailure()
    }

    fun logout() = launchWithLoading {
        repository.logout()
            .onSuccess {
                _uiState.value = AssistantAppState(statusMessage = it.message)
            }
            .onFailure {
                sessionManager.clear()
                _uiState.value = AssistantAppState(statusMessage = "Local session cleared")
            }
    }

    fun sendChat() = launchWithLoading {
        val message = uiState.value.chatInput.trim()
        if (message.isBlank()) return@launchWithLoading
        _uiState.update {
            it.copy(
                chatInput = "",
                messages = it.messages + AssistantMessage(role = MessageRole.User, content = message),
            )
        }
        repository.sendChatMessage(message)
            .onSuccess { response ->
                _uiState.update {
                    it.copy(
                        lastIntent = response.intent,
                        messages = it.messages + AssistantMessage(role = MessageRole.Assistant, content = response.reply),
                    )
                }
                refreshDashboardData()
            }
            .applyFailure()
    }

    fun loadTasks(status: String? = null) = launchWithLoading {
        repository.getTasks(status).onSuccess { tasks -> _uiState.update { it.copy(tasks = tasks) } }.applyFailure()
    }

    fun createTask() = launchWithLoading {
        val state = uiState.value
        repository.createTask(
            title = state.taskTitle.trim(),
            description = state.taskDescription.trim().ifBlank { null },
            dueDate = state.taskDueDate.trim().ifBlank { null },
            priority = state.taskPriority.trim().ifBlank { "normal" },
            status = "pending",
            categoryId = null,
            isRecurring = false,
        ).onSuccess { task ->
            _uiState.update {
                it.copy(
                    taskTitle = "",
                    taskDescription = "",
                    taskDueDate = "",
                    statusMessage = "Created task: ${task.title}",
                )
            }
            loadTasks()
        }.applyFailure()
    }

    fun loadTaskById() = launchWithLoading {
        val taskId = uiState.value.taskIdLookup.toIntOrNull()
        if (taskId == null) {
            _uiState.update { it.copy(errorMessage = "Enter a valid task id") }
            return@launchWithLoading
        }
        repository.getTask(taskId)
            .onSuccess { task -> _uiState.update { it.copy(tasks = listOf(task), statusMessage = "Loaded task #$taskId") } }
            .applyFailure()
    }

    fun completeTask(taskId: Int) = updateTaskStatus(taskId, "completed")
    fun reopenTask(taskId: Int) = updateTaskStatus(taskId, "pending")

    fun deleteTask(taskId: Int) = launchWithLoading {
        repository.deleteTask(taskId)
            .onSuccess { _uiState.update { it.copy(statusMessage = it.statusMessage ?: "Task deleted") }; loadTasks() }
            .applyFailure()
    }

    fun createCategory() = launchWithLoading {
        repository.createCategory(uiState.value.categoryName.trim(), uiState.value.categoryColor.trim())
            .onSuccess { category ->
                _uiState.update { it.copy(categoryName = "", statusMessage = "Created category: ${category.name}") }
            }
            .applyFailure()
    }

    fun search() = launchWithLoading {
        repository.search(uiState.value.searchQuery.trim(), 10)
            .onSuccess { response -> _uiState.update { it.copy(searchResults = response.results) } }
            .applyFailure()
    }

    fun loadMemories() = launchWithLoading {
        repository.getMemories().onSuccess { memories -> _uiState.update { it.copy(memories = memories) } }.applyFailure()
    }

    fun addMemory() = launchWithLoading {
        val importance = uiState.value.memoryImportance.toDoubleOrNull() ?: 1.0
        repository.addMemory("[Manual Entry]", uiState.value.memorySummary.trim(), importance)
            .onSuccess { memory ->
                _uiState.update { it.copy(memorySummary = "", statusMessage = "Saved memory #${memory.id}") }
                loadMemories()
            }
            .applyFailure()
    }

    fun loadCalendar() = launchWithLoading {
        repository.getCalendarEvents(uiState.value.calendarStart.trim().ifBlank { null }, uiState.value.calendarEnd.trim().ifBlank { null })
            .onSuccess { events -> _uiState.update { it.copy(calendarEvents = events) } }
            .applyFailure()
    }

    fun loadAnalytics() = launchWithLoading {
        repository.getAnalytics().onSuccess { analytics -> _uiState.update { it.copy(analytics = analytics) } }.applyFailure()
    }

    fun loadProfile() = launchWithLoading {
        repository.getProfile().onSuccess { profile -> _uiState.update { it.copy(profile = profile) } }.applyFailure()
    }

    fun updateProfile() = launchWithLoading {
        val state = uiState.value
        repository.updateProfile(
            email = state.authEmail.trim().ifBlank { null },
            fullName = state.authFullName.trim().ifBlank { null },
            password = state.newPassword.ifBlank { null },
        ).onSuccess { profile ->
            _uiState.update { it.copy(profile = profile, newPassword = "", statusMessage = "Profile updated") }
        }.applyFailure()
    }

    private fun updateTaskStatus(taskId: Int, status: String) = launchWithLoading {
        repository.updateTask(taskId, null, null, null, null, status, null, null)
            .onSuccess { loadTasks() }
            .applyFailure()
    }

    private fun refreshAll() {
        loadProfile()
        refreshDashboardData()
    }

    private fun refreshDashboardData() {
        loadTasks()
        loadCalendar()
        loadAnalytics()
        loadMemories()
    }

    private fun launchWithLoading(block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, statusMessage = null) }
            block()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun update(reducer: AssistantAppState.() -> AssistantAppState) {
        _uiState.update { it.reducer().copy(errorMessage = null, statusMessage = null) }
    }

    private fun <T> Result<T>.applyFailure(): Result<T> {
        onFailure { throwable ->
            _uiState.update { it.copy(errorMessage = throwable.message ?: "Request failed") }
        }
        return this
    }

    private fun Result<com.aman.ai_assistant.data.remote.ApiMessage>.onSuccessMessage() =
        onSuccess { message -> _uiState.update { it.copy(statusMessage = message.message) } }
}
