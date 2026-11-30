package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wallet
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.TransactionEntity
import com.example.ui.LifeOsViewModel
import com.example.ui.components.LifeOsCard
import com.example.ui.components.LifeOsProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.screens.money.AddContributionDialog
import com.example.ui.screens.money.BudgetCategoryCard
import com.example.ui.screens.money.CreateOrEditBudgetDialog
import com.example.ui.screens.money.CreateOrEditSavingsGoalDialog
import com.example.ui.screens.money.CreateOrEditTransactionDialog
import com.example.ui.screens.money.MoneyConstants
import com.example.ui.screens.money.MoneyEmptyState
import com.example.ui.screens.money.MoneyPageHeader
import com.example.ui.screens.money.MoneyTabsStrip
import com.example.ui.screens.money.SavingsGoalCard
import com.example.ui.screens.money.TransactionItemCard
import com.example.ui.screens.time.ConfirmDeleteDialog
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
import com.example.ui.theme.RoseUrgent
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoneyScreen(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val savingsGoals by viewModel.savingsGoals.collectAsStateWithLifecycle()

    val selectedTab by viewModel.moneyTab.collectAsStateWithLifecycle()
    val selectedMonthYear by viewModel.selectedMonthYear.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.transactionCategoryFilter.collectAsStateWithLifecycle()
    val typeFilter by viewModel.transactionTypeFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.transactionSearchQuery.collectAsStateWithLifecycle()

    // Dialog control states
    var showAddTransactionDialog by remember { mutableStateOf(false) }
    var transactionToEdit by remember { mutableStateOf<TransactionEntity?>(null) }
    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    var showAddBudgetDialog by remember { mutableStateOf(false) }
    var budgetToEdit by remember { mutableStateOf<BudgetEntity?>(null) }
    var budgetToDelete by remember { mutableStateOf<BudgetEntity?>(null) }

    var showAddSavingsGoalDialog by remember { mutableStateOf(false) }
    var savingsGoalToEdit by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var savingsGoalForContribution by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var savingsGoalToDelete by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    // Month-filtered transactions
    val monthTransactions = remember(transactions, selectedMonthYear) {
        transactions.filter {
            it.monthYear.equals(selectedMonthYear, ignoreCase = true) || it.date.contains(selectedMonthYear.take(3), ignoreCase = true)
        }
    }

    // Calculations based on actual recorded data
    val totalIncome = monthTransactions.filter { it.type == "income" }.sumOf { it.amount }
    val totalExpenses = monthTransactions.filter { it.type == "expense" }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpenses

    val totalBudget = budgets.sumOf { it.monthlyLimit }
    val budgetProgressPercent = if (totalBudget > 0) ((totalExpenses / totalBudget) * 100).toInt() else 0

    // Filtered transactions for Transactions Tab
    val filteredTransactions = remember(transactions, selectedMonthYear, categoryFilter, typeFilter, searchQuery) {
        transactions.filter { tx ->
            val matchesMonth = tx.monthYear.equals(selectedMonthYear, ignoreCase = true) || tx.date.contains(selectedMonthYear.take(3), ignoreCase = true)
            val matchesCategory = categoryFilter == "All" || tx.category.equals(categoryFilter, ignoreCase = true)
            val matchesType = typeFilter == "All" || tx.type.equals(typeFilter, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                tx.title.contains(searchQuery, ignoreCase = true) ||
                tx.category.contains(searchQuery, ignoreCase = true) ||
                tx.notes.contains(searchQuery, ignoreCase = true)
            matchesMonth && matchesCategory && matchesType && matchesSearch
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().background(DarkBackground),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTransactionDialog = true },
                containerColor = EmeraldSuccess,
                contentColor = DarkSurface,
                modifier = Modifier.testTag("add_transaction_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("money_screen"),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Header with Title, Month Switcher & Add Button
            item {
                MoneyPageHeader(
                    selectedMonthYear = selectedMonthYear,
                    onPrevMonth = { viewModel.prevMonth() },
                    onNextMonth = { viewModel.nextMonth() },
                    onAddTransactionClick = { showAddTransactionDialog = true }
                )
            }

            // 2. Navigation Tabs (Overview, Transactions, Budgets, Savings, Insights)
            item {
                MoneyTabsStrip(
                    selectedTab = selectedTab,
                    onTabSelected = { viewModel.setMoneyTab(it) }
                )
            }

            // 3. Tab Contents
            when (selectedTab) {
                "Overview" -> {
                    // Financial Overview Cards (Total Income, Total Expenses, Net Balance, Budget Progress)
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Total Income
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = DarkSurfaceElevated,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Total Income", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = MoneyConstants.formatCurrency(totalIncome),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldSuccess
                                        )
                                    }
                                }

                                // Total Expenses
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = DarkSurfaceElevated,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, RoseUrgent.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = RoseUrgent, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Total Expenses", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = MoneyConstants.formatCurrency(totalExpenses),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = RoseUrgent
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Net Available Balance
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = DarkSurfaceElevated,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Wallet, contentDescription = null, tint = GoldLight, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Net Balance", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (netBalance >= 0) "+${MoneyConstants.formatCurrency(netBalance)}" else "-${MoneyConstants.formatCurrency(-netBalance)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (netBalance >= 0) GoldLight else RoseUrgent
                                        )
                                    }
                                }

                                // Budget Progress
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = DarkSurfaceElevated,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, DarkBorderSubtle)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = SapphireAccent, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Budget Used", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (totalBudget > 0) "$budgetProgressPercent%" else "No Budget",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (budgetProgressPercent > 90) RoseUrgent else TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Category Spending Breakdown
                    item {
                        LifeOsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            SectionHeader(
                                title = "Category Spending Breakdown",
                                subtitle = "Actual distribution of expenses for $selectedMonthYear"
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            val expenseTransactions = monthTransactions.filter { it.type == "expense" }
                            if (expenseTransactions.isEmpty()) {
                                Text(
                                    text = "No expenses recorded for $selectedMonthYear.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                val categorySpending = expenseTransactions.groupBy { it.category }
                                    .mapValues { entry -> entry.value.sumOf { it.amount } }
                                    .toList()
                                    .sortedByDescending { it.second }

                                categorySpending.forEach { (cat, amount) ->
                                    val pct = if (totalExpenses > 0) ((amount / totalExpenses) * 100).toInt() else 0
                                    val catColor = MoneyConstants.getCategoryColor(cat)

                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier.size(8.dp).background(catColor, CircleShape)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = cat,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextPrimary
                                                )
                                            }
                                            Text(
                                                text = "${MoneyConstants.formatCurrency(amount)} ($pct%)",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextSecondary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LifeOsProgressBar(progressPercent = pct, barColor = catColor)
                                    }
                                }
                            }
                        }
                    }

                    // Recent Transactions Preview
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionHeader(
                                    title = "Recent Transactions",
                                    subtitle = "Latest cash flow records"
                                )
                                TextButton(onClick = { viewModel.setMoneyTab("Transactions") }) {
                                    Text("View All", color = GoldLight, style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            val recent = monthTransactions.take(4)
                            if (recent.isEmpty()) {
                                MoneyEmptyState(
                                    onActionClick = { showAddTransactionDialog = true }
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    recent.forEach { tx ->
                                        TransactionItemCard(
                                            transaction = tx,
                                            onEdit = { transactionToEdit = tx },
                                            onDelete = { transactionToDelete = tx }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "Transactions" -> {
                    // Search Bar
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.setTransactionSearchQuery(it) },
                            placeholder = { Text("Search transactions by merchant or notes...") },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted, modifier = Modifier.size(18.dp))
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { viewModel.setTransactionSearchQuery("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = DarkSurfaceElevated,
                                unfocusedContainerColor = DarkSurfaceElevated
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("transaction_search_input")
                        )
                    }

                    // Type filter pills (All, Income, Expense)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "expense", "income").forEach { t ->
                                val label = when (t) {
                                    "expense" -> "Expenses"
                                    "income" -> "Income"
                                    else -> "All Types"
                                }
                                val isSelected = t == typeFilter
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { viewModel.setTransactionTypeFilter(t) },
                                    color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                    border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) GoldLight else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Category filter chips
                    item {
                        val scrollState = rememberScrollState()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .horizontalScroll(scrollState),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (listOf("All") + MoneyConstants.categories).forEach { cat ->
                                val isSelected = cat == categoryFilter
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { viewModel.setTransactionCategoryFilter(cat) },
                                    color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                    border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) GoldLight else TextMuted,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Transactions list or empty state
                    if (filteredTransactions.isEmpty()) {
                        item {
                            MoneyEmptyState(
                                onActionClick = { showAddTransactionDialog = true },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(filteredTransactions, key = { it.id }) { tx ->
                            TransactionItemCard(
                                transaction = tx,
                                onEdit = { transactionToEdit = tx },
                                onDelete = { transactionToDelete = tx },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                "Budgets" -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Category Budgets",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${MoneyConstants.formatCurrency(totalExpenses)} spent of ${MoneyConstants.formatCurrency(totalBudget)} total limit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Button(
                                onClick = { showAddBudgetDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("add_budget_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Budget", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (budgets.isEmpty()) {
                        item {
                            MoneyEmptyState(
                                message = "No category budgets set for $selectedMonthYear.",
                                actionLabel = "Set First Budget",
                                onActionClick = { showAddBudgetDialog = true },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(budgets, key = { it.id }) { budget ->
                            val spent = monthTransactions
                                .filter { it.type == "expense" && it.category.equals(budget.category, ignoreCase = true) }
                                .sumOf { it.amount }

                            BudgetCategoryCard(
                                budget = budget,
                                spentAmount = spent,
                                onEdit = { budgetToEdit = budget },
                                onDelete = { budgetToDelete = budget },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                "Savings" -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val totalSaved = savingsGoals.sumOf { it.currentSaved }
                            val totalTarget = savingsGoals.sumOf { it.targetAmount }
                            Column {
                                Text(
                                    text = "Strategic Savings Goals",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${MoneyConstants.formatCurrency(totalSaved)} accumulated toward ${MoneyConstants.formatCurrency(totalTarget)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Button(
                                onClick = { showAddSavingsGoalDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = DarkSurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("add_savings_goal_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Goal", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (savingsGoals.isEmpty()) {
                        item {
                            MoneyEmptyState(
                                message = "No savings targets defined yet. Build your sovereign fortress of capital.",
                                actionLabel = "Create Savings Goal",
                                onActionClick = { showAddSavingsGoalDialog = true },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(savingsGoals, key = { it.id }) { goal ->
                            SavingsGoalCard(
                                goal = goal,
                                onAddContribution = { savingsGoalForContribution = goal },
                                onEdit = { savingsGoalToEdit = goal },
                                onDelete = { savingsGoalToDelete = goal },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                "Insights" -> {
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SectionHeader(
                                title = "AI Financial Strategist Insights",
                                subtitle = "Objective diagnostic analysis synthesized from your actual cash flow"
                            )

                            // 1. Savings Rate Metric Card
                            val savingsRate = if (totalIncome > 0) ((netBalance / totalIncome) * 100).toInt() else 0
                            LifeOsCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(32.dp).background(GoldContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldLight, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Monthly Savings / Retention Rate", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(
                                            text = if (savingsRate >= 20) "$savingsRate% retention rate (Healthy • Exceeds 20% benchmark)" else "$savingsRate% retention rate",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (savingsRate >= 20) EmeraldSuccess else RoseUrgent
                                        )
                                    }
                                }
                            }

                            // 2. Top Expense Driver Card
                            val topExpenseCat = monthTransactions
                                .filter { it.type == "expense" }
                                .groupBy { it.category }
                                .maxByOrNull { entry -> entry.value.sumOf { it.amount } }

                            topExpenseCat?.let { (cat, txs) ->
                                val catTotal = txs.sumOf { it.amount }
                                val catPct = if (totalExpenses > 0) ((catTotal / totalExpenses) * 100).toInt() else 0
                                LifeOsCard {
                                    Text("Primary Capital Outflow Driver", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$cat is your largest expenditure this month at ${MoneyConstants.formatCurrency(catTotal)} ($catPct% of total spending).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            // 3. 50/30/20 Rule Breakdown
                            val needsCategories = setOf("bills", "food", "transportation", "health and wellbeing", "health")
                            val wantsCategories = setOf("shopping", "entertainment", "other")
                            val savingsCategories = setOf("savings", "education")

                            val needsSpent = monthTransactions.filter { it.type == "expense" && it.category.lowercase() in needsCategories }.sumOf { it.amount }
                            val wantsSpent = monthTransactions.filter { it.type == "expense" && it.category.lowercase() in wantsCategories }.sumOf { it.amount }
                            val savingsAllocated = monthTransactions.filter { it.type == "expense" && it.category.lowercase() in savingsCategories }.sumOf { it.amount }

                            val needsPct = if (totalExpenses > 0) ((needsSpent / totalExpenses) * 100).toInt() else 0
                            val wantsPct = if (totalExpenses > 0) ((wantsSpent / totalExpenses) * 100).toInt() else 0
                            val savingsPct = if (totalExpenses > 0) ((savingsAllocated / totalExpenses) * 100).toInt() else 0

                            LifeOsCard {
                                Text("50 / 30 / 20 Structural Allocation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Ideal: 50% Needs, 30% Wants, 20% Compounding Savings", style = MaterialTheme.typography.bodySmall, color = TextMuted)

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Essential Needs: ${MoneyConstants.formatCurrency(needsSpent)} ($needsPct%)", style = MaterialTheme.typography.labelSmall, color = SapphireAccent)
                                    Text("Target: 50%", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                LifeOsProgressBar(progressPercent = needsPct, barColor = SapphireAccent)

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Discretionary Wants: ${MoneyConstants.formatCurrency(wantsSpent)} ($wantsPct%)", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                                    Text("Target: 30%", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                LifeOsProgressBar(progressPercent = wantsPct, barColor = GoldPrimary)

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Investments & Reserve: ${MoneyConstants.formatCurrency(savingsAllocated)} ($savingsPct%)", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                                    Text("Target: 20%", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                LifeOsProgressBar(progressPercent = savingsPct, barColor = EmeraldSuccess)
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    // 1. Create Transaction Dialog
    if (showAddTransactionDialog) {
        CreateOrEditTransactionDialog(
            initialTransaction = null,
            currentMonthYear = selectedMonthYear,
            onDismiss = { showAddTransactionDialog = false },
            onSave = { title, cat, amt, type, date, notes, monthYear ->
                viewModel.addDetailedTransaction(title, cat, amt, type, date, notes, monthYear)
                showAddTransactionDialog = false
            }
        )
    }

    // 2. Edit Transaction Dialog
    transactionToEdit?.let { tx ->
        CreateOrEditTransactionDialog(
            initialTransaction = tx,
            currentMonthYear = tx.monthYear,
            onDismiss = { transactionToEdit = null },
            onSave = { title, cat, amt, type, date, notes, monthYear ->
                viewModel.updateTransaction(
                    tx.copy(
                        title = title,
                        category = cat,
                        amount = amt,
                        type = type,
                        date = date,
                        notes = notes,
                        monthYear = monthYear
                    )
                )
                transactionToEdit = null
            }
        )
    }

    // 3. Delete Transaction Dialog
    transactionToDelete?.let { tx ->
        ConfirmDeleteDialog(
            itemType = "Transaction",
            itemTitle = "${tx.title} (${MoneyConstants.formatCurrency(tx.amount)})",
            onDismiss = { transactionToDelete = null },
            onConfirm = {
                viewModel.deleteTransaction(tx.id)
                transactionToDelete = null
            }
        )
    }

    // 4. Create Budget Dialog
    if (showAddBudgetDialog) {
        CreateOrEditBudgetDialog(
            initialBudget = null,
            currentMonthYear = selectedMonthYear,
            onDismiss = { showAddBudgetDialog = false },
            onSave = { category, limit, monthYear, notes ->
                viewModel.addBudget(category, limit, monthYear, notes)
                showAddBudgetDialog = false
            }
        )
    }

    // 5. Edit Budget Dialog
    budgetToEdit?.let { b ->
        CreateOrEditBudgetDialog(
            initialBudget = b,
            currentMonthYear = b.monthYear,
            onDismiss = { budgetToEdit = null },
            onSave = { category, limit, monthYear, notes ->
                viewModel.updateBudget(b.copy(category = category, monthlyLimit = limit, monthYear = monthYear, notes = notes))
                budgetToEdit = null
            }
        )
    }

    // 6. Delete Budget Dialog
    budgetToDelete?.let { b ->
        ConfirmDeleteDialog(
            itemType = "Budget",
            itemTitle = "${b.category} Budget (${MoneyConstants.formatCurrency(b.monthlyLimit)})",
            onDismiss = { budgetToDelete = null },
            onConfirm = {
                viewModel.deleteBudget(b.id)
                budgetToDelete = null
            }
        )
    }

    // 7. Create Savings Goal Dialog
    if (showAddSavingsGoalDialog) {
        CreateOrEditSavingsGoalDialog(
            initialGoal = null,
            onDismiss = { showAddSavingsGoalDialog = false },
            onSave = { title, target, current, date, cat, notes ->
                viewModel.addSavingsGoal(title, target, current, date, cat, notes)
                showAddSavingsGoalDialog = false
            }
        )
    }

    // 8. Edit Savings Goal Dialog
    savingsGoalToEdit?.let { g ->
        CreateOrEditSavingsGoalDialog(
            initialGoal = g,
            onDismiss = { savingsGoalToEdit = null },
            onSave = { title, target, current, date, cat, notes ->
                viewModel.updateSavingsGoal(g.copy(title = title, targetAmount = target, currentSaved = current, targetDate = date, category = cat, notes = notes))
                savingsGoalToEdit = null
            }
        )
    }

    // 9. Add Contribution Dialog
    savingsGoalForContribution?.let { g ->
        AddContributionDialog(
            goalTitle = g.title,
            onDismiss = { savingsGoalForContribution = null },
            onConfirm = { contribution ->
                viewModel.addContributionToSavingsGoal(g, contribution)
                savingsGoalForContribution = null
            }
        )
    }

    // 10. Delete Savings Goal Dialog
    savingsGoalToDelete?.let { g ->
        ConfirmDeleteDialog(
            itemType = "Savings Goal",
            itemTitle = g.title,
            onDismiss = { savingsGoalToDelete = null },
            onConfirm = {
                viewModel.deleteSavingsGoal(g.id)
                savingsGoalToDelete = null
            }
        )
    }
}

// Backwards-compatible CreateTransactionDialog adapter for any callers
@Composable
fun CreateTransactionDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, category: String, amount: Double, type: String) -> Unit
) {
    CreateOrEditTransactionDialog(
        initialTransaction = null,
        onDismiss = onDismiss,
        onSave = { title, cat, amt, type, date, notes, monthYear ->
            onConfirm(title, cat, amt, type)
        }
    )
}
