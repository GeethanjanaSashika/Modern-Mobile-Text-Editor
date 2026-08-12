package com.codeverse.editor.ui

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.codeverse.editor.core.CrashRecoveryManager
import com.codeverse.editor.core.KotlinFormatter
import com.codeverse.editor.core.UndoRedoManager
import com.codeverse.editor.data.AppDatabase
import com.codeverse.editor.data.DeltaVersionEngine
import com.codeverse.editor.data.DiffLine
import com.codeverse.editor.data.FileVersionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val versionDao = db.versionDao()
    private val crashRecoveryManager = CrashRecoveryManager(application)
    private val undoRedoManager = UndoRedoManager()

    // Editor Core State
    private val _textContent = MutableStateFlow(DEFAULT_KOTLIN_CODE)
    val textContent: StateFlow<String> = _textContent.asStateFlow()

    private val _cursorPosition = MutableStateFlow(0)
    val cursorPosition: StateFlow<Int> = _cursorPosition.asStateFlow()

    private val _activeFileName = MutableStateFlow("Main.kt")
    val activeFileName: StateFlow<String> = _activeFileName.asStateFlow()

    private val _activeFileUri = MutableStateFlow("")
    val activeFileUri: StateFlow<String> = _activeFileUri.asStateFlow()

    // Options State
    private val _isReadOnly = MutableStateFlow(false)
    val isReadOnly: StateFlow<Boolean> = _isReadOnly.asStateFlow()

    private val _isWordWrap = MutableStateFlow(true)
    val isWordWrap: StateFlow<Boolean> = _isWordWrap.asStateFlow()

    private val _isMarkdownPreviewVisible = MutableStateFlow(false)
    val isMarkdownPreviewVisible: StateFlow<Boolean> = _isMarkdownPreviewVisible.asStateFlow()

    // Search & Replace State
    private val _isSearchReplaceVisible = MutableStateFlow(false)
    val isSearchReplaceVisible: StateFlow<Boolean> = _isSearchReplaceVisible.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _replaceQuery = MutableStateFlow("")
    val replaceQuery: StateFlow<String> = _replaceQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Int>>(emptyList())
    val searchResults: StateFlow<List<Int>> = _searchResults.asStateFlow()

    private val _activeMatchIndex = MutableStateFlow(-1)
    val activeMatchIndex: StateFlow<Int> = _activeMatchIndex.asStateFlow()

    // Recent Files List
    private val _recentFiles = MutableStateFlow<List<String>>(emptyList())
    val recentFiles: StateFlow<List<String>> = _recentFiles.asStateFlow()

    // Version History
    private val _versionHistory = MutableStateFlow<List<FileVersionEntity>>(emptyList())
    val versionHistory: StateFlow<List<FileVersionEntity>> = _versionHistory.asStateFlow()

    // Dialogs & Sheets State
    private val _showCommitDialog = MutableStateFlow(false)
    val showCommitDialog: StateFlow<Boolean> = _showCommitDialog.asStateFlow()

    private val _showDiffDialog = MutableStateFlow(false)
    val showDiffDialog: StateFlow<Boolean> = _showDiffDialog.asStateFlow()

    private val _selectedDiffVersion = MutableStateFlow<FileVersionEntity?>(null)
    val selectedDiffVersion: StateFlow<FileVersionEntity?> = _selectedDiffVersion.asStateFlow()

    private val _selectedDiffLines = MutableStateFlow<List<DiffLine>>(emptyList())
    val selectedDiffLines: StateFlow<List<DiffLine>> = _selectedDiffLines.asStateFlow()

    // Crash Recovery Banner State
    private val _showCrashRecoveryBanner = MutableStateFlow(false)
    val showCrashRecoveryBanner: StateFlow<Boolean> = _showCrashRecoveryBanner.asStateFlow()

    private var recoveryUri = ""
    private var recoveryContent = ""

    // UI Events
    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    init {
        // Initialize file URI to local app sandbox file
        val defaultFile = File(getApplication<Application>().filesDir, "Main.kt")
        if (!defaultFile.exists()) {
            defaultFile.writeText(DEFAULT_KOTLIN_CODE, Charsets.UTF_8)
        }
        _activeFileUri.value = defaultFile.absolutePath
        _recentFiles.value = listOf(defaultFile.absolutePath)

        // Initialize Undo Redo Manager
        undoRedoManager.clear(DEFAULT_KOTLIN_CODE, 0)

        // Check Crash Recovery Cache on App Launch
        checkCrashRecovery()

        // Start Periodic Auto-Save Timer (Every 10s)
        crashRecoveryManager.startAutoSave(viewModelScope) {
            Pair(_activeFileUri.value, _textContent.value)
        }

        // Load Version History for default file
        loadVersionHistory(_activeFileUri.value)
    }

    fun onTextChange(newText: String, cursor: Int = newText.length) {
        if (_isReadOnly.value) {
            emitToast("File is locked in Read-Only mode!")
            return
        }
        _textContent.value = newText
        _cursorPosition.value = cursor
        undoRedoManager.pushState(newText, cursor)

        if (_searchQuery.value.isNotEmpty()) {
            performSearch(_searchQuery.value)
        }
    }

    fun canUndo(): Boolean = undoRedoManager.canUndo()
    fun canRedo(): Boolean = undoRedoManager.canRedo()

    fun undo() {
        if (_isReadOnly.value) return
        val snapshot = undoRedoManager.undo()
        if (snapshot != null) {
            _textContent.value = snapshot.text
            _cursorPosition.value = snapshot.cursorPosition
        }
    }

    fun redo() {
        if (_isReadOnly.value) return
        val snapshot = undoRedoManager.redo()
        if (snapshot != null) {
            _textContent.value = snapshot.text
            _cursorPosition.value = snapshot.cursorPosition
        }
    }

    fun toggleReadOnly() {
        _isReadOnly.value = !_isReadOnly.value
        emitToast(if (_isReadOnly.value) "Read-Only mode activated" else "Edit mode activated")
    }

    fun toggleWordWrap() {
        _isWordWrap.value = !_isWordWrap.value
    }

    fun toggleMarkdownPreview() {
        _isMarkdownPreviewVisible.value = !_isMarkdownPreviewVisible.value
    }

    fun toggleSearchReplace() {
        _isSearchReplaceVisible.value = !_isSearchReplaceVisible.value
        if (!_isSearchReplaceVisible.value) {
            _searchQuery.value = ""
            _searchResults.value = emptyList()
            _activeMatchIndex.value = -1
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        performSearch(query)
    }

    fun onReplaceQueryChange(query: String) {
        _replaceQuery.value = query
    }

    private fun performSearch(query: String) {
        if (query.isEmpty()) {
            _searchResults.value = emptyList()
            _activeMatchIndex.value = -1
            return
        }
        val text = _textContent.value
        val matches = mutableListOf<Int>()
        var index = text.indexOf(query, ignoreCase = true)
        while (index >= 0) {
            matches.add(index)
            index = text.indexOf(query, index + 1, ignoreCase = true)
        }
        _searchResults.value = matches
        _activeMatchIndex.value = if (matches.isNotEmpty()) 0 else -1
    }

    fun findNextMatch() {
        val matches = _searchResults.value
        if (matches.isEmpty()) return
        val next = (_activeMatchIndex.value + 1) % matches.size
        _activeMatchIndex.value = next
        _cursorPosition.value = matches[next]
    }

    fun findPrevMatch() {
        val matches = _searchResults.value
        if (matches.isEmpty()) return
        val prev = if (_activeMatchIndex.value - 1 < 0) matches.size - 1 else _activeMatchIndex.value - 1
        _activeMatchIndex.value = prev
        _cursorPosition.value = matches[prev]
    }

    fun replaceCurrent() {
        if (_isReadOnly.value) return
        val matches = _searchResults.value
        val currentIndex = _activeMatchIndex.value
        if (matches.isEmpty() || currentIndex < 0 || currentIndex >= matches.size) return

        val matchStart = matches[currentIndex]
        val searchLen = _searchQuery.value.length
        val currentText = _textContent.value

        val newText = currentText.substring(0, matchStart) + _replaceQuery.value + currentText.substring(matchStart + searchLen)
        onTextChange(newText, matchStart + _replaceQuery.value.length)
        emitToast("Replaced 1 occurrence")
    }

    fun replaceAll() {
        if (_isReadOnly.value) return
        val query = _searchQuery.value
        if (query.isEmpty()) return

        val currentText = _textContent.value
        val count = _searchResults.value.size
        val newText = currentText.replace(query, _replaceQuery.value, ignoreCase = true)
        onTextChange(newText)
        emitToast("Replaced $count occurrences")
    }

    fun saveFile() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val file = File(_activeFileUri.value)
                file.writeText(_textContent.value, Charsets.UTF_8)
                crashRecoveryManager.clearRecoveryCache()
                emitToast("File saved successfully (${_activeFileName.value})")
            } catch (e: Exception) {
                emitToast("Error saving file: ${e.localizedMessage}")
            }
        }
    }

    fun saveFileAs(newFileName: String, encoding: String = "UTF-8") {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val file = File(getApplication<Application>().filesDir, newFileName)
                val charset = if (encoding.contains("16")) Charsets.UTF_16 else Charsets.UTF_8
                file.writeText(_textContent.value, charset)

                _activeFileUri.value = file.absolutePath
                _activeFileName.value = file.name
                addToRecentFiles(file.absolutePath)
                loadVersionHistory(file.absolutePath)
                emitToast("Saved as ${file.name} [$encoding]")
            } catch (e: Exception) {
                emitToast("Error saving file: ${e.localizedMessage}")
            }
        }
    }

    fun createNewFile(fileName: String, templateContent: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            val file = File(getApplication<Application>().filesDir, fileName)
            file.writeText(templateContent, Charsets.UTF_8)

            withContext(Dispatchers.Main) {
                _activeFileUri.value = file.absolutePath
                _activeFileName.value = file.name
                _textContent.value = templateContent
                _isReadOnly.value = false
                undoRedoManager.clear(templateContent, 0)
                addToRecentFiles(file.absolutePath)
                loadVersionHistory(file.absolutePath)
                if (fileName.endsWith(".md")) {
                    _isMarkdownPreviewVisible.value = true
                }
                emitToast("Created new file ${file.name}")
            }
        }
    }

    fun openFile(filePath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val file = File(filePath)
                if (file.exists()) {
                    val content = file.readText(Charsets.UTF_8)
                    withContext(Dispatchers.Main) {
                        _activeFileUri.value = file.absolutePath
                        _activeFileName.value = file.name
                        _textContent.value = content
                        _isReadOnly.value = false
                        undoRedoManager.clear(content, 0)
                        addToRecentFiles(file.absolutePath)
                        loadVersionHistory(file.absolutePath)
                        _isMarkdownPreviewVisible.value = file.name.endsWith(".md")
                        emitToast("Opened ${file.name}")
                    }
                }
            } catch (e: Exception) {
                emitToast("Error opening file: ${e.localizedMessage}")
            }
        }
    }

    fun formatCode() {
        if (_isReadOnly.value) return
        val formatted = KotlinFormatter.format(_textContent.value)
        onTextChange(formatted)
        emitToast("Kotlin code formatted")
    }

    // --- Version Control Logic ---
    fun openCommitDialog() {
        _showCommitDialog.value = true
    }

    fun closeCommitDialog() {
        _showCommitDialog.value = false
    }

    fun commitNewVersion(commitMessage: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val uri = _activeFileUri.value
            val currentText = _textContent.value
            val versions = versionDao.getVersionsListForFile(uri)

            val nextVersionNum = (versions.maxOfOrNull { it.versionNumber } ?: 0) + 1
            val isBase = versions.isEmpty()

            val deltaPatch = if (isBase) {
                currentText // Base version stores full initial text snapshot
            } else {
                val reconstructedPrevious = DeltaVersionEngine.reconstructVersion(versions, nextVersionNum - 1)
                DeltaVersionEngine.generatePatch(reconstructedPrevious, currentText, _activeFileName.value)
            }

            val entity = FileVersionEntity(
                fileUri = uri,
                versionNumber = nextVersionNum,
                versionName = "v$nextVersionNum.0",
                commitMessage = commitMessage.ifBlank { "Version $nextVersionNum snapshot" },
                deltaPatch = deltaPatch,
                isBaseVersion = isBase
            )

            versionDao.insertVersion(entity)
            saveFile()

            withContext(Dispatchers.Main) {
                _showCommitDialog.value = false
                loadVersionHistory(uri)
                emitToast("Created Version v$nextVersionNum snapshot!")
            }
        }
    }

    fun inspectDiff(version: FileVersionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val versions = versionDao.getVersionsListForFile(_activeFileUri.value)
            val snapshotText = DeltaVersionEngine.reconstructVersion(versions, version.versionNumber)
            val diffLines = DeltaVersionEngine.computeDiffLines(snapshotText, _textContent.value)

            withContext(Dispatchers.Main) {
                _selectedDiffVersion.value = version
                _selectedDiffLines.value = diffLines
                _showDiffDialog.value = true
            }
        }
    }

    fun closeDiffDialog() {
        _showDiffDialog.value = false
        _selectedDiffVersion.value = null
        _selectedDiffLines.value = emptyList()
    }

    fun rollbackToVersion(version: FileVersionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val versions = versionDao.getVersionsListForFile(_activeFileUri.value)
            val restoredText = DeltaVersionEngine.reconstructVersion(versions, version.versionNumber)

            withContext(Dispatchers.Main) {
                onTextChange(restoredText)
                _showDiffDialog.value = false
                emitToast("Rolled back to Version v${version.versionNumber} (${version.commitMessage})")
            }
        }
    }

    private fun loadVersionHistory(uri: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val history = versionDao.getVersionsListForFile(uri)
            _versionHistory.value = history
        }
    }

    private fun addToRecentFiles(filePath: String) {
        val current = _recentFiles.value.toMutableList()
        current.remove(filePath)
        current.add(0, filePath)
        _recentFiles.value = current
    }

    // --- Crash Recovery Logic ---
    private fun checkCrashRecovery() {
        if (crashRecoveryManager.hasRecoveryCache()) {
            val recoveryData = crashRecoveryManager.getRecoveryData()
            if (recoveryData != null) {
                recoveryUri = recoveryData.first
                recoveryContent = recoveryData.second
                _showCrashRecoveryBanner.value = true
            }
        }
    }

    fun restoreCrashRecoveryData() {
        _textContent.value = recoveryContent
        _activeFileUri.value = recoveryUri
        _activeFileName.value = File(recoveryUri).name
        undoRedoManager.clear(recoveryContent, 0)
        _showCrashRecoveryBanner.value = false
        crashRecoveryManager.clearRecoveryCache()
        emitToast("Restored unsaved draft from crash recovery!")
    }

    fun dismissCrashRecoveryData() {
        _showCrashRecoveryBanner.value = false
        crashRecoveryManager.clearRecoveryCache()
    }

    private fun emitToast(msg: String) {
        viewModelScope.launch {
            _toastEvent.emit(msg)
        }
    }

    companion object {
        private const val DEFAULT_KOTLIN_CODE = """package com.codeverse.demo

import kotlinx.coroutines.*

/**
 * Modern Mobile Text Editor with Incremental Version Control
 * Course: IS2205 Mobile Application Design and Development
 */
@OptIn(ExperimentalCoroutinesApi::class)
class VersionController(val repoName: String) {

    private val versions = mutableListOf<String>()

    fun commit(message: String) {
        val timestamp = System.currentTimeMillis()
        println("Saving snapshot: [${'$'}message] at ${'$'}timestamp")
        versions.add(message)
    }

    fun rollbackTo(index: Int): String {
        require(index in versions.indices) { "Invalid version index" }
        return versions[index]
    }
}

fun main() {
    val editor = VersionController("KotlinStudio")
    editor.commit("Initial Kotlin text editor setup")
    editor.commit("Added dynamic syntax highlighting & diff engine")
    println("Active Repository: ${'$'}{editor.repoName}")
}
"""
    }
}
