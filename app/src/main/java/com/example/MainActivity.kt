package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.VanilVazheViewModel
import com.example.ui.components.ChubbyCritterOverlay
import com.example.ui.components.VanillaBackdrop
import com.example.ui.screens.ExportPdfScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeitnerScreen
import com.example.ui.screens.VanillaWorldScreen
import com.example.ui.screens.WordDetailScreen
import com.example.ui.screens.WordsScreen
import com.example.ui.theme.BlushMist
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDeep
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.VanilVazheTheme
import com.example.ui.theme.WarmCocoa

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VanilVazheTheme {
                VanilVazheApp()
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItem(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavItem(AppTab.WORDS, R.string.nav_words, Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    NavItem(AppTab.LEITNER, R.string.nav_leitner, Icons.Rounded.Style, Icons.Outlined.Style),
    NavItem(AppTab.WORLD, R.string.nav_world, Icons.Rounded.Pets, Icons.Outlined.Pets),
    NavItem(AppTab.EXPORT, R.string.nav_export, Icons.Rounded.PictureAsPdf, Icons.Outlined.PictureAsPdf)
)

@Composable
fun VanilVazheApp(vm: VanilVazheViewModel = viewModel()) {
    val isSeeding by vm.isSeeding.collectAsStateWithLifecycle()
    val seedError by vm.seedError.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val activeWord by vm.activeWord.collectAsStateWithLifecycle()
    val stats by vm.dashboardStats.collectAsStateWithLifecycle()
    val levelStats by vm.levelStats.collectAsStateWithLifecycle()
    val boxStats by vm.leitnerBoxStats.collectAsStateWithLifecycle()
    val filteredWords by vm.filteredWords.collectAsStateWithLifecycle()
    val wordOfTheDay by vm.wordOfTheDay.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()
    val selectionMode by vm.selectionMode.collectAsStateWithLifecycle()
    val selectedIds by vm.selectedIds.collectAsStateWithLifecycle()
    val reviewSession by vm.reviewSession.collectAsStateWithLifecycle()
    val exportState by vm.exportState.collectAsStateWithLifecycle()
    val worldState by vm.worldState.collectAsStateWithLifecycle()
    val lastRewardEvent by vm.lastRewardEvent.collectAsStateWithLifecycle()
    val miniGameSession by vm.miniGameSession.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    // Back from secondary tabs returns to HOME
    BackHandler(enabled = activeWord == null && !reviewSession.isActive && activeTab != AppTab.HOME) {
        vm.selectTab(AppTab.HOME)
    }

    VanillaBackdrop {
        if (isSeeding || seedError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(BlushMist),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = DustyRose,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                    Text(
                        text = "وانیل‌واژه",
                        style = MaterialTheme.typography.headlineLarge,
                        color = WarmCocoa
                    )
                    if (seedError != null) {
                        Text(
                            text = seedError.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(
                            onClick = vm::retrySeed,
                            colors = ButtonDefaults.buttonColors(containerColor = DustyRose),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("تلاش دوباره")
                        }
                    } else {
                        Text(
                            text = "در حال آماده‌سازی بانک لغات آفلاین...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TaupeMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        CircularProgressIndicator(
                            color = DustyRose,
                            trackColor = BlushMist,
                            strokeWidth = 3.dp
                        )
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 840.dp
                val showChrome = activeWord == null && !reviewSession.isActive

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                shape = RoundedCornerShape(16.dp),
                                containerColor = WarmCocoa,
                                contentColor = PorcelainWhite
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail && showChrome) {
                            Surface(
                                color = PorcelainWhite.copy(alpha = 0.96f),
                                tonalElevation = 0.dp,
                                shadowElevation = 8.dp
                            ) {
                                NavigationBar(
                                    containerColor = Color.Transparent,
                                    tonalElevation = 0.dp
                                ) {
                                    navItems.forEach { item ->
                                        val selected = activeTab == item.tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { vm.selectTab(item.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = stringResource(item.labelRes)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(item.labelRes),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = DustyRoseDeep,
                                                selectedTextColor = DustyRoseDeep,
                                                indicatorColor = BlushMist,
                                                unselectedIconColor = TaupeMuted,
                                                unselectedTextColor = TaupeMuted
                                            ),
                                            modifier = Modifier.testTag("nav_${item.tab.route}")
                                        )
                                    }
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
                        if (useRail && showChrome) {
                            NavigationRail(
                                containerColor = PorcelainWhite.copy(alpha = 0.92f),
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                navItems.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(item.labelRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = DustyRoseDeep,
                                            selectedTextColor = DustyRoseDeep,
                                            indicatorColor = BlushMist,
                                            unselectedIconColor = TaupeMuted,
                                            unselectedTextColor = TaupeMuted
                                        )
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            val currentDetail = activeWord
                            if (currentDetail != null) {
                                WordDetailScreen(
                                    word = currentDetail,
                                    onBack = vm::closeWordDetail,
                                    onBookmarkToggle = { vm.toggleBookmark(currentDetail) },
                                    onSpeak = { vm.speakWord(currentDetail.word) },
                                    onAddToLeitner = { vm.addWordToLeitner(currentDetail.id) },
                                    onRemoveFromLeitner = { vm.removeFromLeitner(currentDetail.id) },
                                    onExportPdf = {
                                        vm.closeWordDetail()
                                        vm.generateShareablePdf(singleWord = currentDetail)
                                    }
                                )
                            } else {
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "main_tab_transition"
                                ) { tab ->
                                    when (tab) {
                                        AppTab.HOME -> HomeScreen(
                                            stats = stats,
                                            levelStats = levelStats,
                                            wordOfTheDay = wordOfTheDay,
                                            worldState = worldState,
                                            onOpenWorld = { vm.selectTab(AppTab.WORLD) },
                                            onOpenLevel = vm::openLevel,
                                            onOpenAllWords = { vm.selectTab(AppTab.WORDS) },
                                            onOpenWord = vm::openWordDetail,
                                            onStartQuickReview = { vm.startLeitnerReview(null, stats.dueTodayCount == 0) },
                                            onOpenExport = { vm.selectTab(AppTab.EXPORT) }
                                        )
                                        AppTab.WORDS -> WordsScreen(
                                            words = filteredWords,
                                            filter = filter,
                                            selectionMode = selectionMode,
                                            selectedIds = selectedIds,
                                            onQueryChange = vm::updateQuery,
                                            onCategoryChange = vm::setCategoryFilter,
                                            onLevelChange = vm::setLevelFilter,
                                            onToggleMorphology = vm::toggleMorphologyFilter,
                                            onToggleBookmarked = vm::toggleBookmarkedFilter,
                                            onToggleCurated = vm::toggleCuratedFilter,
                                            onResetFilters = vm::resetFilters,
                                            onToggleSelectionMode = { vm.toggleSelectionMode() },
                                            onToggleSelectWord = vm::toggleWordSelection,
                                            onSelectTopForExport = { vm.selectVisibleForExport(filteredWords) },
                                            onAddSelectedToLeitner = vm::addSelectedToLeitner,
                                            onExportSelected = vm::goToExportWithSelected,
                                            onWordClick = vm::openWordDetail,
                                            onBookmarkWord = vm::toggleBookmark
                                        )
                                        AppTab.LEITNER -> LeitnerScreen(
                                            stats = stats,
                                            boxStats = boxStats,
                                            reviewSession = reviewSession,
                                            worldState = worldState,
                                            lastRewardEvent = lastRewardEvent,
                                            onClearRewardEvent = vm::clearRewardEvent,
                                            onStartReview = vm::startLeitnerReview,
                                            onStartNewRound = vm::startNewRoundForBox,
                                            onAddLevelToLeitner = vm::addLevelToLeitner,
                                            onFlipCard = vm::flipReviewCard,
                                            onAnswerCard = vm::answerReviewCard,
                                            onSpeakWord = vm::speakWord,
                                            onOpenWordDetail = vm::openWordDetail,
                                            onExitSession = vm::exitReviewSession
                                        )
                                        AppTab.WORLD -> VanillaWorldScreen(
                                            state = worldState,
                                            miniGameSession = miniGameSession,
                                            onSelectCritter = vm::selectActiveCritter,
                                            onPetCritter = vm::petActiveCritter,
                                            onFeedSnack = vm::feedActiveCritter,
                                            onToggleAccessory = vm::toggleEquipAccessory,
                                            onToggleDecor = vm::toggleDecor,
                                            onBuyShield = vm::buyStreakShield,
                                            onBuySnack = vm::buySnack,
                                            onBuyAccessory = vm::buyAccessory,
                                            onBuyDecor = vm::buyDecor,
                                            onPrepareSpin = vm::prepareLuckySpin,
                                            onFinishSpin = vm::finishLuckySpin,
                                            onOpenBlindBox = vm::openBlindBox,
                                            onStartMiniGame = vm::startMiniGame,
                                            onAnswerMiniGame = vm::answerMiniGameQuestion,
                                            onExitMiniGame = vm::exitMiniGame,
                                            onNotify = vm::showMessage
                                        )
                                        AppTab.EXPORT -> ExportPdfScreen(
                                            state = exportState,
                                            selectedCount = selectedIds.size,
                                            bookmarkedCount = stats.bookmarkedCount,
                                            previewWord = wordOfTheDay,
                                            onScopeChange = vm::setExportScope,
                                            onLevelChange = vm::setExportLevel,
                                            onCategoryChange = vm::setExportCategory,
                                            onCapChange = vm::setExportCap,
                                            onToggleSvg = { v -> vm.updateExportOptions { it.copy(includeSvg = v) } },
                                            onToggleExtraExamples = { v -> vm.updateExportOptions { it.copy(includeExtraExamples = v) } },
                                            onToggleSynonyms = { v -> vm.updateExportOptions { it.copy(includeSynonyms = v) } },
                                            onToggleMorphology = { v -> vm.updateExportOptions { it.copy(includeMorphology = v) } },
                                            onToggleExplanation = { v -> vm.updateExportOptions { it.copy(includeExplanation = v) } },
                                            onGenerateShareable = { vm.generateShareablePdf() },
                                            onSaveToUri = vm::savePdfToUri,
                                            onGoSelectWords = {
                                                vm.toggleSelectionMode(true)
                                                vm.selectTab(AppTab.WORDS)
                                            }
                                        )
                                    }
                                }
                            }

                            // Random cute chubby animals peeking playfully from corners (wearing bought outfits!)
                            ChubbyCritterOverlay(
                                avoidBottomArea = reviewSession.isActive || selectionMode || activeWord != null || activeTab == AppTab.WORLD,
                                equippedAccessories = worldState.equippedAccessoryMap
                            )
                        }
                    }
                }
            }
        }
    }
}
