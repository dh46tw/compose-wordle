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
import tw.dh46.compose.wordle.data.model.Letter
import tw.dh46.compose.wordle.data.model.Word

/**
 * Created by danielhuang on 2025/3/5
 *
 * 遊戲版面
 *
 * @param guesses
 * @param currentGuess
 * @param currentRow
 * @param modifier
 */
@Composable
fun GameBoard(
    guesses: List<Word>,
    currentGuess: String,
    currentRow: Int,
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
        val rowSize = 6
        for (i in 0 until rowSize) {
            if (i < currentRow) {
                // 已送出的猜測單字
                WordRow(word = guesses[i])
            } else if (i == currentRow) {
                // 目前正在輸入的猜測單字
                WordRow(word = buildCurrentGuess(currentGuess))
            } else {
                // 其他空白未輸入
                WordRow(word = Word(5))
            }
        }
    }
}

fun buildCurrentGuess(guess: String): Word {
    val letters = guess.padEnd(5, ' ').map { Letter(it) }
    return Word(letters)
}

@Preview
@Composable
fun GameBoardPreview() {
    GameBoard(
        guesses = listOf(Word("HELLO"), Word("TESTS")),
        currentGuess = "WORLD",
        currentRow = 2
    )
}