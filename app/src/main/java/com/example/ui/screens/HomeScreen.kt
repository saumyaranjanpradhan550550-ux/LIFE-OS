package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LifeModule
import com.example.ui.LifeOsViewModel
import com.example.ui.components.ActiveGoalsSection
import com.example.ui.components.AiLifeIntelligenceCard
import com.example.ui.components.DailyScheduleSection
import com.example.ui.components.DashboardTopHeader
import com.example.ui.components.HeroDailyOverview
import com.example.ui.components.LifeModuleGridCard
import com.example.ui.components.PersonalGrowthSection
import com.example.ui.components.QuickActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TodaysFocusSection
import com.example.ui.components.WeeklyOverviewSection
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    viewModel: LifeOsViewModel,
    onOpenAddGoal: () -> Unit,
    onOpenAddTask: () -> Unit,
    onOpenAddSkill: () -> Unit,
    onOpenAddNote: () -> Unit,
    onOpenReflection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val skills by viewModel.skills.collectAsStateWithLifecycle()
    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()

    var showNotificationBriefing by remember { mutableStateOf(false) }

    val completedTasksCount = remember(tasks) { tasks.count { it.isCompleted } }
    val totalTasksCount = remember(tasks) { tasks.size }
    val totalPracticeMinutes = remember(skills) { skills.sumOf { it.completedMinutes } }

    val enabledModuleIds = remember(userSettings.prominentModules) {
        userSettings.prominentModules.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
    }
    val sortedModules = remember(enabledModuleIds) {
        LifeModule.values().sortedByDescending { enabledModuleIds.contains(it.id.lowercase()) }
    }

    val todayDateString = remember {
        try {
            SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date())
        } catch (_: Exception) {
            "Today's Overview"
        }
    }

    val pendingTasks = remember(tasks) { tasks.filter { !it.isCompleted } }
    val highPriorityCount = remember(pendingTasks) { pendingTasks.count { it.isPriority } }
    val focusSummaryText = remember(pendingTasks.size, highPriorityCount) {
        if (pendingTasks.isEmpty()) {
            "All planned tasks completed • Clear focus horizon"
        } else {
            "$highPriorityCount high-leverage outcomes queued • ${pendingTasks.size} pending"
        }
    }

    val dynamicLifeScore = remember(goals, tasks, skills) {
        val goalScore = if (goals.isNotEmpty()) goals.map { it.progress }.average() else 75.0
        val taskScore = if (tasks.isNotEmpty()) (tasks.count { it.isCompleted }.toDouble() / tasks.size) * 100 else 80.0
        val skillScore = if (skills.isNotEmpty()) {
            val totalGoal = skills.sumOf { it.weeklyGoalMinutes }.coerceAtLeast(1)
            (skills.sumOf { it.completedMinutes }.toDouble() / totalGoal * 100).coerceAtMost(100.0)
        } else 70.0
        ((goalScore * 0.4) + (taskScore * 0.4) + (skillScore * 0.2)).toInt().coerceIn(40, 100)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. TOP HEADER
        item {
            DashboardTopHeader(
                userName = userSettings.displayName.trim().split(" ").firstOrNull() ?: "Saumya",
                onOpenNotifications = { showNotificationBriefing = true },
                onOpenSettings = { viewModel.navigateTo("settings") }
            )
        }

        // 2. PERSONAL DAILY OVERVIEW (Hero Command Center)
        item {
            HeroDailyOverview(
                dateString = todayDateString,
                focusSummary = focusSummaryText,
                lifeScore = dynamicLifeScore,
                onPlanMyDayClick = { viewModel.navigateTo("time") }
            )
        }

        // 10. QUICK ACTIONS BAR
        item {
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionButton(
                    icon = Icons.Default.Flag,
                    label = "Create Goal",
                    onClick = onOpenAddGoal,
                    accentColor = GoldPrimary
                )
                QuickActionButton(
                    icon = Icons.Default.Schedule,
                    label = "Add Task",
                    onClick = onOpenAddTask,
                    accentColor = SapphireAccent
                )
                QuickActionButton(
                    icon = Icons.Default.TrendingUp,
                    label = "Start Learning",
                    onClick = onOpenAddSkill,
                    accentColor = EmeraldSuccess
                )
                QuickActionButton(
                    icon = Icons.Default.NoteAdd,
                    label = "Add Note",
                    onClick = onOpenAddNote,
                    accentColor = androidx.compose.ui.graphics.Color(0xFFA78BFA)
                )
                QuickActionButton(
                    icon = Icons.Default.AutoAwesome,
                    label = "Ask AI",
                    onClick = { viewModel.navigateTo("ai") },
                    accentColor = GoldLight
                )
            }
        }

        // 3. TODAY'S FOCUS
        item {
            TodaysFocusSection(
                tasks = tasks,
                onToggleTask = { id, completed -> viewModel.toggleTask(id, completed) },
                onAddTaskClick = onOpenAddTask
            )
        }

        // 8. AI LIFE ASSISTANT
        item {
            AiLifeIntelligenceCard(
                onAskAiClick = { viewModel.navigateTo("ai") },
                onPromptClick = { prompt -> viewModel.sendAiMessageAndNavigate(prompt) }
            )
        }

        // 4. LIFE PROGRESS
        item {
            ActiveGoalsSection(
                goals = goals,
                onViewAllClick = { viewModel.navigateTo("goals") }
            )
        }

        // 5. PERSONAL GROWTH
        item {
            PersonalGrowthSection(
                skills = skills,
                onContinueLearningClick = { viewModel.navigateTo("skills") }
            )
        }

        // 6. DAILY SCHEDULE
        item {
            DailyScheduleSection(
                tasks = tasks,
                onToggleTask = { id, completed -> viewModel.toggleTask(id, completed) },
                onViewScheduleClick = { viewModel.navigateTo("time") }
            )
        }

        // 9. WEEKLY OVERVIEW
        item {
            WeeklyOverviewSection(
                completedTasksCount = completedTasksCount,
                totalTasksCount = totalTasksCount,
                activeGoalsCount = goals.size,
                practiceMinutes = totalPracticeMinutes
            )
        }

        // 7. LIFE OS MODULE GRID (The 7 Life Areas)
        item {
            SectionHeader(
                title = "Seven Life Architecture Modules",
                subtitle = "Complete personal operating system • Focus: ${userSettings.productivityStyle}"
            )
        }

        items(sortedModules, key = { it.id }) { mod ->
            LifeModuleGridCard(
                module = mod,
                onClick = { viewModel.navigateTo(mod.id) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    // Daily Briefing Dialog
    if (showNotificationBriefing) {
        AlertDialog(
            onDismissRequest = { showNotificationBriefing = false },
            containerColor = DarkSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = "Daily Strategic Briefing",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Good morning, Saumya. Here is your daily operational telemetry:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "• Today's Focus: 3 priorities scheduled",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "• Skill Engine: 18-day active streak in AI Engineering",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldLight
                            )
                            Text(
                                text = "• Liquid Reserves: $142,500 (+3.4% 30-day gain)",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSuccess
                            )
                            Text(
                                text = "• Strategic Pending: 1 decision matrix awaiting review",
                                style = MaterialTheme.typography.bodySmall,
                                color = SapphireAccent
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showNotificationBriefing = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                ) {
                    Text("Acknowledge", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
