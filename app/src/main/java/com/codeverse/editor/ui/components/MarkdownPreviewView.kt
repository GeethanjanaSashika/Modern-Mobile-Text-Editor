package com.codeverse.editor.ui.components

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun MarkdownPreviewView(
    markdownText: String,
    modifier: Modifier = Modifier
) {
    val htmlContent = convertMarkdownToHtml(markdownText)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF181825))
    ) {
        Surface(
            color = Color(0xFF1E1E2E),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Markdown Preview",
                style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFFC792EA)),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    setBackgroundColor(android.graphics.Color.parseColor("#181825"))
                }
            },
            update = { webView ->
                webView.loadDataWithBaseURL(
                    null,
                    htmlContent,
                    "text/html",
                    "UTF-8",
                    null
                )
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun convertMarkdownToHtml(markdown: String): String {
    // Simple fast HTML markdown parser with CSS styling
    var html = markdown
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")

    // Code blocks ``` ... ```
    html = html.replace(Regex("```([\\s\\S]*?)```")) { match ->
        "<pre><code>${match.groupValues[1]}</code></pre>"
    }

    // Inline code `...`
    html = html.replace(Regex("`([^`]+)`")) { match ->
        "<code>${match.groupValues[1]}</code>"
    }

    // Headers #, ##, ###
    html = html.replace(Regex("(?m)^# (.*)$"), "<h1>$1</h1>")
    html = html.replace(Regex("(?m)^## (.*)$"), "<h2>$1</h2>")
    html = html.replace(Regex("(?m)^### (.*)$"), "<h3>$1</h3>")

    // Bold **text**
    html = html.replace(Regex("\\*\\*(.*?)\\*\\*"), "<strong>$1</strong>")

    // Italic *text*
    html = html.replace(Regex("\\*(.*?)\\*"), "<em>$1</em>")

    // Blockquotes >
    html = html.replace(Regex("(?m)^> (.*)$"), "<blockquote>$1</blockquote>")

    // Paragraphs
    html = html.replace("\n\n", "</p><p>")
    html = "<p>$html</p>"

    return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                body {
                    background-color: #181825;
                    color: #CDD6F4;
                    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
                    padding: 16px;
                    line-height: 1.6;
                }
                h1, h2, h3 {
                    color: #89B4FA;
                    border-bottom: 1px solid #313244;
                    padding-bottom: 6px;
                }
                code {
                    background-color: #313244;
                    color: #A6E3A1;
                    padding: 2px 6px;
                    border-radius: 4px;
                    font-family: monospace;
                    font-size: 0.9em;
                }
                pre {
                    background-color: #1E1E2E;
                    padding: 12px;
                    border-radius: 8px;
                    overflow-x: auto;
                    border: 1px solid #45475A;
                }
                pre code {
                    background-color: transparent;
                    padding: 0;
                }
                blockquote {
                    border-left: 4px solid #F5E0DC;
                    margin: 0;
                    padding-left: 12px;
                    color: #BAC2DE;
                    font-style: italic;
                }
                strong { color: #F9E2AF; }
                em { color: #F5C2E7; }
            </style>
        </head>
        <body>
            $html
        </body>
        </html>
    """.trimIndent()
}
