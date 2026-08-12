// Member 3 Contribution: Myers Unified Diff & Delta Engine
package com.codeverse.editor.data

import com.github.difflib.DiffUtils
import com.github.difflib.patch.Patch
import com.github.difflib.UnifiedDiffUtils

enum class DiffType {
    ADDED,
    DELETED,
    UNCHANGED
}

data class DiffLine(
    val type: DiffType,
    val text: String,
    val oldLineNumber: Int? = null,
    val newLineNumber: Int? = null
)

object DeltaVersionEngine {

    /**
     * Generates a unified diff patch string comparing original text to revised text.
     */
    fun generatePatch(originalText: String, revisedText: String, fileName: String = "file.txt"): String {
        val originalLines = originalText.lines()
        val revisedLines = revisedText.lines()

        val patch: Patch<String> = DiffUtils.diff(originalLines, revisedLines)
        val unifiedDiff = UnifiedDiffUtils.generateUnifiedDiff(
            fileName,
            fileName,
            originalLines,
            patch,
            3 // context line count
        )

        return unifiedDiff.joinToString("\n")
    }

    /**
     * Applies a unified diff patch string onto original text and returns the reconstructed revised text.
     */
    fun applyPatch(originalText: String, patchString: String, fileName: String = "file.txt"): String {
        if (patchString.isEmpty()) return originalText
        val originalLines = originalText.lines()

        val patchLines = patchString.lines()
        return try {
            val parsedPatch = UnifiedDiffUtils.parseUnifiedDiff(patchLines)
            val patchedLines = DiffUtils.patch(originalLines, parsedPatch)
            patchedLines.joinToString("\n")
        } catch (e: Exception) {
            e.printStackTrace()
            originalText
        }
    }

    /**
     * Reconstructs the full content of targetVersionNumber by starting from the base version (v1)
     * and sequentially applying each stored delta patch up to targetVersionNumber.
     */
    fun reconstructVersion(
        versions: List<FileVersionEntity>,
        targetVersionNumber: Int
    ): String {
        val sortedVersions = versions.sortedBy { it.versionNumber }
        if (sortedVersions.isEmpty()) return ""

        val baseVersion = sortedVersions.firstOrNull { it.isBaseVersion } ?: sortedVersions.first()
        var currentContent = baseVersion.deltaPatch

        if (targetVersionNumber <= baseVersion.versionNumber) {
            return currentContent
        }

        for (v in sortedVersions) {
            if (v.versionNumber > baseVersion.versionNumber && v.versionNumber <= targetVersionNumber) {
                currentContent = applyPatch(currentContent, v.deltaPatch)
            }
        }

        return currentContent
    }

    /**
     * Computes line-by-line comparison data between two text strings for visual diff display.
     */
    fun computeDiffLines(oldText: String, newText: String): List<DiffLine> {
        val oldLines = oldText.lines()
        val newLines = newText.lines()
        val patch = DiffUtils.diff(oldLines, newLines)

        val result = mutableListOf<DiffLine>()
        var oldIdx = 0
        var newIdx = 0

        for (delta in patch.deltas) {
            val sourcePos = delta.source.position
            val targetPos = delta.target.position

            // Add unchanged lines before delta
            while (oldIdx < sourcePos && oldIdx < oldLines.size) {
                result.add(
                    DiffLine(
                        type = DiffType.UNCHANGED,
                        text = oldLines[oldIdx],
                        oldLineNumber = oldIdx + 1,
                        newLineNumber = newIdx + 1
                    )
                )
                oldIdx++
                newIdx++
            }

            // Deleted lines from source
            for (line in delta.source.lines) {
                result.add(
                    DiffLine(
                        type = DiffType.DELETED,
                        text = line,
                        oldLineNumber = oldIdx + 1,
                        newLineNumber = null
                    )
                )
                oldIdx++
            }

            // Added lines to target
            for (line in delta.target.lines) {
                result.add(
                    DiffLine(
                        type = DiffType.ADDED,
                        text = line,
                        oldLineNumber = null,
                        newLineNumber = newIdx + 1
                    )
                )
                newIdx++
            }
        }

        // Remaining unchanged lines
        while (oldIdx < oldLines.size) {
            result.add(
                DiffLine(
                    type = DiffType.UNCHANGED,
                    text = oldLines[oldIdx],
                    oldLineNumber = oldIdx + 1,
                    newLineNumber = newIdx + 1
                )
            )
            oldIdx++
            newIdx++
        }

        return result
    }
}
