package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.GameMode
import com.example.ui.game.GameStageScreen
import com.example.ui.game.GameStageViewModel
import com.example.ui.history.MatchHistoryScreen
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.packs.PackStudioScreen
import com.example.ui.packs.PackStudioViewModel
import com.example.ui.podium.PodiumScreen
import com.example.ui.podium.PodiumViewModel
import com.example.ui.rules.RulesScreen
import com.example.ui.setup.SetupScreen
import com.example.ui.setup.SetupViewModel
import com.example.ui.theme.JawabBaaziTheme

object JawabBaaziRoutes {
    const val HOME = "home"
    const val SETUP = "setup/{mode}"
    const val STAGE = "stage/{sessionId}"
    const val PODIUM = "podium/{sessionId}"
    const val PACKS = "packs"
    const val HISTORY = "history"
    const val RULES = "rules"

    fun setup(mode: GameMode) = "setup/${mode.name}"
    fun stage(sessionId: Long) = "stage/$sessionId"
    fun podium(sessionId: Long) = "podium/$sessionId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as JawabBaaziApplication).container

        setContent {
            JawabBaaziRoot(container = container)
        }
    }
}

@Composable
fun JawabBaaziRoot(container: AppContainer) {
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(container.repository)
    )
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    JawabBaaziTheme(darkTheme = homeState.settings.isDarkTheme) {
        NavHost(
            navController = navController,
            startDestination = JawabBaaziRoutes.HOME
        ) {
            composable(JawabBaaziRoutes.HOME) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onSelectMode = { mode ->
                        navController.navigate(JawabBaaziRoutes.setup(mode))
                    },
                    onResumeMatch = { sessionId ->
                        navController.navigate(JawabBaaziRoutes.stage(sessionId))
                    },
                    onOpenPackStudio = {
                        navController.navigate(JawabBaaziRoutes.PACKS)
                    },
                    onOpenHistory = {
                        navController.navigate(JawabBaaziRoutes.HISTORY)
                    },
                    onOpenRules = {
                        navController.navigate(JawabBaaziRoutes.RULES)
                    }
                )
            }

            composable(JawabBaaziRoutes.RULES) {
                RulesScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = JawabBaaziRoutes.SETUP,
                arguments = listOf(navArgument("mode") { type = NavType.StringType })
            ) { backStackEntry ->
                val modeName = backStackEntry.arguments?.getString("mode")
                val mode = modeName
                    ?.let { runCatching { GameMode.valueOf(it) }.getOrNull() }
                    ?: GameMode.INDIVIDUAL_SHOWDOWN
                val setupViewModel: SetupViewModel = viewModel(
                    key = "setup_${mode.name}",
                    factory = SetupViewModel.Factory(mode, container.repository)
                )
                SetupScreen(
                    viewModel = setupViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenRules = { navController.navigate(JawabBaaziRoutes.RULES) },
                    onMatchLaunched = { sessionId ->
                        navController.navigate(JawabBaaziRoutes.stage(sessionId)) {
                            popUpTo(JawabBaaziRoutes.HOME) { inclusive = false }
                        }
                    }
                )
            }

            composable(
                route = JawabBaaziRoutes.STAGE,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: return@composable
                val stageViewModel: GameStageViewModel = viewModel(
                    key = "stage_$sessionId",
                    factory = GameStageViewModel.Factory(
                        sessionId = sessionId,
                        repository = container.repository,
                        soundEngine = container.soundEngine,
                        voiceAnnouncer = container.voiceAnnouncer
                    )
                )
                GameStageScreen(
                    viewModel = stageViewModel,
                    isMuted = homeState.settings.isMuted,
                    isVoiceEnabled = homeState.settings.isVoiceAnnouncerEnabled,
                    isDarkTheme = homeState.settings.isDarkTheme,
                    onToggleMute = homeViewModel::toggleMute,
                    onToggleVoice = homeViewModel::toggleVoiceAnnouncer,
                    onToggleTheme = homeViewModel::toggleTheme,
                    onOpenRules = { navController.navigate(JawabBaaziRoutes.RULES) },
                    onExitToHome = {
                        navController.popBackStack(JawabBaaziRoutes.HOME, inclusive = false)
                    },
                    onMatchCompleted = { completedId ->
                        navController.navigate(JawabBaaziRoutes.podium(completedId)) {
                            popUpTo(JawabBaaziRoutes.HOME) { inclusive = false }
                        }
                    }
                )
            }

            composable(
                route = JawabBaaziRoutes.PODIUM,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: return@composable
                val podiumViewModel: PodiumViewModel = viewModel(
                    key = "podium_$sessionId",
                    factory = PodiumViewModel.Factory(
                        sessionId = sessionId,
                        repository = container.repository,
                        soundEngine = container.soundEngine,
                        voiceAnnouncer = container.voiceAnnouncer
                    )
                )
                PodiumScreen(
                    viewModel = podiumViewModel,
                    onRematchStarted = { newSessionId ->
                        navController.navigate(JawabBaaziRoutes.stage(newSessionId)) {
                            popUpTo(JawabBaaziRoutes.HOME) { inclusive = false }
                        }
                    },
                    onGoHome = {
                        navController.popBackStack(JawabBaaziRoutes.HOME, inclusive = false)
                    }
                )
            }

            composable(JawabBaaziRoutes.PACKS) {
                val packViewModel: PackStudioViewModel = viewModel(
                    factory = PackStudioViewModel.Factory(container.repository)
                )
                PackStudioScreen(
                    viewModel = packViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(JawabBaaziRoutes.HISTORY) {
                MatchHistoryScreen(
                    viewModel = homeViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenPodium = { sessionId ->
                        navController.navigate(JawabBaaziRoutes.podium(sessionId))
                    },
                    onResumeMatch = { sessionId ->
                        navController.navigate(JawabBaaziRoutes.stage(sessionId))
                    }
                )
            }
        }
    }
}
