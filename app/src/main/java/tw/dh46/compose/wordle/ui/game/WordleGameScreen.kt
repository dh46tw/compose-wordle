package tw.dh46.compose.wordle.ui.game

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collectLatest
import tw.dh46.compose.wordle.R
import tw.dh46.compose.wordle.domain.model.GameState
import tw.dh46.compose.wordle.domain.buildShareText
import tw.dh46.compose.wordle.ui.components.GameBoard
import tw.dh46.compose.wordle.ui.components.GameResultDialog
import tw.dh46.compose.wordle.ui.components.Keyboard
import tw.dh46.compose.wordle.ui.theme.LocalWordleColors

/**
 *  Created by danielhuang on 2025/3/6
 */
@Composable
fun WordleGameScreen(
    viewModel: WordleGameViewModel,
    goToGuideScreen: () -> Unit,
    goToSettingScreen: () -> Unit
) {
    val gameUiState by viewModel.uiState.collectAsState()

    val gameStatistics by viewModel.gameStatistics.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest {
            val message = when (it) {
                is GameEvent.NotInWordList -> {
                    R.string.snackbar_not_in_word_list
                }

                is GameEvent.NotEnoughLetters -> {
                    R.string.snackbar_not_enough_letters
                }
            }
            snackbarHostState.showSnackbar(message = context.getString(message))
        }
    }

    when (val dialog = gameUiState.dialog) {
        is Dialog.None -> {
            // do nothing
        }

        is Dialog.Result -> {
            GameResultDialog(
                gameStatistics = gameStatistics,
                isFinished = dialog.showShareUi,
                onDismiss = {
                    viewModel.clearDialog()
                },
                onPlayAgain = {
                    viewModel.restartGame()
                },
                onShare = {
                    val shareText = buildShareText(
                        title = context.getString(R.string.app_name),
                        gameState = gameUiState.gameState
                    )
                    val sendIntent = Intent(Intent.ACTION_SEND)
                        .setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, shareText)
                    context.startActivity(Intent.createChooser(sendIntent, null))
                }
            )
        }
    }

    // 顯示遊戲畫面
    WordleGameContent(
        gameState = gameUiState.gameState,
        snackbarHostState = snackbarHostState,
        goToSettingScreen = goToSettingScreen,
        onClickShowGuide = goToGuideScreen,
        onClickShowStatistics = {
            viewModel.requestShowStatistics()
        }, onCharKeyPressed = {
            viewModel.onKeyPressed(it)
        }, onDeleteChar = {
            viewModel.onDelete()
        }, onSubmit = {
            viewModel.onSubmit()
        })
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun WordleGameContent(
    gameState: GameState,
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
    goToSettingScreen: () -> Unit = {},
    onClickShowStatistics: () -> Unit = {},
    onClickShowGuide: () -> Unit = {},
    onCharKeyPressed: (Char) -> Unit = {},
    onDeleteChar: () -> Unit = {},
    onSubmit: () -> Unit = {}
) {
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = {
            Text(
                stringResource(R.string.app_name),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }, navigationIcon = {
            IconButton(onClick = onClickShowGuide) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.how_to_play)
                )
            }
        }, actions = {
            IconButton(onClick = onClickShowStatistics) {
                Icon(
                    painter = painterResource(R.drawable.chart),
                    contentDescription = stringResource(R.string.settings_statistics)
                )
            }
            IconButton(onClick = {
                goToSettingScreen()
            }) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.settings)
                )
            }
        })
    }) { padding ->
        Column(
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            if (gameState.isFinished) {
                TargetWord(gameState.targetWord)
            }

            Spacer(modifier = Modifier.height(32.dp))
            Box(modifier = Modifier.weight(1f)) {
                GameBoard(
                    guesses = gameState.guessedWords,
                    currentGuess = gameState.currentGuess,
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            Keyboard(
                keyboardState = gameState.keyboardState,
                onKeyPressed = onCharKeyPressed,
                onDelete = onDeleteChar,
                onSubmit = onSubmit,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TargetWord(targetWord: String) {
    val colors = LocalWordleColors.current

    Box(
        modifier = Modifier
            .background(colors.correct, RoundedCornerShape(8.dp)),
    ) {
        Text(
            text = targetWord,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            modifier = Modifier.padding(16.dp, 8.dp),
            color = colors.onColored
        )
    }
}

@Preview
@Composable
fun WordleGameContentPreview() {
    WordleGameContent(
        gameState = GameState(),
    )
}