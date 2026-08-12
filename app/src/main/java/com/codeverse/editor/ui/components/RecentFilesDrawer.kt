package com.codeverse.editor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

@Composable
fun RecentFilesDrawer(
    activeFileUri: String,
    recentFiles: List<String>,
    onOpenFile: (String) -> Unit,
    onCreateNewFile: (String, String) -> Unit,
    onCloseDrawer: () -> Unit
) {
    var showNewFileDialog by remember { mutableStateOf(false) }
    var newFileName by remember { mutableStateOf("Untitled.kt") }

    ModalDrawerSheet(
        drawerContainerColor = Color(0xFF1E1E2E),
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = null,
                    tint = Color(0xFFC792EA),
                    modifier = Modifier.size(32.dp)
                )
                Column {
                    Text(
                        text = "CodeVerse Studio",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "IS2205 Mobile Text Editor",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFA6ADC8))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFF313244))
            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Text(
                text = "FILE ACTIONS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF585B70),
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            FilledTonalButton(
                onClick = {
                    showNewFileDialog = true
                },
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF313244)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF89B4FA))
                Spacer(modifier = Modifier.width(8.dp))
                Text("New File...", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Recent Files List
            Text(
                text = "RECENT FILES",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF585B70),
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(recentFiles) { filePath ->
                    val file = File(filePath)
                    val isActive = filePath == activeFileUri
                    val icon = when {
                        file.name.endsWith(".kt") -> Icons.Default.Code
                        file.name.endsWith(".md") -> Icons.Default.Description
                        else -> Icons.Default.InsertDriveFile
                    }

                    Surface(
                        color = if (isActive) Color(0xFF45475A) else Color.Transparent,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onOpenFile(filePath)
                                onCloseDrawer()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isActive) Color(0xFFA6E3A1) else Color(0xFF89B4FA)
                            )
                            Column {
                                Text(
                                    text = file.name,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = filePath,
                                    color = Color(0xFF7F849C),
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF313244))
            Spacer(modifier = Modifier.height(12.dp))

            // Quick Presets / Templates
            Text(
                text = "TEMPLATES",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF585B70),
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {
                        onCreateNewFile("Demo.kt", KOTLIN_TEMPLATE)
                        onCloseDrawer()
                    },
                    label = { Text("Kotlin App", fontSize = 11.sp, color = Color.White) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF313244))
                )

                AssistChip(
                    onClick = {
                        onCreateNewFile("README.md", MARKDOWN_TEMPLATE)
                        onCloseDrawer()
                    },
                    label = { Text("Markdown Doc", fontSize = 11.sp, color = Color.White) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF313244))
                )
            }
        }
    }

    // New File Dialog
    if (showNewFileDialog) {
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false },
            containerColor = Color(0xFF1E1E2E),
            title = { Text("Create New File", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter file name with extension (.kt, .md, .txt):", color = Color(0xFFCDD6F4))
                    OutlinedTextField(
                        value = newFileName,
                        onValueChange = { newFileName = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF89B4FA)
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newFileName.isNotBlank()) {
                            val template = if (newFileName.endsWith(".md")) MARKDOWN_TEMPLATE else KOTLIN_TEMPLATE
                            onCreateNewFile(newFileName, template)
                            showNewFileDialog = false
                            onCloseDrawer()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF89B4FA))
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFileDialog = false }) {
                    Text("Cancel", color = Color(0xFFF38BA8))
                }
            }
        )
    }
}

private const val KOTLIN_TEMPLATE = """package com.codeverse.demo

fun main() {
    val message = "Welcome to CodeVerse Mobile Text Editor!"
    println(message)
}
"""

private const val MARKDOWN_TEMPLATE = """# Mobile Text Editor Project

## Overview
This mobile app supports:
- **Kotlin & Markdown** syntax highlighting
- Local history & **Crash Recovery**
- **Incremental Delta Version Control**

```kotlin
val status = "Ready"
println(status)
```
"""
