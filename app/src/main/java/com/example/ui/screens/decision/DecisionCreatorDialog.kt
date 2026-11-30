package com.example.ui.screens.decision

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.GoalEntity
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.RoseWarning
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DecisionCreatorDialog(
    goals: List<GoalEntity>,
    onDismiss: () -> Unit,
    onSaveDecision: (title: String, framework: String, conclusion: String, payloadJson: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var context by remember { mutableStateOf("") }
    var priorities by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("Dec 15, 2026") }
    var selectedFramework by remember { mutableStateOf(DecisionFrameworkType.WEIGHTED_MATRIX) }

    var selectedGoalId by remember { mutableStateOf<Long?>(null) }
    var selectedGoalTitle by remember { mutableStateOf("") }
    var showGoalDropdown by remember { mutableStateOf(false) }

    // Multi-option management
    var optionsList by remember {
        mutableStateOf(
            listOf(
                DecisionOptionData("opt_1", "Option A: Organic High-Leverage Approach", "Focus on autonomy, self-reliance, and direct control."),
                DecisionOptionData("opt_2", "Option B: External Capital & Accelerated Scale", "Trade equity for blitzscaling velocity and market expansion.")
            )
        )
    }

    var newOptionTitle by remember { mutableStateOf("") }
    var newOptionDesc by remember { mutableStateOf("") }
    var showAddOptionForm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = null,
                    tint = OrangeAccent,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "New Strategic Decision",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Decision Problem Statement
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Decision Problem Statement *") },
                    placeholder = { Text("e.g. Raise Seed Round vs Bootstrap to Profitability") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("decision_title_input")
                )

                // Operating Context & Constraints
                OutlinedTextField(
                    value = context,
                    onValueChange = { context = it },
                    label = { Text("Context & Constraints") },
                    placeholder = { Text("e.g. Current runway 8 months, 2 co-founders, strong inbound interest") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Priorities & Values
                OutlinedTextField(
                    value = priorities,
                    onValueChange = { priorities = it },
                    label = { Text("Key Priorities & Values") },
                    placeholder = { Text("e.g. Freedom of execution, capital efficiency, long-term equity value") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Row: Deadline & Goal Link
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = deadline,
                        onValueChange = { deadline = it },
                        label = { Text("Target Deadline") },
                        placeholder = { Text("e.g. Dec 15, 2026") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrangeAccent,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    // Goal selector dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = selectedGoalTitle.ifBlank { "Link to Goal" },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Related Goal") },
                            trailingIcon = {
                                IconButton(onClick = { showGoalDropdown = true }) {
                                    Icon(Icons.Default.Flag, contentDescription = null, tint = SapphireAccent)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SapphireAccent,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showGoalDropdown = true }
                        )

                        DropdownMenu(
                            expanded = showGoalDropdown,
                            onDismissRequest = { showGoalDropdown = false },
                            modifier = Modifier.background(DarkSurfaceElevated)
                        ) {
                            DropdownMenuItem(
                                text = { Text("No Linked Goal", color = TextMuted) },
                                onClick = {
                                    selectedGoalId = null
                                    selectedGoalTitle = ""
                                    showGoalDropdown = false
                                }
                            )
                            goals.forEach { g ->
                                DropdownMenuItem(
                                    text = { Text(g.title, color = TextPrimary) },
                                    leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null, tint = SapphireAccent) },
                                    onClick = {
                                        selectedGoalId = g.id
                                        selectedGoalTitle = g.title
                                        showGoalDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Framework Selector
                Text(
                    text = "Initial Analysis Framework",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DecisionFrameworkType.values().forEach { fw ->
                        val isFwSelected = selectedFramework == fw
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedFramework = fw },
                            color = if (isFwSelected) OrangeAccent.copy(alpha = 0.2f) else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (isFwSelected) OrangeAccent else DarkBorderSubtle),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = fw.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isFwSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isFwSelected) OrangeAccent else TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Options Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Options to Compare (${optionsList.size})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )

                    TextButton(onClick = { showAddOptionForm = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Option", color = OrangeAccent, style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Existing Options Cards
                optionsList.forEachIndexed { index, opt ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${('A'.code + index).toChar()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = opt.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                if (opt.description.isNotBlank()) {
                                    Text(
                                        text = opt.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (optionsList.size > 2) {
                                IconButton(
                                    onClick = {
                                        optionsList = optionsList.filter { it.id != opt.id }
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Option", tint = TextMuted, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                // Inline Add Option form if expanded
                if (showAddOptionForm) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceVariant,
                        border = BorderStroke(1.dp, OrangeAccent.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("New Alternative Option", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = OrangeAccent)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = newOptionTitle,
                                onValueChange = { newOptionTitle = it },
                                label = { Text("Option Title") },
                                placeholder = { Text("e.g. Option C: Hybrid Strategy") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = newOptionDesc,
                                onValueChange = { newOptionDesc = it },
                                label = { Text("Description") },
                                placeholder = { Text("Short strategic rationale...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showAddOptionForm = false }) {
                                    Text("Cancel", color = TextMuted)
                                }
                                Button(
                                    onClick = {
                                        if (newOptionTitle.isNotBlank()) {
                                            val newId = "opt_${optionsList.size + 1}"
                                            optionsList = optionsList + DecisionOptionData(newId, newOptionTitle.trim(), newOptionDesc.trim())
                                            newOptionTitle = ""
                                            newOptionDesc = ""
                                            showAddOptionForm = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = DarkSurface)
                                ) {
                                    Text("Add", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        // Construct Initial Payload with default criteria and scores
                        val criteria = DecisionPayload.defaultCriteria()
                        val enrichedOptions = optionsList.map { opt ->
                            val scoreMap = mutableMapOf<String, Int>()
                            criteria.forEach { c -> scoreMap[c.id] = (6..9).random() }
                            opt.copy(scores = scoreMap)
                        }

                        val payload = DecisionPayload(
                            problem = title.trim(),
                            context = context.trim(),
                            priorities = priorities.trim(),
                            deadline = deadline.trim(),
                            relatedGoalId = selectedGoalId,
                            relatedGoalTitle = selectedGoalTitle,
                            options = enrichedOptions,
                            criteria = criteria
                        )

                        // Run AI Analysis Engine immediately
                        val aiReport = DecisionAnalysisEngine.generateAnalysis(payload)
                        val finalPayload = payload.copy(aiAnalysis = aiReport)

                        val conclusion = "AI Analysis recommends \"${aiReport.recommendedOptionTitle}\" based on declared priorities."
                        onSaveDecision(title.trim(), selectedFramework.label, conclusion, finalPayload.serialize())
                    }
                },
                enabled = title.isNotBlank() && optionsList.size >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = DarkSurface),
                modifier = Modifier.testTag("decision_save_btn")
            ) {
                Text("Analyze & Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}
