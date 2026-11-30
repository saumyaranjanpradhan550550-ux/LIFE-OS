package com.example.ui.screens.decision

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.example.data.local.entity.DecisionEntity
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.RoseWarning
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DecisionDetailView(
    decision: DecisionEntity,
    onBack: () -> Unit,
    onUpdateDecision: (DecisionEntity) -> Unit,
    onDeleteDecision: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var currentTab by remember { mutableStateOf("Matrix") }
    var selectedFrameworkTool by remember { mutableStateOf("Pros & Cons") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    // Parse mutable decision payload state
    var payload by remember(decision.decisionDataJson) {
        mutableStateOf(DecisionPayload.parse(decision.decisionDataJson, decision.title))
    }

    val isDecided = decision.status.equals("Decided", ignoreCase = true)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("decision_detail_view")
        ) {
            // Header Bar
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }

                        Column {
                            Text(
                                text = decision.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (isDecided) EmeraldSuccess.copy(alpha = 0.15f) else GoldContainer
                                ) {
                                    Text(
                                        text = if (isDecided) "DECIDED" else "ACTIVE EVALUATION",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDecided) EmeraldSuccess else GoldLight,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                                if (payload.deadline.isNotBlank()) {
                                    Text(
                                        text = "Due: ${payload.deadline}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Decision",
                                tint = RoseWarning,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Tab Navigation Strip
            val tabs = listOf("Matrix", "Framework Tools", "AI Advisory", "Resolution")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { tab ->
                    val isSelected = currentTab == tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { currentTab = tab }
                            .testTag("decision_tab_$tab"),
                        color = if (isSelected) OrangeAccent.copy(alpha = 0.2f) else DarkSurface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) OrangeAccent else DarkBorderSubtle
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) OrangeAccent else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Tab Content Body
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentTab) {
                    "Matrix" -> {
                        // Weighted Matrix & Interactive Scoring
                        item {
                            ComparisonMatrixTable(
                                payload = payload,
                                onScoreChanged = { optId, critId, newScore ->
                                    val updatedOptions = payload.options.map { opt ->
                                        if (opt.id == optId) {
                                            val newScores = opt.scores.toMutableMap()
                                            newScores[critId] = newScore
                                            opt.copy(scores = newScores)
                                        } else opt
                                    }
                                    val updatedPayload = payload.copy(options = updatedOptions)
                                    payload = updatedPayload
                                    onUpdateDecision(decision.copy(decisionDataJson = updatedPayload.serialize()))
                                },
                                onWeightChanged = { critId, newWeight ->
                                    val updatedCriteria = payload.criteria.map { c ->
                                        if (c.id == critId) c.copy(weight = newWeight) else c
                                    }
                                    val updatedPayload = payload.copy(criteria = updatedCriteria)
                                    payload = updatedPayload
                                    onUpdateDecision(decision.copy(decisionDataJson = updatedPayload.serialize()))
                                }
                            )
                        }

                        // Re-run AI Analysis Button
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DarkSurfaceElevated,
                                border = BorderStroke(1.dp, DarkBorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Re-analyze with New Weights",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Update strategic AI advisory with your latest criteria & score modifications.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            val newReport = DecisionAnalysisEngine.generateAnalysis(payload)
                                            val updated = payload.copy(aiAnalysis = newReport)
                                            payload = updated
                                            val conclusion = "AI Analysis recommends \"${newReport.recommendedOptionTitle}\" based on updated matrix."
                                            onUpdateDecision(decision.copy(decisionDataJson = updated.serialize(), conclusion = conclusion))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = DarkSurface),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Recalculate", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    "Framework Tools" -> {
                        // Framework Tools Switcher Strip
                        item {
                            val tools = listOf("Pros & Cons", "Risk & Benefit", "What-If Scenarios", "Opportunity Cost", "Goal Alignment")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                tools.forEach { tool ->
                                    val isSelected = selectedFrameworkTool == tool
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { selectedFrameworkTool = tool },
                                        color = if (isSelected) OrangeAccent.copy(alpha = 0.18f) else DarkSurface,
                                        border = BorderStroke(1.dp, if (isSelected) OrangeAccent else DarkBorderSubtle),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = tool,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) OrangeAccent else TextSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Specific Tool View
                        item {
                            when (selectedFrameworkTool) {
                                "Pros & Cons" -> ProsConsComparisonView(payload = payload)
                                "Risk & Benefit" -> RiskBenefitMatrixView(payload = payload)
                                "What-If Scenarios" -> WhatIfScenariosView(payload = payload)
                                "Opportunity Cost" -> OpportunityCostView(payload = payload)
                                "Goal Alignment" -> GoalAlignmentFrameworkView(payload = payload)
                                else -> ProsConsComparisonView(payload = payload)
                            }
                        }
                    }

                    "AI Advisory" -> {
                        item {
                            val report = payload.aiAnalysis ?: DecisionAnalysisEngine.generateAnalysis(payload)
                            AiAdvisoryReportCard(
                                report = report,
                                onRegenerate = {
                                    val newReport = DecisionAnalysisEngine.generateAnalysis(payload)
                                    val updated = payload.copy(aiAnalysis = newReport)
                                    payload = updated
                                    onUpdateDecision(decision.copy(decisionDataJson = updated.serialize()))
                                }
                            )
                        }
                    }

                    "Resolution" -> {
                        item {
                            DecisionOutcomeCard(
                                payload = payload,
                                status = decision.status,
                                onSaveOutcome = { chosenOpt, reflection, markAsDecided ->
                                    val updatedPayload = payload.copy(
                                        chosenOptionTitle = chosenOpt,
                                        reflectionNotes = reflection
                                    )
                                    payload = updatedPayload
                                    val newStatus = if (markAsDecided) "Decided" else decision.status
                                    val newConclusion = if (markAsDecided) "Decided: \"$chosenOpt\"" else decision.conclusion
                                    onUpdateDecision(
                                        decision.copy(
                                            status = newStatus,
                                            conclusion = newConclusion,
                                            decisionDataJson = updatedPayload.serialize()
                                        )
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = DarkSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Delete Decision?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to permanently delete \"${decision.title}\"? All options, criteria matrix, and analysis will be removed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDecision(decision.id)
                        showDeleteConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseWarning, contentColor = Color.White)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun OpportunityCostView(
    payload: DecisionPayload,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        payload.options.forEach { opt ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = opt.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Forgone Alternatives & Opportunity Cost",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = RoseWarning
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (opt.opportunityCosts.isEmpty()) {
                        Text(
                            text = "Choosing this option sacrifices the immediate liquidity, time capital, or optionality of the other alternatives.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        opt.opportunityCosts.forEach { cost ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("•", color = RoseWarning, fontWeight = FontWeight.Bold)
                                Text(cost, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalAlignmentFrameworkView(
    payload: DecisionPayload,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkBorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Life Direction & Goal Alignment",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (payload.relatedGoalTitle.isNotBlank()) "Benchmarking decision alternatives directly against: \"${payload.relatedGoalTitle}\""
                else "No specific OKR goal linked. Evaluating against general executive life goals.",
                style = MaterialTheme.typography.bodySmall,
                color = if (payload.relatedGoalTitle.isNotBlank()) SapphireAccent else TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            payload.getRankedOptions().forEach { (opt, pct) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = opt.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (pct >= 75) "Strong Alignment with target milestones"
                                else if (pct >= 50) "Moderate Alignment with trade-offs"
                                else "Lower Alignment with core trajectory",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (pct >= 75) EmeraldSuccess else if (pct >= 50) GoldLight else RoseWarning
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = (if (pct >= 75) EmeraldSuccess else if (pct >= 50) GoldPrimary else RoseWarning).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (pct >= 75) EmeraldSuccess else if (pct >= 50) GoldLight else RoseWarning,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
