package tw.dh46.compose.wordle

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import tw.dh46.compose.wordle.ui.WordleDestination
import tw.dh46.compose.wordle.ui.WordleNavHost
import tw.dh46.compose.wordle.ui.settings.SettingsViewModel
import tw.dh46.compose.wordle.ui.theme.ComposewordleandroidTheme

/**
 * Main activity
 *
 * @constructor Create empty Main activity
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()

            ComposewordleandroidTheme(darkTheme = settingsViewModel.isDarkTheme.value) {
                val view = LocalView.current

                LaunchedEffect(settingsViewModel.isDarkTheme.value) {
                    updateStatusBarColor(view, settingsViewModel.isDarkTheme)
                }

                WordleNavHost(
                    WordleDestination.Game,
                    settingsViewModel,
                    navHostController = rememberNavController()
                )
            }
        }
    }

    private fun updateStatusBarColor(
        view: View,
        darkThemeState: State<Boolean>
    ) {
        window?.let {
            val controller = WindowInsetsControllerCompat(it, view)
            controller.isAppearanceLightStatusBars = !darkThemeState.value
        }
    }
}