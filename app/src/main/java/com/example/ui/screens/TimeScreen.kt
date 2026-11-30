package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.RoutineEntity
import com.example.data.local.entity.TaskEntity
import com.example.ui.LifeOsViewModel
import com.example.ui.components.LifeOsCard
import com.example.ui.components.LifeOsProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.screens.time.ConfirmDeleteDialog
import com.example.ui.screens.time.CreateOrEditRoutineDialog
import com.example.ui.screens.time.CreateOrEditTaskDialog
import com.example.ui.screens.time.DetailedTaskCard
import com.example.ui.screens.time.RescheduleTaskDialog
import com.example.ui.screens.time.RoutineGroupCard
import com.example.ui.screens.time.TimeEmptyState
import com.example.ui.screens.time.TimeFilterChips
import com.example.ui.screens.time.TimePageHeader
import com.example.ui.screens.time.WeeklyPlannerStrip
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TimeScreen(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val timeFilter by viewModel.timeFilter.collectAsStateWithLifecycle()
    val weekOffset by viewModel.weekOffset.collectAsStateWithLifecycle()

    // Dialog control states
    var showCreateTaskDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskEntity?>(null) }
    var taskToReschedule by remember { mutableStateOf<TaskEntity?>(null) }
    var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }

    var showCreateRoutineDialog by remember { mutableStateOf(false) }
    var routineDefaultPeriod by remember { mutableStateOf("Morning") }
    var routineToEdit by remember { mutableStateOf<RoutineEntity?>(null) }
    var routineToDeleteId by remember { mutableStateOf<Long?>(null) }

    // Routines by period
    val morningRoutines = routines.filter { it.period == "Morning" }
    val afternoonRoutines = routines.filter { it.period == "Afternoon" }
    val eveningRoutines = routines.filter { it.period == "Evening" }

    // Filtered tasks logic
    val filteredTasks = remember(tasks, timeFilter, selectedDay) {
        when (timeFilter) {
            "Today" -> tasks.filter { it.dayOfWeek.equals(selectedDay, ignoreCase = true) }
            "Upcoming" -> tasks.filter { !it.isCompleted }
            "High Priority" -> tasks.filter { it.priority == "High" || it.isPriority }
            "Completed" -> tasks.filter { it.isCompleted }
            "All" -> tasks
            else -> tasks
        }
    }

    val totalTaskCount = filteredTasks.size
    val completedTaskCount = filteredTasks.count { it.isCompleted }
    val velocityPercent = if (totalTaskCount > 0) (completedTaskCount * 100) / totalTaskCount else 0

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateTaskDialog = true },
                containerColor = GoldPrimary,
                contentColor = DarkSurface,
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("time_routine_screen"),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Header with title, subtitle, date and Add Task button
            item {
                TimePageHeader(
                    onAddTaskClick = { showCreateTaskDialog = true }
                )
            }

            // 2. Interactive 7-Day Weekly Planner Strip with week switcher
            item {
                WeeklyPlannerStrip(
                    selectedDay = selectedDay,
                    weekOffset = weekOffset,
                    allTasks = tasks,
                    onSelectDay = { day ->
                        viewModel.selectDay(day)
                        // If user selects a specific day on the calendar, set filter to Today for day view
                        if (timeFilter != "Today") {
                            viewModel.setTimeFilter("Today")
                        }
                    },
                    onPrevWeek = { viewModel.prevWeek() },
                    onNextWeek = { viewModel.nextWeek() },
                    onResetToCurrentWeek = { viewModel.resetToCurrentWeek() }
                )
            }

            // 3. Quick Filter Chips
            item {
                TimeFilterChips(
                    selectedFilter = timeFilter,
                    onFilterSelected = { filter -> viewModel.setTimeFilter(filter) }
                )
            }

            // 4. Daily Execution Velocity Card
            item {
                LifeOsCard(
                    backgroundColor = DarkSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daily Execution Velocity",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$completedTaskCount of $totalTaskCount tasks completed in this view",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Text(
                            text = "$velocityPercent%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (velocityPercent == 100 && totalTaskCount > 0) EmeraldSuccess else GoldPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LifeOsProgressBar(
                        progressPercent = velocityPercent,
                        barColor = if (velocityPercent == 100 && totalTaskCount > 0) EmeraldSuccess else GoldPrimary
                    )
                }
            }

            // 5. Daily Routines Section (Only shown when viewing Today or All)
            if (timeFilter == "Today" || timeFilter == "All") {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        SectionHeader(
                            title = "Daily Priming & Shutdown Routines",
                            subtitle = "Anchor non-negotiable physiological and mental habits"
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        RoutineGroupCard(
                            period = "Morning",
                            routines = morningRoutines,
                            onAddRoutineClick = { period ->
                                routineDefaultPeriod = period
                                showCreateRoutineDialog = true
                            },
                            onToggleRoutine = { id, completed ->
                                viewModel.toggleRoutine(id, completed)
                            },
                            onEditRoutine = { routine ->
                                routineToEdit = routine
                            },
                            onDeleteRoutine = { id ->
                                routineToDeleteId = id
                            }
                        )

                        if (afternoonRoutines.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            RoutineGroupCard(
                                period = "Afternoon",
                                routines = afternoonRoutines,
                                onAddRoutineClick = { period ->
                                    routineDefaultPeriod = period
                                    showCreateRoutineDialog = true
                                },
                                onToggleRoutine = { id, completed ->
                                    viewModel.toggleRoutine(id, completed)
                                },
                                onEditRoutine = { routine ->
                                    routineToEdit = routine
                                },
                                onDeleteRoutine = { id ->
                                    routineToDeleteId = id
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        RoutineGroupCard(
                            period = "Evening",
                            routines = eveningRoutines,
                            onAddRoutineClick = { period ->
                                routineDefaultPeriod = period
                                showCreateRoutineDialog = true
                            },
                            onToggleRoutine = { id, completed ->
                                viewModel.toggleRoutine(id, completed)
                            },
                            onEditRoutine = { routine ->
                                routineToEdit = routine
                            },
                            onDeleteRoutine = { id ->
                                routineToDeleteId = id
                            }
                        )
                    }
                }
            }

            // 6. Tasks Section Header
            item {
                val sectionTitle = when (timeFilter) {
                    "Today" -> "Tasks for $selectedDay"
                    "Upcoming" -> "Upcoming Strategic Tasks"
                    "High Priority" -> "High-Leverage Priorities"
                    "Completed" -> "Execution Record (Completed)"
                    else -> "All Scheduled Tasks"
                }
                val sectionSubtitle = when (timeFilter) {
                    "Today" -> "Prioritized execution sequence for maximum momentum"
                    "Upcoming" -> "Active pipeline of future commitments"
                    "High Priority" -> "The 20% needle-movers driving 80% of life impact"
                    "Completed" -> "Proof of compounding daily consistency"
                    else -> "Complete system overview across all planning blocks"
                }

                SectionHeader(
                    title = sectionTitle,
                    subtitle = sectionSubtitle,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 7. Task items or empty state
            if (filteredTasks.isEmpty()) {
                item {
                    TimeEmptyState(
                        filter = timeFilter,
                        onAddTaskClick = { showCreateTaskDialog = true },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    val linkedGoal = goals.firstOrNull { it.id == task.goalId }
                    DetailedTaskCard(
                        task = task,
                        relatedGoal = linkedGoal,
                        onToggleCompleted = { completed ->
                            viewModel.toggleTask(task.id, completed)
                        },
                        onEdit = {
                            taskToEdit = task
                        },
                        onReschedule = {
                            taskToReschedule = task
                        },
                        onDelete = {
                            taskToDelete = task
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }

    // Dialogs
    // 1. Create Task Dialog
    if (showCreateTaskDialog) {
        CreateOrEditTaskDialog(
            initialTask = null,
            defaultDay = selectedDay,
            availableGoals = goals,
            onDismiss = { showCreateTaskDialog = false },
            onSave = { title, desc, day, time, endTime, priority, cat, goalId, notes ->
                viewModel.createDetailedTask(
                    title = title,
                    description = desc,
                    category = cat,
                    dayOfWeek = day,
                    scheduledTime = time,
                    endTime = endTime,
                    priority = priority,
                    goalId = goalId,
                    notes = notes
                )
                showCreateTaskDialog = false
            }
        )
    }

    // 2. Edit Task Dialog
    taskToEdit?.let { task ->
        CreateOrEditTaskDialog(
            initialTask = task,
            defaultDay = task.dayOfWeek,
            availableGoals = goals,
            onDismiss = { taskToEdit = null },
            onSave = { title, desc, day, time, endTime, priority, cat, goalId, notes ->
                viewModel.updateTask(
                    task.copy(
                        title = title,
                        description = desc,
                        dayOfWeek = day,
                        scheduledTime = time,
                        endTime = endTime,
                        priority = priority,
                        category = cat,
                        goalId = goalId,
                        notes = notes,
                        isPriority = priority == "High"
                    )
                )
                taskToEdit = null
            }
        )
    }

    // 3. Reschedule Task Dialog
    taskToReschedule?.let { task ->
        RescheduleTaskDialog(
            task = task,
            onDismiss = { taskToReschedule = null },
            onReschedule = { newDay ->
                viewModel.rescheduleTask(task, newDay)
                taskToReschedule = null
            }
        )
    }

    // 4. Delete Task Confirmation Dialog
    taskToDelete?.let { task ->
        ConfirmDeleteDialog(
            itemType = "Task",
            itemTitle = task.title,
            onDismiss = { taskToDelete = null },
            onConfirm = {
                viewModel.deleteTask(task.id)
                taskToDelete = null
            }
        )
    }

    // 5. Create Routine Dialog
    if (showCreateRoutineDialog) {
        CreateOrEditRoutineDialog(
            initialRoutine = null,
            onDismiss = { showCreateRoutineDialog = false },
            onSave = { title, period, time, frequency, notes ->
                viewModel.addRoutine(title, period, time, frequency, notes)
                showCreateRoutineDialog = false
            }
        )
    }

    // 6. Edit Routine Dialog
    routineToEdit?.let { routine ->
        CreateOrEditRoutineDialog(
            initialRoutine = routine,
            onDismiss = { routineToEdit = null },
            onSave = { title, period, time, frequency, notes ->
                viewModel.updateRoutine(
                    routine.copy(
                        title = title,
                        period = period,
                        time = time,
                        frequency = frequency,
                        notes = notes
                    )
                )
                routineToEdit = null
            }
        )
    }

    // 7. Delete Routine Confirmation Dialog
    routineToDeleteId?.let { id ->
        val routine = routines.firstOrNull { it.id == id }
        ConfirmDeleteDialog(
            itemType = "Routine",
            itemTitle = routine?.title ?: "this routine",
            onDismiss = { routineToDeleteId = null },
            onConfirm = {
                viewModel.deleteRoutine(id)
                routineToDeleteId = null
            }
        )
    }
}
