package tw.dh46.compose.wordle.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import tw.dh46.compose.wordle.ui.game.WordleGameScreen
import tw.dh46.compose.wordle.ui.guide.GuideScreen
import tw.dh46.compose.wordle.ui.settings.SettingsScreen
import tw.dh46.compose.wordle.ui.settings.SettingsViewModel

/**
 *  Created by danielhuang on 2025/3/7
 */
@Composable
fun WordleNavHost(
    destination: WordleDestination,
    settingsViewModel: SettingsViewModel,
    navHostController: NavHostController
) {
    NavHost(
        navController = navHostController,
        startDestination = destination.name
    ) {
        composable(WordleDestination.Game.name) {
            WordleGameScreen(hiltViewModel(), goToSettingScreen = {
                navHostController.navigate(WordleDestination.Settings.name)
            }, goToGuideScreen = {
                navHostController.navigate(WordleDestination.Guide.name)
            })
        }

        composable(WordleDestination.Guide.name,
            enterTransition = {
                slideInVertically(
                    animationSpec = tween(),
                    initialOffsetY = { it })
            },
            exitTransition = {
                slideOutVertically(
                    animationSpec = tween(),
                    targetOffsetY = { it })
            }) {
            GuideScreen(onDismiss = {
                navHostController.popBackStack()
            })
        }

        composable(WordleDestination.Settings.name,
            enterTransition = {
                slideInVertically(
                    animationSpec = tween(),
                    initialOffsetY = { it })
            },
            exitTransition = {
                slideOutVertically(
                    animationSpec = tween(),
                    targetOffsetY = { it })
            }) {
            SettingsScreen(settingsViewModel) {
                navHostController.popBackStack()
            }
        }
    }
}

enum class WordleDestination {
    Guide,
    Game,
    Settings
}