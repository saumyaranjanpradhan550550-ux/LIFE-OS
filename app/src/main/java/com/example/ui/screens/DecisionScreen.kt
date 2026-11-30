package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import com.example.data.local.entity.DecisionEntity
import com.example.ui.LifeOsViewModel
import com.example.ui.components.LifeOsCard
import com.example.ui.components.SectionHeader
import com.example.ui.screens.decision.DecisionCreatorDialog
import com.example.ui.screens.decision.DecisionDetailView
import com.example.ui.screens.decision.DecisionHeader
import com.example.ui.screens.decision.DecisionItemCard
import com.example.ui.screens.decision.FrameworkShortcutStrip
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DecisionScreen(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val decisions by viewModel.decisions.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val selectedDecision by viewModel.selectedDecisionForDetail.collectAsStateWithLifecycle()
    val searchQuery by viewModel.decisionSearchQuery.collectAsStateWithLifecycle()
    val statusFilter by viewModel.decisionStatusFilter.collectAsStateWithLifecycle()
    val frameworkFilter by viewModel.decisionFrameworkFilter.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }

    // If viewing a single decision in detail, switch to dedicated Detail & Matrix view
    if (selectedDecision != null) {
        DecisionDetailView(
            decision = selectedDecision!!,
            onBack = { viewModel.selectDecisionForDetail(null) },
            onUpdateDecision = { viewModel.updateDecision(it) },
            onDeleteDecision = { viewModel.deleteDecision(it) },
            modifier = modifier
        )
        return
    }

    // Filter decisions
    val filteredDecisions by remember(decisions, searchQuery, statusFilter, frameworkFilter) {
        derivedStateOf {
            var list = decisions

            // 1. Status Filter
            if (statusFilter == "Active") {
                list = list.filter { !it.status.equals("Decided", ignoreCase = true) }
            } else if (statusFilter == "Decided") {
                list = list.filter { it.status.equals("Decided", ignoreCase = true) }
            }

            // 2. Framework Filter
            if (frameworkFilter != "All Frameworks") {
                list = list.filter { it.framework.contains(frameworkFilter, ignoreCase = true) }
            }

            // 3. Search Query
            if (searchQuery.isNotBlank()) {
                val q = searchQuery.trim().lowercase()
                list = list.filter {
                    it.title.lowercase().contains(q) ||
                            it.conclusion.lowercase().contains(q) ||
                            it.framework.lowercase().contains(q) ||
                            it.decisionDataJson.lowercase().contains(q)
                }
            }

            list.sortedByDescending { it.createdAt }
        }
    }

    val activeCount = decisions.count { !it.status.equals("Decided", ignoreCase = true) }
    val decidedCount = decisions.count { it.status.equals("Decided", ignoreCase = true) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = OrangeAccent,
                contentColor = DarkSurface,
                modifier = Modifier.testTag("add_decision_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Decision")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("decision_assistant_screen")
        ) {
            // 1. TOP HEADER & METRICS
            DecisionHeader(
                activeCount = activeCount,
                decidedCount = decidedCount,
                totalCount = decisions.size,
                onNewDecisionClick = { showCreateDialog = true }
            )

            // 2. SEARCH BAR
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setDecisionSearchQuery(it) },
                placeholder = {
                    Text(
                        text = "Search decisions, strategic problems, trade-offs & matrices...",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TextMuted
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.setDecisionSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear Search",
                                tint = TextMuted
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeAccent,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("decision_search_field")
            )

            // 3. STATUS & FRAMEWORK STRIPS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("All", "Active", "Decided").forEach { status ->
                    val isSelected = statusFilter == status
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.setDecisionStatusFilter(status) }
                            .testTag("decision_status_$status"),
                        color = if (isSelected) OrangeAccent.copy(alpha = 0.2f) else DarkSurface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) OrangeAccent else DarkBorderSubtle
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = status,
                            color = if (isSelected) OrangeAccent else TextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            FrameworkShortcutStrip(
                selectedFramework = frameworkFilter,
                onFrameworkSelected = { viewModel.setDecisionFrameworkFilter(it) }
            )

            // 4. MAIN SCROLLABLE LIST
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 10/10/10 Mental Model Card
                item {
                    LifeOsCard(
                        backgroundColor = DarkSurfaceVariant,
                        borderColor = OrangeAccent.copy(alpha = 0.25f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "10/10/10 Cognitive Perspective Protocol",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldLight
                                )
                                Text(
                                    text = "Filter visceral emotional anxiety and test compounding second-order effects.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(OrangeAccent.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Balance,
                                    contentDescription = null,
                                    tint = OrangeAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(DarkSurfaceElevated, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Text(text = "10 MINUTES", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = TextMuted)
                                Text(text = "Visceral reaction", style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(DarkSurfaceElevated, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Text(text = "10 MONTHS", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = TextMuted)
                                Text(text = "Execution reality", style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(DarkSurfaceElevated, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Text(text = "10 YEARS", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = TextMuted)
                                Text(text = "Compounding upside", style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Structured Decision Log",
                        subtitle = "${filteredDecisions.size} evaluated alternatives"
                    )
                }

                if (filteredDecisions.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = OrangeAccent,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) "No Matching Decisions Found" else "No Decisions in this View",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) "Try refining your search terms or clearing framework filters."
                                    else "Audit high-stakes choices, evaluate pros and cons, and resolve uncertainty.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { showCreateDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = DarkSurface)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("New Strategic Decision", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(filteredDecisions, key = { it.id }) { item ->
                        DecisionItemCard(
                            decision = item,
                            onClick = { viewModel.selectDecisionForDetail(item) },
                            onDelete = { viewModel.deleteDecision(item.id) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    // Decision Creator Dialog
    if (showCreateDialog) {
        DecisionCreatorDialog(
            goals = goals,
            onDismiss = { showCreateDialog = false },
            onSaveDecision = { title, framework, conclusion, payloadJson ->
                viewModel.addDecision(
                    title = title,
                    framework = framework,
                    conclusion = conclusion,
                    decisionDataJson = payloadJson,
                    status = "Active"
                )
                showCreateDialog = false
            }
        )
    }
}

// Backward-compatible Adapter for existing legacy callers
@Composable
fun CreateDecisionDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var framework by remember { mutableStateOf("Weighted Matrix") }
    var conclusion by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Log Strategic Decision", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Decision Problem Statement") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = framework,
                    onValueChange = { framework = it },
                    label = { Text("Framework (Weighted Matrix, Pros & Cons, 10/10/10)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = conclusion,
                    onValueChange = { conclusion = it },
                    label = { Text("Resolution & Rationale") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, framework, conclusion)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = DarkSurface)
            ) {
                Text("Record Decision", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}
