package com.codeverse.editor.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import java.util.regex.Pattern

object MarkdownSyntaxHighlighter {

    private val HeaderColor = Color(0xFFFF8A65)   // Coral Pink
    private val BoldColor = Color(0xFFFFD54F)     // Amber Gold
    private val CodeColor = Color(0xFF4DB6AC)     // Soft Cyan Teal
    private val LinkColor = Color(0xFF64B5F6)     // Soft Sky Blue
    private val QuoteColor = Color(0xFFB0BEC5)    // Silver Grey

    private val HEADER_PATTERN = Pattern.compile("(?m)^#{1,6}\\s.*$")
    private val BOLD_PATTERN = Pattern.compile("\\*\\*.*?\\*\\*|__.*?__")
    private val ITALIC_PATTERN = Pattern.compile("\\*.*?\\*|_.*?_")
    private val CODE_PATTERN = Pattern.compile("`.*?`|```[\\s\\S]*?```")
    private val LINK_PATTERN = Pattern.compile("\\[.*?\\]\\(.*?\\)")
    private val QUOTE_PATTERN = Pattern.compile("(?m)^>.*$")

    fun highlight(text: String): AnnotatedString {
        return buildAnnotatedString {
            append(text)

            if (text.isEmpty()) return@buildAnnotatedString

            // 1. Headers
            val headerMatcher = HEADER_PATTERN.matcher(text)
            while (headerMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = HeaderColor, fontWeight = FontWeight.Bold),
                    start = headerMatcher.start(),
                    end = headerMatcher.end()
                )
            }

            // 2. Bold
            val boldMatcher = BOLD_PATTERN.matcher(text)
            while (boldMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = BoldColor, fontWeight = FontWeight.Bold),
                    start = boldMatcher.start(),
                    end = boldMatcher.end()
                )
            }

            // 3. Italic
            val italicMatcher = ITALIC_PATTERN.matcher(text)
            while (italicMatcher.find()) {
                addStyle(
                    style = SpanStyle(fontStyle = FontStyle.Italic),
                    start = italicMatcher.start(),
                    end = italicMatcher.end()
                )
            }

            // 4. Code blocks / Inline code
            val codeMatcher = CODE_PATTERN.matcher(text)
            while (codeMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = CodeColor, fontWeight = FontWeight.Medium),
                    start = codeMatcher.start(),
                    end = codeMatcher.end()
                )
            }

            // 5. Links
            val linkMatcher = LINK_PATTERN.matcher(text)
            while (linkMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = LinkColor),
                    start = linkMatcher.start(),
                    end = linkMatcher.end()
                )
            }

            // 6. Blockquotes
            val quoteMatcher = QUOTE_PATTERN.matcher(text)
            while (quoteMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = QuoteColor, fontStyle = FontStyle.Italic),
                    start = quoteMatcher.start(),
                    end = quoteMatcher.end()
                )
            }
        }
    }
}
