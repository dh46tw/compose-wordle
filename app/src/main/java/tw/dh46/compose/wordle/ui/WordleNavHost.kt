package tw.dh46.compose.wordle.ui

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import tw.dh46.compose.wordle.ui.game.WordleGameScreen
import tw.dh46.compose.wordle.ui.guide.GuideScreen

/**
 *  Created by danielhuang on 2025/3/7
 */
@Composable
fun WordleNavHost(
    destination: WordleDestination,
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

        composable(WordleDestination.Guide.name) {
            GuideScreen(onDismiss = {
                navHostController.popBackStack()
            })
        }
    }
}

enum class WordleDestination {
    Guide,
    Game,
    Settings
}