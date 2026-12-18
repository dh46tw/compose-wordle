package tw.dh46.compose.wordle.ui.game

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.dh46.compose.wordle.R
import tw.dh46.compose.wordle.data.model.GameState
import tw.dh46.compose.wordle.ui.components.GameBoard
import tw.dh46.compose.wordle.ui.components.GameResultDialog
import tw.dh46.compose.wordle.ui.components.Keyboard
import tw.dh46.compose.wordle.ui.theme.CorrectColor

/**
 *  Created by danielhuang on 2025/3/6
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordleGameScreen(
    viewModel: WordleGameViewModel,
    goToGuideScreen: () -> Unit,
    goToSettingScreen: () -> Unit
) {
    val gameUiState by viewModel.gameState.collectAsState()

    val gameStatics by viewModel.gameStatistics.collectAsState()

    when (val dialog = gameUiState.dialog) {
        is Dialog.None -> {
            // do nothing
        }

        is Dialog.Result -> {
            GameResultDialog(
                gameStatistics = gameStatics,
                isFinished = dialog.showShareUi,
                onDismiss = {
                    viewModel.clearDialog()
                },
                onPlayAgain = {
                    viewModel.restartGame()
                },
                onShare = {

                }
            )
        }
    }

    // 顯示遊戲畫面
    WordleGameContent(
        gameState = gameUiState.gameState,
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
                fontSize = 28.sp,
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
            TargetWord(gameState.targetWord, gameState.isFinished)

            Spacer(modifier = Modifier.height(32.dp))
            GameBoard(
                guesses = gameState.guessesWords,
                currentGuess = gameState.currentGuess,
                currentRow = gameState.currentRow,
                modifier = Modifier.weight(1f)
            )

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
private fun TargetWord(targetWord: String, finished: Boolean) {
    if (!finished) return

    Box(
        modifier = Modifier
            .background(CorrectColor, RoundedCornerShape(8.dp)),
    ) {
        Text(
            text = targetWord,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            modifier = Modifier.padding(16.dp, 8.dp),
            color = Color.White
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