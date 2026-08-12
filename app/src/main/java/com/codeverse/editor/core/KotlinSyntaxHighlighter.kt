package com.codeverse.editor.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import java.util.regex.Pattern

object KotlinSyntaxHighlighter {

    private val KEYWORDS = setOf(
        "as", "as?", "break", "class", "continue", "do", "else", "false", "for",
        "fun", "if", "in", "!in", "is", "!is", "null", "object", "package", "return",
        "super", "this", "throw", "true", "try", "typealias", "val", "var", "when",
        "while", "by", "catch", "constructor", "delegate", "dynamic", "field",
        "file", "finally", "get", "import", "init", "param", "property", "receiver",
        "set", "setparam", "where", "actual", "abstract", "annotation", "companion",
        "const", "crossinline", "data", "enum", "expect", "external", "final",
        "infix", "inline", "inner", "internal", "lateinit", "noinline", "open",
        "operator", "out", "override", "private", "protected", "public", "reified",
        "sealed", "suspend", "tailrec", "vararg"
    )

    // Palette for Dark Theme Code Editor
    private val KeywordColor = Color(0xFFC792EA)   // Soft Violet
    private val StringColor = Color(0xFFC3E88D)    // Soft Lime Green
    private val CommentColor = Color(0xFF676E95)   // Muted Blue Grey
    private val AnnotationColor = Color(0xFFFFCB6B)// Gold Yellow
    private val NumberColor = Color(0xFFF78C6C)    // Soft Orange
    private val TypeColor = Color(0xFF82AAFF)      // Sky Blue

    private val KEYWORD_PATTERN = Pattern.compile("\\b(" + KEYWORDS.joinToString("|") + ")\\b")
    private val ANNOTATION_PATTERN = Pattern.compile("@[A-Za-z0-9_]+")
    private val STRING_PATTERN = Pattern.compile("\"\"\"[\\s\\S]*?\"\"\"|\"[^\n\"\\\\]*(?:\\\\.[^\n\"\\\\]*)*\"")
    private val COMMENT_PATTERN = Pattern.compile("//.*|/\\*[\\s\\S]*?\\*/")
    private val NUMBER_PATTERN = Pattern.compile("\\b\\d+(\\.\\d+)?[fFlL]?\\b")
    private val TYPE_PATTERN = Pattern.compile("\\b[A-Z][A-Za-z0-9_]*\\b")

    fun highlight(text: String): AnnotatedString {
        return buildAnnotatedString {
            append(text)

            if (text.isEmpty()) return@buildAnnotatedString

            // 1. Highlight Types (Capitalized identifiers)
            val typeMatcher = TYPE_PATTERN.matcher(text)
            while (typeMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = TypeColor, fontWeight = FontWeight.Bold),
                    start = typeMatcher.start(),
                    end = typeMatcher.end()
                )
            }

            // 2. Highlight Keywords
            val keywordMatcher = KEYWORD_PATTERN.matcher(text)
            while (keywordMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = KeywordColor, fontWeight = FontWeight.Bold),
                    start = keywordMatcher.start(),
                    end = keywordMatcher.end()
                )
            }

            // 3. Highlight Annotations
            val annotationMatcher = ANNOTATION_PATTERN.matcher(text)
            while (annotationMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = AnnotationColor, fontWeight = FontWeight.SemiBold),
                    start = annotationMatcher.start(),
                    end = annotationMatcher.end()
                )
            }

            // 4. Highlight Numbers
            val numberMatcher = NUMBER_PATTERN.matcher(text)
            while (numberMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = NumberColor),
                    start = numberMatcher.start(),
                    end = numberMatcher.end()
                )
            }

            // 5. Highlight Strings (Overrides keywords/types inside strings)
            val stringMatcher = STRING_PATTERN.matcher(text)
            while (stringMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = StringColor),
                    start = stringMatcher.start(),
                    end = stringMatcher.end()
                )
            }

            // 6. Highlight Comments (Highest priority override)
            val commentMatcher = COMMENT_PATTERN.matcher(text)
            while (commentMatcher.find()) {
                addStyle(
                    style = SpanStyle(color = CommentColor, fontStyle = FontStyle.Italic),
                    start = commentMatcher.start(),
                    end = commentMatcher.end()
                )
            }
        }
    }
}
