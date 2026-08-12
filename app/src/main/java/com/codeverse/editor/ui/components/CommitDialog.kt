// Member 3 Contribution: Version Commit Dialog Interface
package com.codeverse.editor.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CommitDialog(
    fileName: String,
    onDismiss: () -> Unit,
    onCommit: (String) -> Unit
) {
    var commitMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E2E),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Commit Version Snapshot",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "File: $fileName",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF89B4FA))
                )
                Text(
                    text = "This will generate a delta patch (diff string) stored incrementally in Room database without duplicating base file content.",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFA6ADC8))
                )
                OutlinedTextField(
                    value = commitMessage,
                    onValueChange = { commitMessage = it },
                    placeholder = { Text("e.g. Added user login function", color = Color(0xFF6C7086)) },
                    label = { Text("Commit Message", color = Color(0xFFC792EA)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFC792EA),
                        unfocusedBorderColor = Color(0xFF45475A)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (commitMessage.isNotBlank()) {
                        onCommit(commitMessage)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC792EA))
            ) {
                Text("Save Snapshot (Delta Patch)", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFFF38BA8))
            }
        }
    )
}
