package com.codeverse.editor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SearchReplaceBar(
    searchQuery: String,
    replaceQuery: String,
    matchCount: Int,
    activeMatchIndex: Int,
    onSearchChange: (String) -> Unit,
    onReplaceChange: (String) -> Unit,
    onNextMatch: () -> Unit,
    onPrevMatch: () -> Unit,
    onReplaceCurrent: () -> Unit,
    onReplaceAll: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        color = Color(0xFF1E1E2E),
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Search Input Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search text...", color = Color(0xFF6C7086)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF89B4FA),
                        unfocusedBorderColor = Color(0xFF45475A),
                        focusedContainerColor = Color(0xFF181825),
                        unfocusedContainerColor = Color(0xFF181825)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = if (matchCount > 0) "${activeMatchIndex + 1}/$matchCount" else "0 matches",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (matchCount > 0) Color(0xFFA6E3A1) else Color(0xFFF38BA8),
                        fontWeight = FontWeight.Bold
                    )
                )

                IconButton(onClick = onPrevMatch, enabled = matchCount > 0) {
                    Icon(Icons.Default.NavigateBefore, contentDescription = "Previous Match", tint = Color.White)
                }

                IconButton(onClick = onNextMatch, enabled = matchCount > 0) {
                    Icon(Icons.Default.NavigateNext, contentDescription = "Next Match", tint = Color.White)
                }

                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close Search", tint = Color(0xFFF38BA8))
                }
            }

            // Replace Input Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = replaceQuery,
                    onValueChange = onReplaceChange,
                    placeholder = { Text("Replace with...", color = Color(0xFF6C7086)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFCBA6F7),
                        unfocusedBorderColor = Color(0xFF45475A),
                        focusedContainerColor = Color(0xFF181825),
                        unfocusedContainerColor = Color(0xFF181825)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = onReplaceCurrent,
                    enabled = matchCount > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF89B4FA))
                ) {
                    Text("Replace", fontSize = 11.sp)
                }

                Button(
                    onClick = onReplaceAll,
                    enabled = matchCount > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5C2E7))
                ) {
                    Text("All", fontSize = 11.sp, color = Color.Black)
                }
            }
        }
    }
}
