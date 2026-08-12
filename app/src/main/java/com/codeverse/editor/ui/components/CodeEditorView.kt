package com.codeverse.editor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codeverse.editor.core.KotlinSyntaxHighlighter
import com.codeverse.editor.core.MarkdownSyntaxHighlighter

@Composable
fun CodeEditorView(
    text: String,
    fileName: String,
    isReadOnly: Boolean,
    isWordWrap: Boolean,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lines = remember(text) { text.lines() }
    val lineCount = lines.size
    val wordCount = remember(text) {
        if (text.isBlank()) 0 else text.trim().split("\\s+".toRegex()).size
    }
    val charCount = text.length

    val verticalScrollState = rememberScrollState()
    val horizontalScrollState = rememberScrollState()

    // Determine syntax highlighter based on file extension
    val visualTransformation = remember(fileName, text) {
        VisualTransformation { originalText ->
            val annotated: AnnotatedString = when {
                fileName.endsWith(".kt", ignoreCase = true) -> KotlinSyntaxHighlighter.highlight(originalText.text)
                fileName.endsWith(".md", ignoreCase = true) -> MarkdownSyntaxHighlighter.highlight(originalText.text)
                else -> AnnotatedString(originalText.text)
            }
            TransformedText(annotated, OffsetMapping.Identity)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF181825)) // Dark IDE background
    ) {
        // Main Editor Area (Gutter + Text Field)
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(verticalScrollState)
        ) {
            // Line Number Gutter
            Column(
                modifier = Modifier
                    .background(Color(0xFF11111B))
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                for (i in 1..lineCount.coerceAtLeast(1)) {
                    Text(
                        text = "$i",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = Color(0xFF585B70),
                            textAlign = TextAlign.End
                        )
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp),
                color = Color(0xFF313244)
            )

            // Text Input Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 12.dp, bottom = 12.dp)
                    .then(
                        if (!isWordWrap) Modifier.horizontalScroll(horizontalScrollState) else Modifier
                    )
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = { if (!isReadOnly) onTextChange(it) },
                    readOnly = isReadOnly,
                    visualTransformation = visualTransformation,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = Color(0xFFCDD6F4),
                        lineHeight = 18.sp
                    ),
                    cursorBrush = SolidColor(Color(0xFFF5E0DC)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Bottom Editor Information Bar
        Surface(
            color = Color(0xFF11111B),
            contentColor = Color(0xFFA6ADC8)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(text = "Lines: $lineCount", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "Words: $wordCount", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "Chars: $charCount", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "UTF-8", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF89B4FA))
                    Text(
                        text = if (isReadOnly) "LOCKED" else "EDITABLE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isReadOnly) Color(0xFFF38BA8) else Color(0xFFA6E3A1)
                    )
                }
            }
        }
    }
}
