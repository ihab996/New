package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.ui.screens.AlphabetScreen
import com.example.ui.screens.DailyReviewScreen
import com.example.ui.screens.DialoguesScreen
import com.example.ui.screens.GrammarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.RomanceScreen
import com.example.ui.screens.VocabScreen
import com.example.ui.screens.WorkScreen
import com.example.ui.theme.HellenicLearnTheme
import com.example.viewmodel.HellenicViewModel
import com.example.viewmodel.UiToastEvent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HellenicLearnTheme {
                HellenicLearnApp()
            }
        }
    }
}

private data class BottomNavDestination(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val primaryDestinations = listOf(
    BottomNavDestination(AppTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavDestination(AppTab.ALPHABET, Icons.Rounded.Translate, Icons.Outlined.Translate, "nav_alphabet"),
    BottomNavDestination(AppTab.VOCAB, Icons.Rounded.Style, Icons.Outlined.Style, "nav_vocab"),
    BottomNavDestination(AppTab.DIALOGUES, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_dialogues"),
    BottomNavDestination(AppTab.QUIZ, Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_quiz"),
)

@Composable
fun HellenicLearnApp(viewModel: HellenicViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { event ->
            when (event) {
                is UiToastEvent.MessageRes -> {
                    snackbarHostState.showSnackbar(context.getString(event.resId))
                }
            }
        }
    }

    // Back from non-home primary tabs returns to Home Dashboard
    if (uiState.currentTab != AppTab.HOME &&
        uiState.currentTab != AppTab.GRAMMAR &&
        uiState.currentTab != AppTab.ROMANCE &&
        uiState.currentTab != AppTab.WORK
    ) {
        BackHandler { viewModel.selectTab(AppTab.HOME) }
    }

    val isPrimaryBottomBarVisible = uiState.currentTab != AppTab.GRAMMAR &&
        uiState.currentTab != AppTab.ROMANCE &&
        uiState.currentTab != AppTab.WORK &&
        uiState.currentTab != AppTab.DAILY_REVIEW

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && isPrimaryBottomBarVisible) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        primaryDestinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.tab.labelResId),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.tab.labelResId),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            ) {
                if (useRail && isPrimaryBottomBarVisible) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        primaryDestinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.tab.labelResId),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.tab.labelResId),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Crossfade(
                        targetState = uiState.currentTab,
                        animationSpec = tween(220),
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                        label = "tabTransition",
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                uiState = uiState,
                                onNavigate = viewModel::selectTab,
                            )
                            AppTab.ALPHABET -> AlphabetScreen(
                                uiState = uiState,
                                onFilterChange = viewModel::setAlphabetFilter,
                                onSpeak = viewModel::speak,
                            )
                            AppTab.VOCAB -> VocabScreen(
                                uiState = uiState,
                                onCategoryChange = viewModel::selectVocabCategory,
                                onLearnedFilterChange = viewModel::setVocabLearnedFilter,
                                onToggleLearned = viewModel::toggleVocabLearned,
                                onSpeak = viewModel::speak,
                            )
                            AppTab.GRAMMAR -> GrammarScreen(
                                uiState = uiState,
                                onSpeak = viewModel::speak,
                                onBack = { viewModel.selectTab(AppTab.HOME) },
                            )
                            AppTab.DIALOGUES -> DialoguesScreen(
                                uiState = uiState,
                                onSelectDialogue = viewModel::selectDialogue,
                                onToggleComplete = viewModel::toggleDialogueCompleted,
                                onTogglePlayAll = viewModel::togglePlayActiveDialogue,
                                onSpeakLine = viewModel::speak,
                            )
                            AppTab.ROMANCE -> RomanceScreen(
                                uiState = uiState,
                                onCategoryChange = viewModel::selectRomanceCategory,
                                onToggleFavoritesFilter = viewModel::toggleRomanceFavoritesFilter,
                                onToggleFavorite = viewModel::toggleRomanceFavorite,
                                onSpeak = viewModel::speak,
                                onBack = { viewModel.selectTab(AppTab.HOME) },
                            )
                            AppTab.WORK -> WorkScreen(
                                uiState = uiState,
                                onCategoryChange = viewModel::selectWorkCategory,
                                onSearchQueryChange = viewModel::updateWorkSearchQuery,
                                onToggleFavoritesFilter = viewModel::toggleWorkFavoritesFilter,
                                onToggleFavorite = viewModel::toggleWorkFavorite,
                                onSpeak = viewModel::speak,
                                onBack = { viewModel.selectTab(AppTab.HOME) },
                            )
                            AppTab.DAILY_REVIEW -> DailyReviewScreen(onSpeak = viewModel::speak)
                            AppTab.QUIZ -> QuizScreen(
                                uiState = uiState,
                                onStartQuiz = viewModel::startQuiz,
                                onSelectOption = viewModel::answerQuizOption,
                                onAdvance = viewModel::advanceQuiz,
                                onBackToModes = viewModel::resetQuizToModePicker,
                                onSpeak = viewModel::speak,
                            )
                        }
                    }
                }
            }
        }
    }
}
