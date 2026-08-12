// Member 3 Contribution: Fault Tolerance & Periodic Crash Recovery Manager
package com.codeverse.editor.core

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import org.json.JSONObject

class CrashRecoveryManager(private val context: Context) {

    private var autoSaveJob: Job? = null
    private val cacheFile: File
        get() = File(context.filesDir, "crash_recovery_buffer.json")

    /**
     * Starts background auto-save loop running every 10 seconds.
     */
    fun startAutoSave(
        scope: CoroutineScope,
        activeBufferProvider: () -> Pair<String, String> // Returns Pair(fileUri, textContent)
    ) {
        stopAutoSave()
        autoSaveJob = scope.launch {
            while (isActive) {
                delay(10_000L) // 10 seconds interval
                val (fileUri, content) = activeBufferProvider()
                if (fileUri.isNotEmpty() && content.isNotEmpty()) {
                    saveCrashRecoveryBuffer(fileUri, content)
                }
            }
        }
    }

    fun stopAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = null
    }

    fun saveCrashRecoveryBuffer(fileUri: String, content: String) {
        try {
            val json = JSONObject().apply {
                put("fileUri", fileUri)
                put("content", content)
                put("timestamp", System.currentTimeMillis())
            }
            cacheFile.writeText(json.toString(), Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun hasRecoveryCache(): Boolean {
        if (!cacheFile.exists()) return false
        return try {
            val content = cacheFile.readText(Charsets.UTF_8)
            content.isNotBlank() && JSONObject(content).has("content")
        } catch (e: Exception) {
            false
        }
    }

    fun getRecoveryData(): Pair<String, String>? {
        if (!hasRecoveryCache()) return null
        return try {
            val json = JSONObject(cacheFile.readText(Charsets.UTF_8))
            val uri = json.optString("fileUri", "Untitled.kt")
            val content = json.optString("content", "")
            Pair(uri, content)
        } catch (e: Exception) {
            null
        }
    }

    fun clearRecoveryCache() {
        try {
            if (cacheFile.exists()) {
                cacheFile.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
