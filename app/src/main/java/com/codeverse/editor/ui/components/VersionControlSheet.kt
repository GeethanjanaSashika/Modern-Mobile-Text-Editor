// Member 3 Contribution: Version History Timeline & Commit Sheet
package com.codeverse.editor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codeverse.editor.data.FileVersionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VersionControlSheet(
    fileName: String,
    versions: List<FileVersionEntity>,
    onDismiss: () -> Unit,
    onInspectDiff: (FileVersionEntity) -> Unit,
    onRollback: (FileVersionEntity) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E2E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountTree,
                        contentDescription = null,
                        tint = Color(0xFFC792EA)
                    )
                    Column {
                        Text(
                            text = "Version Control History",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "$fileName • ${versions.size} Saved Snapshots",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFA6ADC8))
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (versions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No version snapshots saved yet.\nClick 'Create Version Snapshot' in top menu!",
                        color = Color(0xFF6C7086),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 400.dp)
                ) {
                    items(versions.reversed()) { version ->
                        val dateStr = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
                            .format(Date(version.timestamp))

                        Surface(
                            color = Color(0xFF252538),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = version.versionName,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = Color(0xFF89B4FA),
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        )

                                        if (version.isBaseVersion) {
                                            Surface(
                                                color = Color(0xFF45475A),
                                                shape = MaterialTheme.shapes.extraSmall
                                            ) {
                                                Text(
                                                    text = "BASE SNAPSHOT",
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                    fontSize = 8.sp,
                                                    color = Color(0xFFA6E3A1),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = version.commitMessage,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = dateStr,
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF6C7086))
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(onClick = { onInspectDiff(version) }) {
                                        Icon(
                                            imageVector = Icons.Default.Compare,
                                            contentDescription = "Diff View",
                                            tint = Color(0xFFFFCB6B)
                                        )
                                    }

                                    IconButton(onClick = { onRollback(version) }) {
                                        Icon(
                                            imageVector = Icons.Default.Restore,
                                            contentDescription = "Rollback",
                                            tint = Color(0xFFF38BA8)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
