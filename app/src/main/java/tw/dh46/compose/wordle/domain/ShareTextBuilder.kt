package tw.dh46.compose.wordle.domain

import tw.dh46.compose.wordle.domain.model.GameState
import tw.dh46.compose.wordle.domain.model.GameStatus
import tw.dh46.compose.wordle.domain.model.LetterState
import tw.dh46.compose.wordle.domain.model.Word

fun buildShareText(title: String, gameState: GameState): String {
    val attempts = if (gameState.status == GameStatus.WON) {
        gameState.guessedWords.size.toString()
    } else {
        "X"
    }
    val grid = gameState.guessedWords.joinToString("\n") { it.toEmojiRow() }

    return "$title $attempts/${GameState.MAX_ATTEMPTS}\n\n$grid"
}

private fun Word.toEmojiRow(): String = letters.joinToString("") { it.state.toEmoji() }

private fun LetterState.toEmoji(): String = when (this) {
    LetterState.CORRECT -> "🟩"
    LetterState.PRESENT -> "🟨"
    LetterState.ABSENT, LetterState.UNUSED -> "⬛"
}
