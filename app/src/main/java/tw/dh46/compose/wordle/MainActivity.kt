package tw.dh46.compose.wordle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import tw.dh46.compose.wordle.ui.WordleGameScreen
import tw.dh46.compose.wordle.ui.WordleGameViewModel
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
            ComposewordleandroidTheme {
                val viewModel: WordleGameViewModel by viewModels()
                WordleGameScreen(viewModel, {}, {})
            }
        }
    }
}