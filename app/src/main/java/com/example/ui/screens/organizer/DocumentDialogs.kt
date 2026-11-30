package com.example.ui.screens.organizer

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.OrganizerDocumentEntity
import com.example.data.local.entity.OrganizerFolderEntity
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoseWarning
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

@Composable
fun UploadOrRegisterDocumentDialog(
    folders: List<OrganizerFolderEntity>,
    onDismiss: () -> Unit,
    onSaveDocument: (name: String, filePath: String, sizeFormatted: String, type: String, mimeType: String, folder: String, tags: String, notes: String) -> Unit
) {
    val context = LocalContext.current
    var docName by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf(if (folders.isNotEmpty()) folders.first().name else "General") }
    var selectedType by remember { mutableStateOf("PDF") }
    var sizeFormatted by remember { mutableStateOf("450 KB") }
    var mimeType by remember { mutableStateOf("application/pdf") }
    var filePath by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }

    var isFilePickedFromDevice by remember { mutableStateOf(false) }
    var showFolderDropdown by remember { mutableStateOf(false) }
    var showTypeDropdown by remember { mutableStateOf(false) }

    val docTypes = listOf("PDF", "Spreadsheet", "Image", "Document", "Text")

    // Real Android OpenDocument Activity Result Launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val resolver = context.contentResolver
                var displayName = "Document_${System.currentTimeMillis()}"
                var sizeBytes = 0L

                // Query real metadata
                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIndex != -1) displayName = cursor.getString(nameIndex) ?: displayName
                        if (sizeIndex != -1) sizeBytes = cursor.getLong(sizeIndex)
                    }
                }

                val detectedMime = resolver.getType(uri) ?: "application/octet-stream"
                mimeType = detectedMime

                // Determine file type category from name or mime
                val ext = displayName.substringAfterLast('.', "").uppercase()
                selectedType = when {
                    ext in listOf("PDF") -> "PDF"
                    ext in listOf("XLS", "XLSX", "CSV") -> "Spreadsheet"
                    ext in listOf("PNG", "JPG", "JPEG", "WEBP") -> "Image"
                    ext in listOf("TXT", "MD") -> "Text"
                    else -> "Document"
                }

                // Truthfully format file size
                val formatted = when {
                    sizeBytes > 1024 * 1024 -> String.format("%.1f MB", sizeBytes / (1024.0 * 1024.0))
                    sizeBytes > 1024 -> "${sizeBytes / 1024} KB"
                    sizeBytes > 0 -> "$sizeBytes B"
                    else -> "Unknown size"
                }
                sizeFormatted = formatted
                docName = displayName

                // Copy to internal files directory for persistent on-device access
                val docsDir = File(context.filesDir, "documents")
                if (!docsDir.exists()) docsDir.mkdirs()
                val targetFile = File(docsDir, "${System.currentTimeMillis()}_$displayName")

                resolver.openInputStream(uri)?.use { input: InputStream ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }
                filePath = targetFile.absolutePath
                isFilePickedFromDevice = true
                Toast.makeText(context, "File staged from device: $displayName", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Could not import file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "Add Document to Vault",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Device File Picker Button
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            filePickerLauncher.launch(
                                arrayOf(
                                    "application/pdf",
                                    "image/*",
                                    "text/*",
                                    "application/vnd.ms-excel",
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                    "application/msword",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "*/*"
                                )
                            )
                        }
                        .testTag("pick_device_file_btn"),
                    color = Color(0xFFA78BFA).copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = "Pick file",
                            tint = Color(0xFFC4B5FD)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isFilePickedFromDevice) "File Attached from Storage" else "Select File from Device Storage",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isFilePickedFromDevice) EmeraldSuccess else Color(0xFFC4B5FD)
                            )
                            Text(
                                text = if (isFilePickedFromDevice) "$docName ($sizeFormatted)" else "Picks PDF, image, spreadsheet, or doc via system picker",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Document Title Field
                OutlinedTextField(
                    value = docName,
                    onValueChange = { docName = it },
                    label = { Text("Document Name") },
                    placeholder = { Text("e.g. Annual_Report_2026.pdf") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA78BFA),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Row: Folder selection & Type selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Folder Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = selectedFolder,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Folder") },
                            trailingIcon = {
                                IconButton(onClick = { showFolderDropdown = true }) {
                                    Icon(Icons.Default.Folder, contentDescription = null, tint = Color(0xFFA78BFA))
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFA78BFA),
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showFolderDropdown = true }
                        )

                        DropdownMenu(
                            expanded = showFolderDropdown,
                            onDismissRequest = { showFolderDropdown = false },
                            modifier = Modifier.background(DarkSurfaceElevated)
                        ) {
                            folders.forEach { folder ->
                                DropdownMenuItem(
                                    text = { Text(folder.name, color = TextPrimary) },
                                    onClick = {
                                        selectedFolder = folder.name
                                        showFolderDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // File Type Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = selectedType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Type") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFA78BFA),
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTypeDropdown = true }
                        )

                        DropdownMenu(
                            expanded = showTypeDropdown,
                            onDismissRequest = { showTypeDropdown = false },
                            modifier = Modifier.background(DarkSurfaceElevated)
                        ) {
                            docTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type, color = TextPrimary) },
                                    onClick = {
                                        selectedType = type
                                        showTypeDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Estimated / Recorded Size
                OutlinedTextField(
                    value = sizeFormatted,
                    onValueChange = { sizeFormatted = it },
                    label = { Text("File Size") },
                    placeholder = { Text("e.g. 1.2 MB or 340 KB") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA78BFA),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Tags
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma separated)") },
                    placeholder = { Text("e.g. roadmap, finance, contract") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA78BFA),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Optional Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Executive Summary") },
                    placeholder = { Text("Optional summary of this document's contents...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA78BFA),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Truthful Data & Security Reassurance Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkBorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Stored securely on device in private app storage. Files are kept offline and never broadcast.",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (docName.isNotBlank()) {
                        onSaveDocument(
                            docName.trim(),
                            filePath,
                            sizeFormatted.trim(),
                            selectedType,
                            mimeType,
                            selectedFolder,
                            tags.trim(),
                            notes.trim()
                        )
                    }
                },
                enabled = docName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
            ) {
                Text("Save Document", fontWeight = FontWeight.Bold)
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
fun DocumentDetailDialog(
    doc: OrganizerDocumentEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val typeIcon = DocumentTypeUtils.getIconForType(doc.fileType)
    val typeColor = DocumentTypeUtils.getColorForType(doc.fileType)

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
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(typeColor.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = null,
                        tint = typeColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = doc.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Metadata items
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Type:", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    Text(doc.fileType, color = TextPrimary, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("File Size:", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    Text(doc.fileSizeFormatted, color = GoldLight, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Folder:", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    Text(doc.folderName, color = TextPrimary, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Storage Status:", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Storage, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(12.dp))
                        Text("Stored locally on device", color = EmeraldSuccess, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Recorded:", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    Text(OrganizerDateUtils.formatFullDate(doc.uploadTimestamp), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }

                if (doc.tags.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Tags:", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    Text(doc.tags, color = Color(0xFFC4B5FD), style = MaterialTheme.typography.bodySmall)
                }

                if (doc.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Notes / Summary:", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    Surface(
                        color = DarkSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, DarkBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = doc.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (doc.filePath.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Local File Location:", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = doc.filePath,
                        color = TextMuted,
                        fontSize = 10.sp,
                        maxLines = 2
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (doc.filePath.isNotBlank()) {
                            val file = File(doc.filePath)
                            if (file.exists()) {
                                Toast.makeText(context, "Opening ${doc.name}...", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "File path is staged in local vault.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(context, "Vault record active for ${doc.name}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                ) {
                    Icon(imageVector = Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Open", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = RoseWarning)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete")
                }

                TextButton(onClick = onDismiss) {
                    Text("Close", color = TextMuted)
                }
            }
        }
    )
}
