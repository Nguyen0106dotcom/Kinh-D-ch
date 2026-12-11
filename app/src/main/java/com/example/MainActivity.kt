package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.KinhDichDatabase
import com.example.data.local.LocalKinhDichRepository
import com.example.model.UiState
import com.example.ui.screens.BaguaLearnScreen
import com.example.ui.screens.DivinationScreen
import com.example.ui.screens.HexagramDetailScreen
import com.example.ui.screens.HexagramsLibraryScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.theme.KinhDichTheme
import com.example.viewmodel.DivinationViewModel
import com.example.viewmodel.JournalViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KinhDichTheme {
                MainAppShell()
            }
        }
    }
}

private enum class AppDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DIVINATION("Gieo Quẻ", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_divination"),
    LIBRARY("64 Quẻ", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_library"),
    BAGUA("Bát Quái", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_bagua"),
    JOURNAL("Nhật Ký", Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks, "nav_journal")
}

private data class HexagramDetailTarget(
    val number: Int,
    val movingLineIndices: Set<Int> = emptySet()
)

@Composable
private fun MainAppShell() {
    val snackbarHostState = remember { SnackbarHostState() }

    val divinationViewModel: DivinationViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dao = KinhDichDatabase.getInstance(app).kinhDichDao()
                DivinationViewModel(LocalKinhDichRepository(dao))
            }
        }
    )

    val journalViewModel: JournalViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dao = KinhDichDatabase.getInstance(app).kinhDichDao()
                JournalViewModel(LocalKinhDichRepository(dao))
            }
        }
    )

    var activeTab by remember { mutableStateOf(AppDestination.DIVINATION) }
    var detailTarget by remember { mutableStateOf<HexagramDetailTarget?>(null) }

    val readingsState by journalViewModel.readingsState.collectAsStateWithLifecycle()
    val bookmarksState by journalViewModel.bookmarksState.collectAsStateWithLifecycle()
    val journalMessage by journalViewModel.actionMessage.collectAsStateWithLifecycle()

    LaunchedEffect(journalMessage) {
        val msg = journalMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        journalViewModel.clearActionMessage()
    }

    val currentBookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()

    val openDetail: (Int, Set<Int>) -> Unit = { number, moving ->
        detailTarget = HexagramDetailTarget(number, moving)
    }

    val activeDetail = detailTarget
    if (activeDetail != null) {
        val matchingBookmark = currentBookmarks.firstOrNull {
            it.hexagramNumber.toInt() == activeDetail.number
        }
        HexagramDetailScreen(
            hexagramNumber = activeDetail.number,
            bookmark = matchingBookmark,
            movingLineIndices = activeDetail.movingLineIndices,
            onToggleBookmark = {
                journalViewModel.toggleBookmark(activeDetail.number, currentBookmarks)
            },
            onSavePersonalNote = { note, _ ->
                journalViewModel.saveBookmarkNote(activeDetail.number, note)
            },
            onBack = { detailTarget = null }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isExpandedWidth) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        AppDestination.entries.forEach { dest ->
                            val selected = activeTab == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpandedWidth) {
                    NavigationRail {
                        AppDestination.entries.forEach { dest ->
                            val selected = activeTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        AppDestination.DIVINATION -> {
                            DivinationScreen(
                                viewModel = divinationViewModel,
                                onOpenHexagram = { number ->
                                    val moving = divinationViewModel.uiState.value.result?.movingLineIndices?.toSet()
                                        ?: emptySet()
                                    openDetail(number, moving)
                                }
                            )
                        }

                        AppDestination.LIBRARY -> {
                            HexagramsLibraryScreen(
                                bookmarks = currentBookmarks,
                                onToggleBookmark = { number ->
                                    journalViewModel.toggleBookmark(number, currentBookmarks)
                                },
                                onOpenHexagram = { number -> openDetail(number, emptySet()) }
                            )
                        }

                        AppDestination.BAGUA -> {
                            BaguaLearnScreen(
                                onOpenHexagram = { number -> openDetail(number, emptySet()) }
                            )
                        }

                        AppDestination.JOURNAL -> {
                            JournalScreen(
                                readingsState = readingsState,
                                bookmarksState = bookmarksState,
                                onOpenHexagram = openDetail,
                                onUpdateReading = journalViewModel::updateReading,
                                onDeleteReading = journalViewModel::deleteReading,
                                onRemoveBookmark = { hexNum ->
                                    journalViewModel.toggleBookmark(hexNum, currentBookmarks)
                                },
                                onGoToDivination = { activeTab = AppDestination.DIVINATION }
                            )
                        }
                    }
                }
            }
        }
    }
}
