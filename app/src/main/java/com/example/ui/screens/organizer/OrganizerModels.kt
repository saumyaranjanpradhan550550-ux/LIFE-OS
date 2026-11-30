package com.example.ui.screens.organizer

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class NoteSortOrder(val label: String) {
    NEWEST("Newest Updated"),
    OLDEST("Oldest Created"),
    ALPHABETICAL("Alphabetical (A-Z)")
}

enum class NoteFilterType(val label: String) {
    ALL("All Notes"),
    FAVORITES("Favorites"),
    PINNED("Pinned"),
    ARCHIVED("Archived")
}

data class NoteColorOption(
    val id: String,
    val name: String,
    val hex: String,
    val color: Color
)

object NoteColorPalette {
    val options = listOf(
        NoteColorOption("charcoal", "Charcoal", "#161922", Color(0xFF161922)),
        NoteColorOption("slate", "Deep Slate", "#1E2230", Color(0xFF1E2230)),
        NoteColorOption("violet", "Imperial Violet", "#2E1065", Color(0xFF2E1065)),
        NoteColorOption("emerald", "Forest Emerald", "#064E3B", Color(0xFF064E3B)),
        NoteColorOption("amber", "Warm Amber", "#451A03", Color(0xFF451A03)),
        NoteColorOption("cyan", "Midnight Cyan", "#083344", Color(0xFF083344)),
        NoteColorOption("rose", "Dark Crimson", "#4C0519", Color(0xFF4C0519))
    )

    fun getColor(hex: String): Color {
        return options.find { it.hex.equals(hex, ignoreCase = true) }?.color
            ?: Color(0xFF1E2230)
    }
}

object OrganizerDateUtils {
    fun formatRelativeTime(timestamp: Long): String {
        if (timestamp <= 0) return "Recently"
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        val minutes = diff / (1000 * 60)
        val hours = diff / (1000 * 60 * 60)
        val days = diff / (1000 * 60 * 60 * 24)

        return when {
            diff < 60000L -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days == 1L -> "Yesterday"
            days < 7 -> "${days}d ago"
            else -> {
                val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                sdf.format(Date(timestamp))
            }
        }
    }

    fun formatFullDate(timestamp: Long): String {
        if (timestamp <= 0) return ""
        val sdf = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}

object DocumentTypeUtils {
    fun getIconForType(fileType: String): ImageVector {
        return when (fileType.uppercase(Locale.getDefault())) {
            "PDF" -> Icons.Default.PictureAsPdf
            "SPREADSHEET", "EXCEL", "XLSX", "CSV" -> Icons.Default.TableChart
            "IMAGE", "PHOTO", "PNG", "JPG", "JPEG" -> Icons.Default.Image
            "TEXT", "TXT", "MD", "MARKDOWN" -> Icons.Default.TextFields
            else -> Icons.Default.Description
        }
    }

    fun getColorForType(fileType: String): Color {
        return when (fileType.uppercase(Locale.getDefault())) {
            "PDF" -> Color(0xFFEF4444) // Red
            "SPREADSHEET", "EXCEL", "XLSX", "CSV" -> Color(0xFF10B981) // Green
            "IMAGE", "PHOTO", "PNG", "JPG", "JPEG" -> Color(0xFF38BDF8) // Sky Blue
            "TEXT", "TXT", "MD", "MARKDOWN" -> Color(0xFFA78BFA) // Violet
            else -> Color(0xFFF59E0B) // Gold
        }
    }
}
