package com.codeverse.editor.core

object KotlinFormatter {

    fun format(rawCode: String): String {
        if (rawCode.isBlank()) return rawCode

        val lines = rawCode.lines()
        val formattedLines = mutableListOf<String>()
        var indentLevel = 0
        val indentStep = "    " // 4 spaces

        for (line in lines) {
            var trimmed = line.trim()
            if (trimmed.isEmpty()) {
                formattedLines.add("")
                continue
            }

            // Adjust indent decrease if line starts with closing brace
            if (trimmed.startsWith("}") || trimmed.startsWith(")")) {
                indentLevel = (indentLevel - 1).coerceAtLeast(0)
            }

            // Add spaces after commas if missing
            trimmed = trimmed.replace(Regex(",([^\\s])"), ", $1")

            // Add spaces around assignment '=' if not part of operator
            trimmed = trimmed.replace(Regex("([^=<>!\\s])=([^=<>\\s])"), "$1 = $2")

            // Add spaces around arrows '->'
            trimmed = trimmed.replace(Regex("([^\\s])->([^\\s])"), "$1 -> $2")

            val currentIndent = indentStep.repeat(indentLevel)
            formattedLines.add(currentIndent + trimmed)

            // Adjust indent increase if line ends with opening brace or opening parenthesis
            val openBraces = trimmed.count { it == '{' }
            val closeBraces = trimmed.count { it == '}' }
            val diff = openBraces - closeBraces

            if (diff > 0 && !trimmed.startsWith("}")) {
                indentLevel += diff
            }
        }

        return formattedLines.joinToString("\n")
    }
}
