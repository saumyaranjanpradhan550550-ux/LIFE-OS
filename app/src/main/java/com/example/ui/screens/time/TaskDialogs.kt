package com.example.ui.screens.time

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.RoutineEntity
import com.example.data.local.entity.TaskEntity
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldWarm
import com.example.ui.theme.RoseUrgent
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CreateTaskDialog(
    defaultDay: String = "Thu",
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, Boolean) -> Unit
) {
    CreateOrEditTaskDialog(
        initialTask = null,
        defaultDay = defaultDay,
        availableGoals = emptyList(),
        onDismiss = onDismiss,
        onSave = { title, desc, day, time, endTime, priority, cat, goalId, notes ->
            val timeEst = if (time.isNotBlank() && endTime.isNotBlank()) "$time - $endTime" else time
            onConfirm(title, cat, day, timeEst, time, priority, priority == "High")
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateOrEditTaskDialog(
    initialTask: TaskEntity? = null,
    defaultDay: String = "Thu",
    availableGoals: List<GoalEntity> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        dayOfWeek: String,
        scheduledTime: String,
        endTime: String,
        priority: String,
        category: String,
        goalId: Long?,
        notes: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var description by remember { mutableStateOf(initialTask?.description ?: "") }
    var dayOfWeek by remember { mutableStateOf(initialTask?.dayOfWeek ?: defaultDay) }
    var scheduledTime by remember { mutableStateOf(initialTask?.scheduledTime ?: "") }
    var endTime by remember { mutableStateOf(initialTask?.endTime ?: "") }
    var priority by remember { mutableStateOf(initialTask?.priority ?: "Medium") }
    var category by remember { mutableStateOf(initialTask?.category ?: "Deep Work") }
    var selectedGoalId by remember { mutableStateOf(initialTask?.goalId) }
    var notes by remember { mutableStateOf(initialTask?.notes ?: "") }
    var hasTime by remember { mutableStateOf(initialTask?.scheduledTime?.isNotBlank() == true) }
    var goalDropdownExpanded by remember { mutableStateOf(false) }

    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val priorities = listOf("High", "Medium", "Low")
    val categories = listOf("Deep Work", "Health", "Life", "Admin", "Finance", "Skills", "Creative")

    val selectedGoal = availableGoals.firstOrNull { it.id == selectedGoalId }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        modifier = Modifier.testTag("task_dialog"),
        title = {
            Text(
                text = if (initialTask == null) "Schedule New Task" else "Edit Task",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title *") },
                    placeholder = { Text("e.g., Review System Architecture") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = GoldLight,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") },
                    placeholder = { Text("Key outcome or deliverable") },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = GoldLight,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Day of Week Selector
                Column {
                    Text(
                        text = "Assigned Day",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        days.forEach { day ->
                            val isSelected = day == dayOfWeek
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { dayOfWeek = day },
                                color = if (isSelected) GoldPrimary else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldLight else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) DarkSurface else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // Time Option Toggle & Time Fields
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Specific Time Block",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    hasTime = !hasTime
                                    if (!hasTime) {
                                        scheduledTime = ""
                                        endTime = ""
                                    } else if (scheduledTime.isBlank()) {
                                        scheduledTime = "09:00 AM"
                                        endTime = "10:00 AM"
                                    }
                                },
                            color = if (hasTime) GoldContainer else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (hasTime) GoldPrimary.copy(alpha = 0.5f) else DarkBorderSubtle),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (hasTime) "Scheduled" else "Anytime / Flexible",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasTime) GoldLight else TextMuted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (hasTime) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = scheduledTime,
                                onValueChange = { scheduledTime = it },
                                label = { Text("Start Time") },
                                placeholder = { Text("09:00 AM") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedLabelColor = GoldLight,
                                    unfocusedLabelColor = TextMuted
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = endTime,
                                onValueChange = { endTime = it },
                                label = { Text("End Time") },
                                placeholder = { Text("10:00 AM") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedLabelColor = GoldLight,
                                    unfocusedLabelColor = TextMuted
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Priority Selection
                Column {
                    Text(
                        text = "Priority Level",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        priorities.forEach { p ->
                            val isSelected = p == priority
                            val (pillColor, textColor) = when (p) {
                                "High" -> Pair(RoseUrgent, Color(0xFF2A0D14))
                                "Medium" -> Pair(GoldPrimary, GoldContainer)
                                else -> Pair(SapphireAccent, Color(0xFF0F1E36))
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { priority = p },
                                color = if (isSelected) textColor else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) pillColor else DarkBorderSubtle),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(pillColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = p,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) pillColor else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // Category Selection
                Column {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = cat == category
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { category = cat },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) GoldLight else TextMuted,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Optional Goal Connection
                if (availableGoals.isNotEmpty()) {
                    Column {
                        Text(
                            text = "Connect to Goal (Optional)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { goalDropdownExpanded = true },
                                color = DarkSurfaceElevated,
                                border = BorderStroke(1.dp, DarkBorderSubtle),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedGoal?.title ?: "None (Standalone Task)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selectedGoal != null) GoldLight else TextMuted
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Select Goal",
                                        tint = TextMuted
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = goalDropdownExpanded,
                                onDismissRequest = { goalDropdownExpanded = false },
                                modifier = Modifier.background(DarkSurfaceElevated)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("None (Standalone Task)", color = TextMuted) },
                                    onClick = {
                                        selectedGoalId = null
                                        goalDropdownExpanded = false
                                    }
                                )
                                availableGoals.forEach { goal ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(goal.title, color = TextPrimary, fontWeight = FontWeight.Medium)
                                                Text(goal.category, color = TextMuted, style = MaterialTheme.typography.labelSmall)
                                            }
                                        },
                                        onClick = {
                                            selectedGoalId = goal.id
                                            goalDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Strategic Notes / Checklist") },
                    placeholder = { Text("Any prep or checklist items") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = GoldLight,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            title.trim(),
                            description.trim(),
                            dayOfWeek,
                            if (hasTime) scheduledTime.trim() else "",
                            if (hasTime) endTime.trim() else "",
                            priority,
                            category,
                            selectedGoalId,
                            notes.trim()
                        )
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = DarkSurface,
                    disabledContainerColor = DarkBorder,
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier.testTag("save_task_btn")
            ) {
                Text(if (initialTask == null) "Schedule Task" else "Save Changes", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
fun CreateOrEditRoutineDialog(
    initialRoutine: RoutineEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        period: String,
        time: String,
        frequency: String,
        notes: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialRoutine?.title ?: "") }
    var period by remember { mutableStateOf(initialRoutine?.period ?: "Morning") }
    var time by remember { mutableStateOf(initialRoutine?.time ?: "07:00 AM") }
    var frequency by remember { mutableStateOf(initialRoutine?.frequency ?: "Daily") }
    var notes by remember { mutableStateOf(initialRoutine?.notes ?: "") }

    val periods = listOf("Morning", "Afternoon", "Evening")
    val frequencies = listOf("Daily", "Weekdays", "Weekends", "Custom")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        modifier = Modifier.testTag("routine_dialog"),
        title = {
            Text(
                text = if (initialRoutine == null) "New Daily Routine" else "Edit Routine",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Routine Name *") },
                    placeholder = { Text("e.g., 500ml Hydration + Electrolytes") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = GoldLight,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("routine_title_input")
                )

                // Period Selector
                Column {
                    Text(
                        text = "Time Period",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        periods.forEach { p ->
                            val isSelected = p == period
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { period = p },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = p,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) GoldLight else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // Time field
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Target Time") },
                    placeholder = { Text("07:00 AM") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = GoldLight,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Frequency Selector
                Column {
                    Text(
                        text = "Cadence / Frequency",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        frequencies.forEach { freq ->
                            val isSelected = freq == frequency
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { frequency = freq },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = freq,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) GoldLight else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Routine Notes / Trigger") },
                    placeholder = { Text("e.g. Immediately after stepping out of bed") },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = GoldLight,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title.trim(), period, time.trim(), frequency, notes.trim())
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = DarkSurface,
                    disabledContainerColor = DarkBorder,
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier.testTag("save_routine_btn")
            ) {
                Text(if (initialRoutine == null) "Create Routine" else "Save Routine", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
fun RescheduleTaskDialog(
    task: TaskEntity,
    onDismiss: () -> Unit,
    onReschedule: (newDay: String) -> Unit
) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDay by remember { mutableStateOf(task.dayOfWeek) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        modifier = Modifier.testTag("reschedule_dialog"),
        title = {
            Column {
                Text(
                    text = "Flexible Reschedule",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Adjust without friction. High execution means adapting to reality.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = DarkSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DarkBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Currently assigned to ${task.dayOfWeek}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }

                Text(
                    text = "Move to:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    days.forEach { day ->
                        val isSelected = day == selectedDay
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedDay = day },
                            color = if (isSelected) GoldPrimary else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (isSelected) GoldLight else DarkBorderSubtle),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) DarkSurface else TextMuted
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onReschedule(selectedDay) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                modifier = Modifier.testTag("confirm_reschedule_btn")
            ) {
                Text("Move Task", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    itemType: String,
    itemTitle: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text("Delete $itemType?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        },
        text = {
            Text(
                "Are you sure you want to remove \"$itemTitle\"? This action cannot be undone.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = RoseUrgent, contentColor = Color.White)
            ) {
                Text("Delete", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}
