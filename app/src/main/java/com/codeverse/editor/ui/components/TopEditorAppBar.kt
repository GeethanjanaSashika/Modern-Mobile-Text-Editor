package com.codeverse.editor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopEditorAppBar(
    fileName: String,
    isReadOnly: Boolean,
    isWordWrap: Boolean,
    isMarkdownPreviewVisible: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onMenuClick: () -> Unit,
    onToggleReadOnly: () -> Unit,
    onToggleWordWrap: () -> Unit,
    onToggleMarkdownPreview: () -> Unit,
    onToggleSearchReplace: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSaveFile: () -> Unit,
    onSaveAs: () -> Unit,
    onFormatCode: () -> Unit,
    onOpenCommitDialog: () -> Unit,
    onOpenVersionHistory: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF1E1E2E), // Modern Catppuccin / Material Dark
            titleContentColor = Color.White
        ),
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = Color.White
                )
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )

                if (isReadOnly) {
                    Surface(
                        color = Color(0xFFE53935),
                        shape = MaterialTheme.shapes.extraSmall,
                    ) {
                        Text(
                            text = "READ-ONLY",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }
        },
        actions = {
            // Read-Only Lock Toggle
            IconButton(onClick = onToggleReadOnly) {
                Icon(
                    imageVector = if (isReadOnly) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = "Read Only Lock",
                    tint = if (isReadOnly) Color(0xFFFF5252) else Color(0xFF81C784)
                )
            }

            // Word Wrap Toggle
            IconButton(onClick = onToggleWordWrap) {
                Icon(
                    imageVector = Icons.Default.FormatAlignLeft,
                    contentDescription = "Toggle Word Wrap",
                    tint = if (isWordWrap) Color(0xFF82AAFF) else Color(0xFF676E95)
                )
            }

            // Markdown Preview Toggle
            IconButton(onClick = onToggleMarkdownPreview) {
                Icon(
                    imageVector = if (isMarkdownPreviewVisible) Icons.Default.Visibility else Icons.Outlined.Visibility,
                    contentDescription = "Toggle Preview",
                    tint = if (isMarkdownPreviewVisible) Color(0xFFFFCB6B) else Color(0xFF676E95)
                )
            }

            // Undo
            IconButton(onClick = onUndo, enabled = canUndo) {
                Icon(
                    imageVector = Icons.Default.Undo,
                    contentDescription = "Undo",
                    tint = if (canUndo) Color.White else Color(0xFF45475A)
                )
            }

            // Redo
            IconButton(onClick = onRedo, enabled = canRedo) {
                Icon(
                    imageVector = Icons.Default.Redo,
                    contentDescription = "Redo",
                    tint = if (canRedo) Color.White else Color(0xFF45475A)
                )
            }

            // Save File / Save Snapshot
            IconButton(onClick = onSaveFile) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Save File",
                    tint = Color(0xFF81C784)
                )
            }

            // Overflow Menu
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More Options",
                        tint = Color.White
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color(0xFF252538))
                ) {
                    DropdownMenuItem(
                        text = { Text("Search & Replace", color = Color.White) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF82AAFF)) },
                        onClick = {
                            menuExpanded = false
                            onToggleSearchReplace()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Format Kotlin Code", color = Color.White) },
                        leadingIcon = { Icon(Icons.Default.Build, contentDescription = null, tint = Color(0xFFFFCB6B)) },
                        onClick = {
                            menuExpanded = false
                            onFormatCode()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Create Version Snapshot (Commit)", color = Color.White) },
                        leadingIcon = { Icon(Icons.Default.AccountTree, contentDescription = null, tint = Color(0xFFC792EA)) },
                        onClick = {
                            menuExpanded = false
                            onOpenCommitDialog()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("View Commit History & Diffs", color = Color.White) },
                        leadingIcon = { Icon(Icons.Default.History, contentDescription = null, tint = Color(0xFF81C784)) },
                        onClick = {
                            menuExpanded = false
                            onOpenVersionHistory()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Save As... (UTF-8)", color = Color.White) },
                        leadingIcon = { Icon(Icons.Default.Save, contentDescription = null, tint = Color(0xFFFF8A65)) },
                        onClick = {
                            menuExpanded = false
                            onSaveAs()
                        }
                    )
                }
            }
        }
    )
}
