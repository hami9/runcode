package com.runcode.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runcode.app.ui.MainViewModel
import com.runcode.app.ui.theme.AccentCyan
import com.runcode.app.ui.theme.DarkSurface
import com.runcode.app.ui.theme.TextSecondary

private enum class WorkspaceTab(val title: String) {
    FILES("Files"),
    CODE("Code"),
    TERMINAL("Terminal")
}

@Composable
fun WorkspaceScreen(viewModel: MainViewModel) {
    var tab by rememberSaveable { mutableStateOf(WorkspaceTab.CODE) }
    val tabState = rememberSaveableStateHolder()
    val project by viewModel.selectedProject.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab.ordinal, containerColor = DarkSurface) {
            WorkspaceTab.entries.forEach { destination ->
                Tab(
                    selected = tab == destination,
                    onClick = { tab = destination },
                    text = { Text(destination.title) },
                    selectedContentColor = AccentCyan,
                    unselectedContentColor = TextSecondary
                )
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            tabState.SaveableStateProvider(tab.name) {
                when (tab) {
                    WorkspaceTab.FILES -> {
                        val current = project
                        if (current == null) {
                            Text(
                                "Select a project in Projects to browse its files.",
                                color = TextSecondary,
                                modifier = Modifier.align(Alignment.Center).padding(16.dp)
                            )
                        } else {
                            val files by viewModel.projectFiles.collectAsState()
                            val activeTab by viewModel.activeTab.collectAsState()
                            LaunchedEffect(current.id) { viewModel.refreshProjectFiles(current.id) }
                            var isViewingFiles by remember(current.id) { mutableStateOf(true) }
                            DisposableEffect(current.id) {
                                isViewingFiles = true
                                onDispose { isViewingFiles = false }
                            }
                            FilePane(viewModel, current, files, activeTab) {
                                if (isViewingFiles && tab == WorkspaceTab.FILES) tab = WorkspaceTab.CODE
                            }
                        }
                    }
                    WorkspaceTab.CODE -> EditorScreen(viewModel)
                    WorkspaceTab.TERMINAL -> TerminalScreen(viewModel)
                }
            }
        }
    }
}
