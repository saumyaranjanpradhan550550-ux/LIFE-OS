package com.example.ui.screens.money

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Category
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoseUrgent
import com.example.ui.theme.SapphireAccent
import java.text.NumberFormat
import java.util.Locale

object MoneyConstants {
    val categories: List<String> = listOf(
        "Food",
        "Education",
        "Transportation",
        "Shopping",
        "Bills",
        "Entertainment",
        "Health and wellbeing",
        "Savings",
        "Work",
        "Other"
    )

    fun getCategoryIcon(category: String): ImageVector {
        return when (category.lowercase()) {
            "food" -> Icons.Default.Fastfood
            "education" -> Icons.Default.School
            "transportation" -> Icons.Default.DirectionsCar
            "shopping" -> Icons.Default.ShoppingBag
            "bills" -> Icons.Default.Receipt
            "entertainment" -> Icons.Default.Movie
            "health and wellbeing", "health" -> Icons.Default.FitnessCenter
            "savings" -> Icons.Default.Savings
            "work" -> Icons.Default.Work
            else -> Icons.Default.Category
        }
    }

    fun getCategoryColor(category: String): Color {
        return when (category.lowercase()) {
            "food" -> GoldPrimary
            "bills" -> RoseUrgent
            "savings" -> EmeraldSuccess
            "work" -> EmeraldSuccess
            "education" -> SapphireAccent
            "health and wellbeing", "health" -> Color(0xFF14B8A6)
            "transportation" -> Color(0xFF8B5CF6)
            "entertainment" -> Color(0xFFEC4899)
            "shopping" -> Color(0xFFF97316)
            else -> SapphireAccent
        }
    }

    fun formatCurrency(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        return formatter.format(amount)
    }
}
