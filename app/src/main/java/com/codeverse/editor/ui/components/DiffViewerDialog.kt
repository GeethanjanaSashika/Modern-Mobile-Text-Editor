// Member 3 Contribution: Line-by-Line Structural Diff Inspector & Rollback
package com.codeverse.editor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.codeverse.editor.data.DiffLine
import com.codeverse.editor.data.DiffType
import com.codeverse.editor.data.FileVersionEntity

@Composable
fun DiffViewerDialog(
    version: FileVersionEntity,
    diffLines: List<DiffLine>,
    onDismiss: () -> Unit,
    onRollback: (FileVersionEntity) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF1E1E2E),
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Diff Inspection • ${version.versionName}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Comparing Snapshot vs Active Buffer (${version.commitMessage})",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFA6ADC8))
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFF313244))
                Spacer(modifier = Modifier.height(12.dp))

                // Diff Lines List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFF181825))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(diffLines) { line ->
                        val bgColor = when (line.type) {
                            DiffType.ADDED -> Color(0x33A6E3A1)   // Soft transparent green
                            DiffType.DELETED -> Color(0x33F38BA8) // Soft transparent red
                            DiffType.UNCHANGED -> Color.Transparent
                        }

                        val textColor = when (line.type) {
                            DiffType.ADDED -> Color(0xFFA6E3A1)
                            DiffType.DELETED -> Color(0xFFF38BA8)
                            DiffType.UNCHANGED -> Color(0xFFCDD6F4)
                        }

                        val symbol = when (line.type) {
                            DiffType.ADDED -> "+"
                            DiffType.DELETED -> "-"
                            DiffType.UNCHANGED -> " "
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bgColor)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${line.oldLineNumber ?: line.newLineNumber ?: ""}".padStart(4),
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFF585B70)
                                ),
                                modifier = Modifier.width(40.dp)
                            )

                            Text(
                                text = symbol,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                ),
                                modifier = Modifier.width(20.dp)
                            )

                            Text(
                                text = line.text,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    color = textColor
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Actions Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color(0xFFCDD6F4))
                    }

                    Button(
                        onClick = { onRollback(version) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF38BA8))
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Rollback Active Buffer to ${version.versionName}",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
