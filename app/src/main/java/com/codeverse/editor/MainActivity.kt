package com.codeverse.editor

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeverse.editor.ui.EditorViewModel
import com.codeverse.editor.ui.components.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: EditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CodeVerseTheme {
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                val textContent by viewModel.textContent.collectAsStateWithLifecycle()
                val activeFileName by viewModel.activeFileName.collectAsStateWithLifecycle()
                val activeFileUri by viewModel.activeFileUri.collectAsStateWithLifecycle()
                val isReadOnly by viewModel.isReadOnly.collectAsStateWithLifecycle()
                val isWordWrap by viewModel.isWordWrap.collectAsStateWithLifecycle()
                val isMarkdownPreviewVisible by viewModel.isMarkdownPreviewVisible.collectAsStateWithLifecycle()
                val isSearchReplaceVisible by viewModel.isSearchReplaceVisible.collectAsStateWithLifecycle()

                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                val replaceQuery by viewModel.replaceQuery.collectAsStateWithLifecycle()
                val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
                val activeMatchIndex by viewModel.activeMatchIndex.collectAsStateWithLifecycle()

                val recentFiles by viewModel.recentFiles.collectAsStateWithLifecycle()
                val versionHistory by viewModel.versionHistory.collectAsStateWithLifecycle()

                val showCommitDialog by viewModel.showCommitDialog.collectAsStateWithLifecycle()
                val showDiffDialog by viewModel.showDiffDialog.collectAsStateWithLifecycle()
                val selectedDiffVersion by viewModel.selectedDiffVersion.collectAsStateWithLifecycle()
                val selectedDiffLines by viewModel.selectedDiffLines.collectAsStateWithLifecycle()

                val showCrashRecoveryBanner by viewModel.showCrashRecoveryBanner.collectAsStateWithLifecycle()

                var showVersionHistorySheet by remember { mutableStateOf(false) }
                var showSaveAsDialog by remember { mutableStateOf(false) }
                var saveAsNameInput by remember { mutableStateOf("NewDocument.kt") }

                // Listen to ViewModel toasts
                LaunchedEffect(Unit) {
                    viewModel.toastEvent.collect { msg ->
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        RecentFilesDrawer(
                            activeFileUri = activeFileUri,
                            recentFiles = recentFiles,
                            onOpenFile = { path -> viewModel.openFile(path) },
                            onCreateNewFile = { name, content -> viewModel.createNewFile(name, content) },
                            onCloseDrawer = { scope.launch { drawerState.close() } }
                        )
                    }
                ) {
                    Scaffold(
                        topBar = {
                            TopEditorAppBar(
                                fileName = activeFileName,
                                isReadOnly = isReadOnly,
                                isWordWrap = isWordWrap,
                                isMarkdownPreviewVisible = isMarkdownPreviewVisible,
                                canUndo = viewModel.canUndo(),
                                canRedo = viewModel.canRedo(),
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onToggleReadOnly = { viewModel.toggleReadOnly() },
                                onToggleWordWrap = { viewModel.toggleWordWrap() },
                                onToggleMarkdownPreview = { viewModel.toggleMarkdownPreview() },
                                onToggleSearchReplace = { viewModel.toggleSearchReplace() },
                                onUndo = { viewModel.undo() },
                                onRedo = { viewModel.redo() },
                                onSaveFile = { viewModel.saveFile() },
                                onSaveAs = { showSaveAsDialog = true },
                                onFormatCode = { viewModel.formatCode() },
                                onOpenCommitDialog = { viewModel.openCommitDialog() },
                                onOpenVersionHistory = { showVersionHistorySheet = true }
                            )
                        }
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .background(Color(0xFF181825))
                        ) {
                            // Crash Recovery Banner
                            AnimatedVisibility(visible = showCrashRecoveryBanner) {
                                Surface(
                                    color = Color(0xFFF38BA8),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = "Unsaved draft recovered after app crash/interruption!",
                                                color = Color.Black,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = { viewModel.restoreCrashRecoveryData() },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text("Restore Draft", fontSize = 10.sp, color = Color.White)
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            TextButton(
                                                onClick = { viewModel.dismissCrashRecoveryData() },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text("Discard", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            // Search & Replace Header Bar
                            AnimatedVisibility(visible = isSearchReplaceVisible) {
                                SearchReplaceBar(
                                    searchQuery = searchQuery,
                                    replaceQuery = replaceQuery,
                                    matchCount = searchResults.size,
                                    activeMatchIndex = activeMatchIndex,
                                    onSearchChange = { viewModel.onSearchQueryChange(it) },
                                    onReplaceChange = { viewModel.onReplaceQueryChange(it) },
                                    onNextMatch = { viewModel.findNextMatch() },
                                    onPrevMatch = { viewModel.findPrevMatch() },
                                    onReplaceCurrent = { viewModel.replaceCurrent() },
                                    onReplaceAll = { viewModel.replaceAll() },
                                    onClose = { viewModel.toggleSearchReplace() }
                                )
                            }

                            // Editor & Preview Main Layout
                            Row(modifier = Modifier.fillMaxSize()) {
                                // Code Editor
                                CodeEditorView(
                                    text = textContent,
                                    fileName = activeFileName,
                                    isReadOnly = isReadOnly,
                                    isWordWrap = isWordWrap,
                                    onTextChange = { viewModel.onTextChange(it) },
                                    modifier = Modifier.weight(1f)
                                )

                                // Toggleable Markdown Preview Panel
                                if (isMarkdownPreviewVisible) {
                                    HorizontalDivider(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(1.dp),
                                        color = Color(0xFF313244)
                                    )

                                    MarkdownPreviewView(
                                        markdownText = textContent,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Dialogs & Sheets
                        if (showCommitDialog) {
                            CommitDialog(
                                fileName = activeFileName,
                                onDismiss = { viewModel.closeCommitDialog() },
                                onCommit = { msg -> viewModel.commitNewVersion(msg) }
                            )
                        }

                        if (showVersionHistorySheet) {
                            VersionControlSheet(
                                fileName = activeFileName,
                                versions = versionHistory,
                                onDismiss = { showVersionHistorySheet = false },
                                onInspectDiff = { v -> viewModel.inspectDiff(v) },
                                onRollback = { v ->
                                    viewModel.rollbackToVersion(v)
                                    showVersionHistorySheet = false
                                }
                            )
                        }

                        val currentDiffVersion = selectedDiffVersion
                        if (showDiffDialog && currentDiffVersion != null) {
                            DiffViewerDialog(
                                version = currentDiffVersion,
                                diffLines = selectedDiffLines,
                                onDismiss = { viewModel.closeDiffDialog() },
                                onRollback = { v -> viewModel.rollbackToVersion(v) }
                            )
                        }

                        if (showSaveAsDialog) {
                            AlertDialog(
                                onDismissRequest = { showSaveAsDialog = false },
                                containerColor = Color(0xFF1E1E2E),
                                title = { Text("Save File As", color = Color.White) },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Specify file name (UTF-8 encoding):", color = Color(0xFFCDD6F4))
                                        OutlinedTextField(
                                            value = saveAsNameInput,
                                            onValueChange = { saveAsNameInput = it },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedBorderColor = Color(0xFF89B4FA)
                                            )
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            if (saveAsNameInput.isNotBlank()) {
                                                viewModel.saveFileAs(saveAsNameInput)
                                                showSaveAsDialog = false
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF89B4FA))
                                    ) {
                                        Text("Save As UTF-8")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showSaveAsDialog = false }) {
                                        Text("Cancel", color = Color(0xFFF38BA8))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CodeVerseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF89B4FA),
            secondary = Color(0xFFC792EA),
            background = Color(0xFF181825),
            surface = Color(0xFF1E1E2E),
            onPrimary = Color.Black,
            onSecondary = Color.Black,
            onBackground = Color(0xFFCDD6F4),
            onSurface = Color(0xFFCDD6F4)
        ),
        content = content
    )
}
