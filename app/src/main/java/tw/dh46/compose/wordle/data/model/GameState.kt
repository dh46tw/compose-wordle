package tw.dh46.compose.wordle.data.model

/**
 * Created by danielhuang on 2025/3/5
 *
 * 遊戲狀態
 *
 * @property targetWord 目標單字
 * @property guessedWords 已猜測的單字們
 * @property currentGuess 目前輸入的猜測字
 * @property status 遊戲狀態
 * @property keyboardState 鍵盤狀態
 * @constructor Create empty Game state
 */
data class GameState(
    val targetWord: String = "",
    val guessedWords: List<Word> = emptyList(),
    val currentGuess: String = "",
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val keyboardState: Map<Char, LetterState> = ('A'..'Z').associateWith { LetterState.UNUSED }
) {
    // 已嘗試的次數
    val currentRow get() = guessedWords.size
    val isFinished get() = this.status != GameStatus.IN_PROGRESS

    companion object {
        const val MAX_ATTEMPTS = 6
        const val LETTER_COUNT = 5
    }
}

/**
 * 單字
 *
 * @property letters
 * @constructor Create empty Word
 */
data class Word(
    val letters: List<Letter>
) {

    constructor(word: String) : this(word.map { Letter(it) })

    constructor(letterCount: Int) : this(" ".repeat(letterCount))

    fun getWord(): String {
        return letters.joinToString("") { it.char.toString() }
    }
}

/**
 * 字母
 *
 * @property char
 * @property state 字母狀態
 * @constructor Create empty Letter
 */
data class Letter(
    val char: Char,
    val state: LetterState = LetterState.UNUSED
)

enum class LetterState(val weight: Int) {
    CORRECT(3), // 代表這個字母在答案中，且位置正確
    PRESENT(2), // 代表這個字母在答案中，但位置不正確
    ABSENT(1), // 代表這個字母不在答案中
    UNUSED(0) // 代表這個字母還沒被使用過
}

enum class GameStatus {
    IN_PROGRESS, WON, LOST
}