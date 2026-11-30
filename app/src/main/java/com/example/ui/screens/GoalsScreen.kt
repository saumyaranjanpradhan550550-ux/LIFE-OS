package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.GoalEntity
import com.example.data.model.MilestoneItem
import com.example.ui.LifeOsViewModel
import com.example.ui.components.LifeOsCard
import com.example.ui.components.LifeOsProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.screens.goals.AddTaskToGoalDialog
import com.example.ui.screens.goals.CreateOrEditGoalDialog
import com.example.ui.screens.goals.GoalCategoryHelper
import com.example.ui.screens.goals.GoalDetailView
import com.example.ui.screens.goals.GoalsOverviewCard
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
fun GoalsScreen(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedGoalCategory.collectAsStateWithLifecycle()
    val statusFilter by viewModel.goalStatusFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.goalSearchQuery.collectAsStateWithLifecycle()
    val selectedGoalIdForDetail by viewModel.selectedGoalIdForDetail.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var goalToEdit by remember { mutableStateOf<GoalEntity?>(null) }
    var goalForAddingTask by remember { mutableStateOf<GoalEntity?>(null) }

    // If detail view is open, handle BackHandler to return to goals list
    val selectedGoal = goals.firstOrNull { it.id == selectedGoalIdForDetail }

    if (selectedGoal != null) {
        BackHandler {
            viewModel.selectGoalForDetail(null)
        }

        val relatedTasks = tasks.filter { it.goalId == selectedGoal.id }

        GoalDetailView(
            goal = selectedGoal,
            relatedTasks = relatedTasks,
            onBackClick = { viewModel.selectGoalForDetail(null) },
            onEditGoalClick = { goalToEdit = selectedGoal },
            onDeleteGoalClick = { viewModel.deleteGoal(selectedGoal.id) },
            onToggleGoalCompleted = { viewModel.toggleGoalCompleted(selectedGoal) },
            onToggleMilestone = { milestoneId -> viewModel.toggleGoalMilestone(selectedGoal, milestoneId) },
            onAddMilestone = { title -> viewModel.addMilestone(selectedGoal, title) },
            onEditMilestone = { milestoneId, title -> viewModel.editMilestone(selectedGoal, milestoneId, title) },
            onDeleteMilestone = { milestoneId -> viewModel.deleteMilestone(selectedGoal, milestoneId) },
            onToggleTask = { taskId, completed -> viewModel.toggleTask(taskId, completed) },
            onAddTaskToGoal = { goalForAddingTask = selectedGoal },
            onSaveNotes = { notes -> viewModel.updateGoalNotes(selectedGoal, notes) },
            modifier = modifier
        )
    } else {
        // Main Life Direction List View
        val finalFilteredGoals = remember(goals, statusFilter, selectedCategory, searchQuery) {
            val statusFiltered = when (statusFilter) {
                "Active" -> goals.filter { !it.isCompleted }
                "Completed" -> goals.filter { it.isCompleted }
                else -> goals
            }

            val categoryFiltered = if (selectedCategory == "All") {
                statusFiltered
            } else {
                statusFiltered.filter { it.category.equals(selectedCategory, ignoreCase = true) }
            }

            if (searchQuery.isBlank()) {
                categoryFiltered
            } else {
                categoryFiltered.filter {
                    it.title.contains(searchQuery, ignoreCase = true) ||
                            it.description.contains(searchQuery, ignoreCase = true) ||
                            it.whyItMatters.contains(searchQuery, ignoreCase = true)
                }
            }
        }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = GoldPrimary,
                    contentColor = DarkSurface,
                    modifier = Modifier.testTag("add_goal_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Goal")
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("goals_screen"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Title & Action
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Life Direction",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Turn your ambitions into achievable steps.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }

                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = DarkSurface
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Create Goal", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Goals Overview Metrics
                item {
                    GoalsOverviewCard(goals = goals)
                }

                // Search Bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setGoalSearchQuery(it) },
                        placeholder = { Text("Search goals by title, description or why...", color = TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setGoalSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Status Filter Tabs (All, Active, Completed)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkSurfaceVariant, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("All", "Active", "Completed").forEach { status ->
                            val isSelected = status == statusFilter
                            val count = when (status) {
                                "Active" -> goals.count { !it.isCompleted }
                                "Completed" -> goals.count { it.isCompleted }
                                else -> goals.size
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setGoalStatusFilter(status) },
                                color = if (isSelected) GoldPrimary else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "$status ($count)",
                                    color = if (isSelected) DarkSurface else TextSecondary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Category Filter Chips
                item {
                    val scrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val allCategories = listOf("All") + GoalCategoryHelper.categories
                        allCategories.forEach { cat ->
                            val isSelected = cat.equals(selectedCategory, ignoreCase = true)
                            val catColor = if (cat == "All") GoldPrimary else GoalCategoryHelper.getCategoryColor(cat)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.selectGoalCategory(cat) },
                                color = if (isSelected) catColor.copy(alpha = 0.25f) else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) catColor else DarkBorderSubtle),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isSelected) catColor else TextSecondary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Empty State
                if (finalFilteredGoals.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, DarkBorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(GoldPrimary.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = null,
                                        tint = GoldLight,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Your next chapter starts with one goal.",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Define high-leverage strategic outcomes, set milestones, and track compounding momentum.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { showCreateDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                                ) {
                                    Text("Create Goal", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(finalFilteredGoals, key = { it.id }) { goal ->
                        GoalCardItem(
                            goal = goal,
                            onViewDetails = { viewModel.selectGoalForDetail(goal.id) },
                            onToggleMilestone = { mId -> viewModel.toggleGoalMilestone(goal, mId) },
                            onEdit = { goalToEdit = goal },
                            onDelete = { viewModel.deleteGoal(goal.id) },
                            onToggleCompleted = { viewModel.toggleGoalCompleted(goal) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // Create Goal Dialog
    if (showCreateDialog) {
        CreateOrEditGoalDialog(
            initialGoal = null,
            onDismiss = { showCreateDialog = false },
            onSave = { title, desc, cat, deadline, days, priority, why, milestones ->
                viewModel.addGoal(title, desc, cat, deadline, days, priority, milestones, why)
                showCreateDialog = false
            }
        )
    }

    // Edit Goal Dialog
    if (goalToEdit != null) {
        val target = goalToEdit!!
        CreateOrEditGoalDialog(
            initialGoal = target,
            onDismiss = { goalToEdit = null },
            onSave = { title, desc, cat, deadline, days, priority, why, _ ->
                viewModel.updateGoal(
                    target.copy(
                        title = title,
                        description = desc,
                        category = cat,
                        deadline = deadline,
                        daysRemaining = days,
                        priority = priority,
                        whyItMatters = why
                    )
                )
                goalToEdit = null
            }
        )
    }

    // Add Task to Goal Dialog
    if (goalForAddingTask != null) {
        val targetGoal = goalForAddingTask!!
        AddTaskToGoalDialog(
            goalTitle = targetGoal.title,
            onDismiss = { goalForAddingTask = null },
            onConfirm = { taskTitle, duration, scheduledTime, priority ->
                viewModel.addTaskForGoal(
                    goalId = targetGoal.id,
                    title = taskTitle,
                    timeEstimate = duration,
                    scheduledTime = scheduledTime,
                    priority = priority
                )
                goalForAddingTask = null
            }
        )
    }
}

@Composable
fun GoalCardItem(
    goal: GoalEntity,
    onViewDetails: () -> Unit,
    onToggleMilestone: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val milestones = remember(goal.milestonesJson) { MilestoneItem.parseList(goal.milestonesJson) }
    val catColor = GoalCategoryHelper.getCategoryColor(goal.category)

    LifeOsCard(
        backgroundColor = if (goal.isCompleted) DarkSurfaceVariant.copy(alpha = 0.6f) else DarkSurface,
        borderColor = if (goal.isCompleted) DarkBorderSubtle else catColor.copy(alpha = 0.25f),
        onClick = onViewDetails
    ) {
        // Badges & Actions Row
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
                Spacer(modifier = Modifier.width(6.dp))
                StatusBadge(
                    text = goal.priority.uppercase(),
                    textColor = if (goal.priority == "High") RoseUrgent else GoldLight,
                    backgroundColor = if (goal.priority == "High") Color(0xFF2A0D14) else GoldContainer,
                    borderColor = if (goal.priority == "High") RoseUrgent.copy(alpha = 0.4f) else GoldPrimary.copy(alpha = 0.3f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(
                    text = if (goal.isCompleted) "COMPLETED" else "ACTIVE",
                    textColor = if (goal.isCompleted) EmeraldSuccess else GoldLight,
                    backgroundColor = if (goal.isCompleted) Color(0xFF063327) else DarkSurfaceElevated,
                    borderColor = if (goal.isCompleted) EmeraldSuccess.copy(alpha = 0.3f) else DarkBorder
                )
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Goal",
                        tint = TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Goal",
                        tint = RoseUrgent.copy(alpha = 0.7f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = goal.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        if (goal.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = goal.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2
            )
        }

        if (goal.whyItMatters.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Why: ${goal.whyItMatters}",
                style = MaterialTheme.typography.bodySmall,
                color = GoldWarm,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Progress Bar & Target Date
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Target: ${goal.deadline} (${if (goal.daysRemaining >= 0) "${goal.daysRemaining}d left" else "Overdue"})",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = "${goal.progress}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (goal.progress == 100) EmeraldSuccess else GoldLight
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        LifeOsProgressBar(
            progressPercent = goal.progress,
            barColor = if (goal.progress == 100) EmeraldSuccess else GoldPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Milestones and View Details Action Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val completedMilestones = milestones.count { it.completed }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Milestones ($completedMilestones / ${milestones.size})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(16.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onViewDetails() },
                color = DarkSurfaceElevated,
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View Details",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (milestones.isEmpty()) {
                    Text(
                        text = "No milestones yet. Tap 'View Details' to add milestones.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    milestones.forEach { milestone ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleMilestone(milestone.id) },
                            color = DarkSurfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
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
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = milestone.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (milestone.completed) TextMuted else TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
