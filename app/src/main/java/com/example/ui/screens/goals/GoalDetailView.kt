package com.example.ui.screens.goals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.model.MilestoneItem
import com.example.ui.components.LifeOsCard
import com.example.ui.components.LifeOsProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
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
fun GoalDetailView(
    goal: GoalEntity,
    relatedTasks: List<TaskEntity>,
    onBackClick: () -> Unit,
    onEditGoalClick: () -> Unit,
    onDeleteGoalClick: () -> Unit,
    onToggleGoalCompleted: () -> Unit,
    onToggleMilestone: (Int) -> Unit,
    onAddMilestone: (String) -> Unit,
    onEditMilestone: (Int, String) -> Unit,
    onDeleteMilestone: (Int) -> Unit,
    onToggleTask: (Long, Boolean) -> Unit,
    onAddTaskToGoal: () -> Unit,
    onSaveNotes: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val milestones = remember(goal.milestonesJson) { MilestoneItem.parseList(goal.milestonesJson) }
    var notesText by remember(goal.notes) { mutableStateOf(goal.notes) }
    var newMilestoneInput by remember { mutableStateOf("") }
    var milestoneToEdit by remember { mutableStateOf<MilestoneItem?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val catColor = GoalCategoryHelper.getCategoryColor(goal.category)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("goal_detail_view"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Bar & Status Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DarkSurfaceVariant,
                    border = BorderStroke(1.dp, DarkBorderSubtle),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onBackClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Goals",
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Life Direction",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditGoalClick,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Goal",
                            tint = GoldLight,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Goal",
                            tint = RoseUrgent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Goal Title & Badges Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, catColor.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(
                                text = goal.category.uppercase(),
                                textColor = catColor,
                                backgroundColor = catColor.copy(alpha = 0.15f),
                                borderColor = catColor.copy(alpha = 0.4f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusBadge(
                                text = "${goal.priority} Priority".uppercase(),
                                textColor = if (goal.priority == "High") RoseUrgent else GoldLight,
                                backgroundColor = if (goal.priority == "High") Color(0xFF2A0D14) else GoldContainer,
                                borderColor = if (goal.priority == "High") RoseUrgent.copy(alpha = 0.4f) else GoldPrimary.copy(alpha = 0.3f)
                            )
                        }

                        StatusBadge(
                            text = if (goal.isCompleted) "COMPLETED" else "ACTIVE",
                            textColor = if (goal.isCompleted) EmeraldSuccess else GoldLight,
                            backgroundColor = if (goal.isCompleted) Color(0xFF063327) else DarkSurfaceElevated,
                            borderColor = if (goal.isCompleted) EmeraldSuccess.copy(alpha = 0.3f) else DarkBorder
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    if (goal.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = goal.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Target: ${goal.deadline}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = if (goal.daysRemaining >= 0) "${goal.daysRemaining} days left" else "Overdue",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (goal.daysRemaining >= 0) GoldLight else RoseUrgent
                        )
                    }
                }
            }
        }

        // Why This Goal Matters Card
        if (goal.whyItMatters.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16151E)),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "WHY THIS GOAL MATTERS",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = goal.whyItMatters,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }

        // Progress & Status Control Card
        item {
            LifeOsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Milestone Completion Pace",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${milestones.count { it.completed }} of ${milestones.size} milestones finished",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }

                    Text(
                        text = "${goal.progress}%",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (goal.progress == 100) EmeraldSuccess else GoldLight
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                LifeOsProgressBar(
                    progressPercent = goal.progress,
                    barColor = if (goal.progress == 100) EmeraldSuccess else GoldPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onToggleGoalCompleted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (goal.isCompleted) DarkSurfaceElevated else EmeraldSuccess,
                        contentColor = if (goal.isCompleted) EmeraldSuccess else DarkSurface
                    ),
                    border = if (goal.isCompleted) BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f)) else null,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (goal.isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (goal.isCompleted) "Goal Achieved • Reopen Goal" else "Mark Goal as Completed",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Milestones Section
        item {
            SectionHeader(
                title = "Milestones (${milestones.count { it.completed }} / ${milestones.size})",
                subtitle = "Measurable progress checkpoints"
            )
        }

        // Add milestone input
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newMilestoneInput,
                    onValueChange = { newMilestoneInput = it },
                    placeholder = { Text("Add new milestone...", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (newMilestoneInput.isNotBlank()) {
                            onAddMilestone(newMilestoneInput)
                            newMilestoneInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("Add", fontWeight = FontWeight.Bold)
                }
            }
        }

        items(milestones, key = { it.id }) { milestone ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DarkSurfaceVariant,
                border = BorderStroke(1.dp, DarkBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = milestone.completed,
                        onCheckedChange = { onToggleMilestone(milestone.id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = EmeraldSuccess,
                            uncheckedColor = DarkBorder,
                            checkmarkColor = DarkSurface
                        ),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (milestone.completed) TextMuted else TextPrimary,
                        fontWeight = if (milestone.completed) FontWeight.Normal else FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { milestoneToEdit = milestone },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Milestone",
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    IconButton(
                        onClick = { onDeleteMilestone(milestone.id) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Milestone",
                            tint = RoseUrgent.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Associated Tasks Section
        item {
            SectionHeader(
                title = "Goal-Related Tasks",
                subtitle = "Daily tasks scheduled to move this needle",
                actionText = "+ Add Task",
                onActionClick = onAddTaskToGoal
            )
        }

        if (relatedTasks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No tasks currently associated with this goal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = onAddTaskToGoal,
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
                        ) {
                            Text("Schedule Task for This Goal")
                        }
                    }
                }
            }
        } else {
            items(relatedTasks, key = { it.id }) { task ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DarkSurfaceVariant,
                    border = BorderStroke(1.dp, DarkBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = { onToggleTask(task.id, it) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = EmeraldSuccess,
                                uncheckedColor = DarkBorder,
                                checkmarkColor = DarkSurface
                            ),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (task.isCompleted) TextMuted else TextPrimary
                            )
                            Text(
                                text = "${task.scheduledTime} • ${task.timeEstimate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        if (task.priority == "High") {
                            StatusBadge(
                                text = "HIGH",
                                textColor = RoseUrgent,
                                backgroundColor = Color(0xFF2A0D14),
                                borderColor = RoseUrgent.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }

        // Strategic Notes / Journal Section
        item {
            SectionHeader(
                title = "Strategic Notes & Execution Log",
                subtitle = "Reflections, roadblocks, and insights"
            )
        }

        item {
            LifeOsCard {
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    placeholder = { Text("Record insights, pivots, key contacts, or learnings for this goal...", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { onSaveNotes(notesText) },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = GoldLight),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Notes")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    // Edit Milestone Dialog
    if (milestoneToEdit != null) {
        val m = milestoneToEdit!!
        EditMilestoneDialog(
            initialTitle = m.title,
            onDismiss = { milestoneToEdit = null },
            onConfirm = { updatedTitle ->
                onEditMilestone(m.id, updatedTitle)
                milestoneToEdit = null
            }
        )
    }

    // Delete Goal Confirmation Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = DarkSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Delete Goal", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${goal.title}'? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteGoalClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseUrgent, contentColor = TextPrimary)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel", color = TextMuted) }
            }
        )
    }
}
