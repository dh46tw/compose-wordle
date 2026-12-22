package tw.dh46.compose.wordle.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tw.dh46.compose.wordle.domain.model.GameState
import tw.dh46.compose.wordle.domain.model.Letter
import tw.dh46.compose.wordle.domain.model.Word

/**
 * Created by danielhuang on 2025/3/5
 *
 * 遊戲版面
 *
 * @param guesses
 * @param currentGuess
 * @param modifier
 */
@Composable
fun GameBoard(
    guesses: List<Word>,
    currentGuess: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 顯示猜測單字 6 列
        for (i in 0 until GameState.MAX_ATTEMPTS) {
            if (i < guesses.size) {
                // 已送出的猜測單字
                WordRow(word = guesses[i])
            } else if (i == guesses.size) {
                // 目前正在輸入的猜測單字
                WordRow(word = buildCurrentGuess(currentGuess))
            } else {
                // 其他空白未輸入
                WordRow(word = Word(GameState.LETTER_COUNT))
            }
        }
    }
}

fun buildCurrentGuess(guess: String): Word {
    val letters = guess.padEnd(GameState.LETTER_COUNT, ' ').map { Letter(it) }
    return Word(letters)
}

@Preview
@Composable
fun GameBoardPreview() {
    GameBoard(
        guesses = listOf(Word("HELLO"), Word("TESTS")),
        currentGuess = "WORLD",
    )
}