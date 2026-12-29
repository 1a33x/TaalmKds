package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.HayaViewModel
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.FloatingSparklesBackground
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RewardsAndParentScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.WelcomeSplashScreen
import com.example.ui.theme.HayaYaSaghiriTheme
import com.example.ui.theme.SunOrange
import com.example.ui.theme.SunOrangeLight

private enum class AppDestination(
    val routeId: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    FLASHCARDS("flashcards", R.string.nav_flashcards, Icons.Rounded.Style, Icons.Outlined.Style),
    STORIES("stories", R.string.nav_stories, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    GAMES("games", R.string.nav_games, Icons.Rounded.Extension, Icons.Outlined.Extension),
    REWARDS("rewards", R.string.nav_rewards, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HayaViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val showWelcome by viewModel.showWelcomeEntrance.collectAsStateWithLifecycle()
            val celebration by viewModel.celebration.collectAsStateWithLifecycle()

            // Force clean Arabic RTL layout direction across the entire app
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                HayaYaSaghiriTheme(darkTheme = uiState.settings.darkMode) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = showWelcome,
                            transitionSpec = {
                                (fadeIn() + scaleIn(initialScale = 0.96f)).togetherWith(fadeOut())
                            },
                            label = "welcome_transition"
                        ) { isWelcome ->
                            if (isWelcome) {
                                WelcomeSplashScreen(
                                    childName = uiState.settings.childName,
                                    audio = viewModel.audio,
                                    onStartClick = { viewModel.dismissWelcomeEntrance() }
                                )
                            } else {
                                HayaMainShell(
                                    viewModel = viewModel,
                                    uiState = uiState
                                )
                            }
                        }

                        CelebrationOverlay(state = celebration)
                    }
                }
            }
        }
    }
}

@Composable
private fun HayaMainShell(
    viewModel: HayaViewModel,
    uiState: com.example.ui.HayaUiState
) {
    var currentDest by remember { mutableStateOf(AppDestination.HOME) }
    var flashcardJumpCategory by remember { mutableStateOf<String?>(null) }

    if (currentDest != AppDestination.HOME) {
        BackHandler {
            currentDest = AppDestination.HOME
            flashcardJumpCategory = null
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        val screenContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(modifier = contentModifier.fillMaxSize()) {
                FloatingSparklesBackground()
                AnimatedContent(
                    targetState = currentDest,
                    transitionSpec = { fadeIn().togetherWith(fadeOut()) },
                    label = "tab_content"
                ) { dest ->
                    when (dest) {
                        AppDestination.HOME -> HomeScreen(
                            uiState = uiState,
                            onOpenFlashcards = { catId ->
                                viewModel.audio.playPop()
                                flashcardJumpCategory = catId
                                currentDest = AppDestination.FLASHCARDS
                            },
                            onOpenStories = {
                                viewModel.audio.playPop()
                                currentDest = AppDestination.STORIES
                            },
                            onOpenGames = {
                                viewModel.audio.playPop()
                                currentDest = AppDestination.GAMES
                            },
                            onOpenRewardsAndReports = {
                                viewModel.audio.playPop()
                                currentDest = AppDestination.REWARDS
                            },
                            onReplayIntro = { viewModel.replayWelcomeEntrance() },
                            onSpeakGreeting = {
                                viewModel.audio.speakArabic(
                                    "مرحباً يا ${uiState.settings.childName}! لديك ${uiState.settings.totalEarnedStars} نجمة ذهبية! هيا نواصل التعلم!"
                                )
                            }
                        )

                        AppDestination.FLASHCARDS -> FlashcardsScreen(
                            uiState = uiState,
                            initialCategoryId = flashcardJumpCategory,
                            audio = viewModel.audio,
                            onMarkLearned = { item, cat ->
                                viewModel.markCardLearned(
                                    itemId = item.id,
                                    categoryId = cat.id,
                                    labelAr = item.titleAr,
                                    labelEn = item.titleEn,
                                    itemType = cat.itemType
                                )
                            }
                        )

                        AppDestination.STORIES -> StoriesScreen(
                            uiState = uiState,
                            audio = viewModel.audio,
                            onSavePage = { id, page -> viewModel.saveStoryPage(id, page) },
                            onCompleteStory = { story -> viewModel.completeStory(story.id, story.titleAr) }
                        )

                        AppDestination.GAMES -> GamesScreen(
                            uiState = uiState,
                            audio = viewModel.audio,
                            onGameFinished = { id, title, score, correct, total, stars ->
                                viewModel.finishGame(id, title, score, correct, total, stars)
                            }
                        )

                        AppDestination.REWARDS -> {
                            val isGeneratingVoice by viewModel.audio.isGenerating.collectAsStateWithLifecycle()
                            val voiceError by viewModel.audio.lastError.collectAsStateWithLifecycle()
                            val offlinePackState by viewModel.audio.offlinePackState.collectAsStateWithLifecycle()
                            RewardsAndParentScreen(
                                uiState = uiState,
                                onBuySticker = { id, cost, name -> viewModel.buySticker(id, cost, name) {} },
                                onUpdateChildName = { viewModel.updateChildName(it) },
                                onToggleSound = { viewModel.toggleSound(it) },
                                onSelectShakerPersona = { viewModel.selectShakerPersona(it) },
                                onPreviewVoice = { viewModel.previewShakerVoice() },
                                isGeneratingVoice = isGeneratingVoice,
                                voiceError = voiceError,
                                offlinePackState = offlinePackState,
                                onRefreshOfflinePack = { viewModel.refreshOfflineVoicePackStatus() },
                                onDownloadOfflinePack = { viewModel.downloadOfflineVoicePack() },
                                onCancelOfflinePack = { viewModel.cancelOfflineVoicePackDownload() },
                                onDeleteOfflinePack = { viewModel.deleteOfflineVoicePack() },
                                onUpdateEdgeProxyUrl = { viewModel.updateEdgeProxyUrl(it) },
                                onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                                onReplayIntro = { viewModel.replayWelcomeEntrance() },
                                onResetProgress = { viewModel.resetAllProgress() },
                                onBuildSummaryText = { viewModel.buildParentSummaryText() }
                            )
                        }
                    }
                }
            }
        }

        if (isExpanded) {
            // Tablet / Foldable canonical layout with NavigationRail
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDest == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    viewModel.audio.playPop()
                                    if (dest != AppDestination.FLASHCARDS) flashcardJumpCategory = null
                                    currentDest = dest
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.routeId}")
                            )
                        }
                    }
                    screenContent(Modifier.weight(1f))
                }
            }
        } else {
            // Phone layout with playful M3 NavigationBar respecting navigationBars insets
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDest == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    viewModel.audio.playPop()
                                    if (dest != AppDestination.FLASHCARDS) flashcardJumpCategory = null
                                    currentDest = dest
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SunOrange,
                                    selectedTextColor = SunOrange,
                                    indicatorColor = SunOrangeLight
                                ),
                                modifier = Modifier.testTag("nav_${dest.routeId}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                screenContent(Modifier.padding(innerPadding))
            }
        }
    }
}
