package com.aman.ai_assistant.ui.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aman.ai_assistant.data.remote.AnalyticsDto
import com.aman.ai_assistant.data.remote.MemoryDto
import com.aman.ai_assistant.data.remote.SearchResultDto
import com.aman.ai_assistant.data.remote.TaskDto
import com.aman.ai_assistant.domain.model.AssistantMessage
import com.aman.ai_assistant.domain.model.MessageRole
import com.aman.ai_assistant.ui.theme.Ai_AssistantTheme

@Composable
fun AssistantRoute(
    viewModel: AssistantViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    AssistantScreen(
        state = uiState,
        actions = AssistantActions(
            onEmail = viewModel::updateAuthEmail,
            onPassword = viewModel::updateAuthPassword,
            onFullName = viewModel::updateAuthFullName,
            onToken = viewModel::updateTokenInput,
            onNewPassword = viewModel::updateNewPassword,
            onLogin = viewModel::login,
            onRegister = viewModel::register,
            onForgotPassword = viewModel::forgotPassword,
            onRefreshToken = viewModel::refreshToken,
            onResetPassword = viewModel::resetPassword,
            onVerifyEmail = viewModel::verifyEmail,
            onLogout = viewModel::logout,
            onTab = viewModel::selectTab,
            onChatInput = viewModel::updateChatInput,
            onSendChat = viewModel::sendChat,
            onTaskTitle = viewModel::updateTaskTitle,
            onTaskDescription = viewModel::updateTaskDescription,
            onTaskDueDate = viewModel::updateTaskDueDate,
            onTaskPriority = viewModel::updateTaskPriority,
            onTaskIdLookup = viewModel::updateTaskIdLookup,
            onCreateTask = viewModel::createTask,
            onLoadTaskById = viewModel::loadTaskById,
            onCompleteTask = viewModel::completeTask,
            onReopenTask = viewModel::reopenTask,
            onDeleteTask = viewModel::deleteTask,
            onLoadTasks = { viewModel.loadTasks() },
            onCategoryName = viewModel::updateCategoryName,
            onCategoryColor = viewModel::updateCategoryColor,
            onCreateCategory = viewModel::createCategory,
            onSearchQuery = viewModel::updateSearchQuery,
            onSearch = viewModel::search,
            onMemorySummary = viewModel::updateMemorySummary,
            onMemoryImportance = viewModel::updateMemoryImportance,
            onAddMemory = viewModel::addMemory,
            onLoadMemory = viewModel::loadMemories,
            onCalendarStart = viewModel::updateCalendarStart,
            onCalendarEnd = viewModel::updateCalendarEnd,
            onLoadCalendar = viewModel::loadCalendar,
            onLoadAnalytics = viewModel::loadAnalytics,
            onLoadProfile = viewModel::loadProfile,
            onUpdateProfile = viewModel::updateProfile,
        ),
    )
}

data class AssistantActions(
    val onEmail: (String) -> Unit,
    val onPassword: (String) -> Unit,
    val onFullName: (String) -> Unit,
    val onToken: (String) -> Unit,
    val onNewPassword: (String) -> Unit,
    val onLogin: () -> Unit,
    val onRegister: () -> Unit,
    val onForgotPassword: () -> Unit,
    val onRefreshToken: () -> Unit,
    val onResetPassword: () -> Unit,
    val onVerifyEmail: () -> Unit,
    val onLogout: () -> Unit,
    val onTab: (AppTab) -> Unit,
    val onChatInput: (String) -> Unit,
    val onSendChat: () -> Unit,
    val onTaskTitle: (String) -> Unit,
    val onTaskDescription: (String) -> Unit,
    val onTaskDueDate: (String) -> Unit,
    val onTaskPriority: (String) -> Unit,
    val onTaskIdLookup: (String) -> Unit,
    val onCreateTask: () -> Unit,
    val onLoadTaskById: () -> Unit,
    val onCompleteTask: (Int) -> Unit,
    val onReopenTask: (Int) -> Unit,
    val onDeleteTask: (Int) -> Unit,
    val onLoadTasks: () -> Unit,
    val onCategoryName: (String) -> Unit,
    val onCategoryColor: (String) -> Unit,
    val onCreateCategory: () -> Unit,
    val onSearchQuery: (String) -> Unit,
    val onSearch: () -> Unit,
    val onMemorySummary: (String) -> Unit,
    val onMemoryImportance: (String) -> Unit,
    val onAddMemory: () -> Unit,
    val onLoadMemory: () -> Unit,
    val onCalendarStart: (String) -> Unit,
    val onCalendarEnd: (String) -> Unit,
    val onLoadCalendar: () -> Unit,
    val onLoadAnalytics: () -> Unit,
    val onLoadProfile: () -> Unit,
    val onUpdateProfile: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantScreen(
    state: AssistantAppState,
    actions: AssistantActions,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AI Assistant", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (state.isLoggedIn) "FastAPI workspace connected" else "Connect to your FastAPI backend",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(22.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                    if (state.isLoggedIn) TextButton(onClick = actions.onLogout) { Text("Logout") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
        ) {
            StatusStrip(state.statusMessage, state.errorMessage)
            if (!state.isLoggedIn) {
                AuthScreen(state, actions)
            } else {
                TabRow(state.selectedTab, actions.onTab)
                when (state.selectedTab) {
                    AppTab.Chat -> ChatPanel(state, actions)
                    AppTab.Tasks -> TasksPanel(state, actions)
                    AppTab.Search -> SearchPanel(state, actions)
                    AppTab.Memory -> MemoryPanel(state, actions)
                    AppTab.Calendar -> CalendarPanel(state, actions)
                    AppTab.Analytics -> AnalyticsPanel(state.analytics, actions.onLoadAnalytics)
                    AppTab.Profile -> ProfilePanel(state, actions)
                }
            }
        }
    }
}

@Composable
private fun StatusStrip(status: String?, error: String?) {
    val message = error ?: status ?: return
    val isError = error != null
    Surface(
        color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun AuthScreen(state: AssistantAppState, actions: AssistantActions) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            SectionTitle("Account")
            OutlinedTextField(state.authEmail, actions.onEmail, Modifier.fillMaxWidth(), label = { Text("Email") })
            OutlinedTextField(
                state.authPassword,
                actions.onPassword,
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
            )
            OutlinedTextField(
                state.authFullName,
                actions.onFullName,
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                label = { Text("Full name") },
            )
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(actions.onLogin, enabled = state.authEmail.isNotBlank() && state.authPassword.isNotBlank()) { Text("Login") }
                OutlinedButton(actions.onRegister, enabled = state.authEmail.isNotBlank() && state.authPassword.isNotBlank()) { Text("Register") }
            }
        }
        item {
            SectionTitle("Recovery")
            OutlinedTextField(state.tokenInput, actions.onToken, Modifier.fillMaxWidth(), label = { Text("Reset or verify token") })
            OutlinedTextField(
                state.newPassword,
                actions.onNewPassword,
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                label = { Text("New password") },
                visualTransformation = PasswordVisualTransformation(),
            )
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(actions.onForgotPassword) { Text("Forgot") }
                OutlinedButton(actions.onResetPassword, enabled = state.tokenInput.isNotBlank() && state.newPassword.isNotBlank()) { Text("Reset") }
                OutlinedButton(actions.onVerifyEmail, enabled = state.tokenInput.isNotBlank()) { Text("Verify") }
            }
        }
    }
}

@Composable
private fun TabRow(selected: AppTab, onTab: (AppTab) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(AppTab.entries) { tab ->
            FilterChip(
                selected = tab == selected,
                onClick = { onTab(tab) },
                label = { Text(tab.title) },
            )
        }
    }
}

@Composable
private fun ChatPanel(state: AssistantAppState, actions: AssistantActions) {
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            state.lastIntent?.let {
                item { AssistChip(onClick = {}, label = { Text("Intent: $it") }) }
            }
            items(state.messages, key = { it.id }) { message -> MessageBubble(message) }
        }
        Surface(
            tonalElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.chatInput,
                    onValueChange = actions.onChatInput,
                    modifier = Modifier.weight(1f),
                    minLines = 1,
                    maxLines = 4,
                    label = { Text("Message") },
                )
                Button(actions.onSendChat, enabled = state.chatInput.isNotBlank()) { Text("Send") }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: AssistantMessage) {
    val isUser = message.role == MessageRole.User
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(if (isUser) 0.84f else 0.92f),
        ) {
            Text(message.content, Modifier.padding(12.dp))
        }
    }
}

@Composable
private fun TasksPanel(state: AssistantAppState, actions: AssistantActions) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SectionTitle("Create Task")
            OutlinedTextField(state.taskTitle, actions.onTaskTitle, Modifier.fillMaxWidth(), label = { Text("Title") })
            OutlinedTextField(state.taskDescription, actions.onTaskDescription, Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text("Description") })
            OutlinedTextField(state.taskDueDate, actions.onTaskDueDate, Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text("Due date ISO, optional") })
            OutlinedTextField(state.taskPriority, actions.onTaskPriority, Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text("Priority: low, normal, high") })
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(actions.onCreateTask, enabled = state.taskTitle.isNotBlank()) { Text("Create") }
                OutlinedButton(actions.onLoadTasks) { Text("Refresh") }
            }
        }
        item {
            SectionTitle("Find Task")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(state.taskIdLookup, actions.onTaskIdLookup, Modifier.weight(1f), label = { Text("Task id") })
                OutlinedButton(actions.onLoadTaskById, enabled = state.taskIdLookup.isNotBlank()) { Text("Load") }
            }
        }
        item {
            SectionTitle("Create Category")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(state.categoryName, actions.onCategoryName, Modifier.weight(1f), label = { Text("Name") })
                OutlinedTextField(state.categoryColor, actions.onCategoryColor, Modifier.weight(1f), label = { Text("Color") })
            }
            OutlinedButton(actions.onCreateCategory, enabled = state.categoryName.isNotBlank(), modifier = Modifier.padding(top = 8.dp)) { Text("Add category") }
        }
        items(state.tasks, key = { it.id }) { task ->
            TaskCard(task, actions)
        }
    }
}

@Composable
private fun TaskCard(task: TaskDto, actions: AssistantActions) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(task.title, fontWeight = FontWeight.SemiBold)
            task.description?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Text("${task.priority} | ${task.status}${task.dueDate?.let { " | $it" }.orEmpty()}", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (task.status == "completed") {
                    OutlinedButton({ actions.onReopenTask(task.id) }) { Text("Reopen") }
                } else {
                    OutlinedButton({ actions.onCompleteTask(task.id) }) { Text("Complete") }
                }
                TextButton({ actions.onDeleteTask(task.id) }) { Text("Delete") }
            }
        }
    }
}

@Composable
private fun SearchPanel(state: AssistantAppState, actions: AssistantActions) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SectionTitle("Semantic Search")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(state.searchQuery, actions.onSearchQuery, Modifier.weight(1f), label = { Text("Search tasks, chats, memory") })
                Button(actions.onSearch, enabled = state.searchQuery.isNotBlank()) { Text("Search") }
            }
        }
        items(state.searchResults, key = { "${it.type}-${it.id}" }) { result -> SearchCard(result) }
    }
}

@Composable
private fun SearchCard(result: SearchResultDto) {
    Card {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(result.title, fontWeight = FontWeight.SemiBold)
            Text("${result.type} | ${"%.2f".format(result.similarity)}", style = MaterialTheme.typography.bodySmall)
            result.description?.let { Text(it, maxLines = 3, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@Composable
private fun MemoryPanel(state: AssistantAppState, actions: AssistantActions) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SectionTitle("Long-Term Memory")
            OutlinedTextField(state.memorySummary, actions.onMemorySummary, Modifier.fillMaxWidth(), minLines = 2, label = { Text("Memory summary") })
            OutlinedTextField(state.memoryImportance, actions.onMemoryImportance, Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text("Importance") })
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(actions.onAddMemory, enabled = state.memorySummary.isNotBlank()) { Text("Save") }
                OutlinedButton(actions.onLoadMemory) { Text("Refresh") }
            }
        }
        items(state.memories, key = { it.id }) { memory -> MemoryCard(memory) }
    }
}

@Composable
private fun MemoryCard(memory: MemoryDto) {
    Card {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(memory.summary, fontWeight = FontWeight.SemiBold)
            Text("Importance ${memory.importanceScore} | ${memory.createdAt}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CalendarPanel(state: AssistantAppState, actions: AssistantActions) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SectionTitle("Calendar")
            OutlinedTextField(state.calendarStart, actions.onCalendarStart, Modifier.fillMaxWidth(), label = { Text("Start ISO, optional") })
            OutlinedTextField(state.calendarEnd, actions.onCalendarEnd, Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text("End ISO, optional") })
            Button(actions.onLoadCalendar, modifier = Modifier.padding(top = 10.dp)) { Text("Load events") }
        }
        items(state.calendarEvents, key = { it.id }) { task -> TaskCard(task, actions) }
    }
}

@Composable
private fun AnalyticsPanel(analytics: AnalyticsDto?, onRefresh: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SectionTitle("Analytics")
            OutlinedButton(onRefresh) { Text("Refresh") }
        }
        item {
            if (analytics == null) {
                Text("No analytics loaded yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Card {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Completion ${analytics.completionRate}%", fontWeight = FontWeight.SemiBold)
                        Text("Total ${analytics.totalTasks} | Completed ${analytics.completedTasks} | Pending ${analytics.pendingTasks}")
                        Text("Priority: ${analytics.priorityDistribution}")
                        Text("Categories: ${analytics.categoryDistribution}")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePanel(state: AssistantAppState, actions: AssistantActions) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SectionTitle("Profile")
            state.profile?.let {
                Text(it.email, fontWeight = FontWeight.SemiBold)
                Text("${it.fullName.orEmpty()} | ${it.role} | verified: ${it.isVerified}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(actions.onRefreshToken, modifier = Modifier.padding(top = 10.dp)) { Text("Refresh token") }
            OutlinedTextField(state.authEmail, actions.onEmail, Modifier.fillMaxWidth().padding(top = 12.dp), label = { Text("New email") })
            OutlinedTextField(state.authFullName, actions.onFullName, Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text("New full name") })
            OutlinedTextField(
                state.newPassword,
                actions.onNewPassword,
                Modifier.fillMaxWidth().padding(top = 8.dp),
                label = { Text("New password") },
                visualTransformation = PasswordVisualTransformation(),
            )
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(actions.onUpdateProfile) { Text("Update") }
                OutlinedButton(actions.onLoadProfile) { Text("Refresh") }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Preview(showBackground = true)
@Composable
private fun AssistantScreenPreview() {
    Ai_AssistantTheme(dynamicColor = false) {
        AssistantScreen(
            state = AssistantAppState(isLoggedIn = true),
            actions = AssistantActions(
                onEmail = {}, onPassword = {}, onFullName = {}, onToken = {}, onNewPassword = {},
                onLogin = {}, onRegister = {}, onForgotPassword = {}, onResetPassword = {}, onVerifyEmail = {},
                onRefreshToken = {}, onLogout = {}, onTab = {}, onChatInput = {}, onSendChat = {},
                onTaskTitle = {}, onTaskDescription = {}, onTaskDueDate = {}, onTaskPriority = {}, onTaskIdLookup = {},
                onCreateTask = {}, onLoadTaskById = {}, onCompleteTask = {}, onReopenTask = {}, onDeleteTask = {}, onLoadTasks = {},
                onCategoryName = {}, onCategoryColor = {}, onCreateCategory = {},
                onSearchQuery = {}, onSearch = {}, onMemorySummary = {}, onMemoryImportance = {}, onAddMemory = {},
                onLoadMemory = {}, onCalendarStart = {}, onCalendarEnd = {}, onLoadCalendar = {},
                onLoadAnalytics = {}, onLoadProfile = {}, onUpdateProfile = {},
            ),
        )
    }
}
