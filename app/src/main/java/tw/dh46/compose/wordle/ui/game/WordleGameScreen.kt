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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import tw.dh46.compose.wordle.R
import tw.dh46.compose.wordle.data.model.GameStatistics
import tw.dh46.compose.wordle.data.repository.GameStatisticRepository
import tw.dh46.compose.wordle.data.repository.WordRepository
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
    val gameState by viewModel.gameState.collectAsState()

    val gameStatics by viewModel.gameStatistics.collectAsState()

    var showStatistics by remember { mutableStateOf(false) }

    // 顯示遊戲畫面
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = {
            Text(
                stringResource(R.string.app_name),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }, navigationIcon = {
            IconButton(onClick = {
                goToGuideScreen()
            }) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.how_to_play)
                )
            }
        }, actions = {
            IconButton(onClick = {
                showStatistics = true
            }) {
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

        if (gameState.isFinished || showStatistics) {
            GameResultDialog(
                gameStatics,
                gameState.isFinished,
                onDismiss = {
                    showStatistics = false
                },
                onPlayAgain = {
                    viewModel.restartGame()
                },
                onShare = {

                }
            )
        }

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
                onKeyPressed = {
                    viewModel.onKeyPressed(it)
                },
                onDelete = {
                    viewModel.onDelete()
                },
                onSubmit = {
                    viewModel.onSubmit()
                },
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
fun WordleGameScreenPreview() {
    val wordRepository = object : WordRepository {
        override fun getRandomWord(): String {
            return "HELLO"
        }

        override fun isValidWord(userWord: String): Boolean = true
    }

    val gameStatisticRepository = object : GameStatisticRepository {
        override fun getGameStatistics(): Flow<GameStatistics> {
            return flowOf()
        }

        override suspend fun updateGameStatics(gameStatistics: GameStatistics) {
            // do nothing
        }
    }
    WordleGameScreen(WordleGameViewModel(wordRepository, gameStatisticRepository), {}, {})
}