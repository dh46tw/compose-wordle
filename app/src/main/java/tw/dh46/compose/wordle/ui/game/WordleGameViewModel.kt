package tw.dh46.compose.wordle.ui.game

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tw.dh46.compose.wordle.data.model.GameState
import tw.dh46.compose.wordle.data.model.GameStatics
import tw.dh46.compose.wordle.data.model.Letter
import tw.dh46.compose.wordle.data.model.LetterState
import tw.dh46.compose.wordle.data.model.Word
import tw.dh46.compose.wordle.data.repository.WordRepository
import javax.inject.Inject

/**
 *  Created by danielhuang on 2025/3/6
 */
@HiltViewModel
class WordleGameViewModel @Inject constructor(
    private val repository: WordRepository
) : ViewModel() {

    private val _gameState = MutableStateFlow(GameState(
        targetWord = repository.getRandomWord(),
        guessesWords = List(6) { Word(5) }
    ))
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _gameStatics = MutableStateFlow(GameStatics(1, 10, listOf(0, 0, 0, 0, 0, 0), 1, 1))
    val gameStatics: StateFlow<GameStatics> = _gameStatics.asStateFlow()

    fun onKeyPressed(letter: Char) {
        val currentState = _gameState.value

        val currentGuess = currentState.currentGuess

        if (currentGuess.length == 5) {
            return
        }

        _gameState.update { state ->
            state.copy(currentGuess = currentGuess + letter)
        }
    }

    fun onDelete() {
        val currentState = _gameState.value
        val currentGuess = currentState.currentGuess

        if (currentGuess.isEmpty()) {
            return
        }

        _gameState.update { state ->
            state.copy(currentGuess = currentGuess.dropLast(1))
        }
    }

    fun onSubmit() {
        val currentState = _gameState.value
        val currentGuess = currentState.currentGuess

        if (currentGuess.isEmpty()) return

        if (currentGuess.length < 5) return

        if (repository.isValidWord(currentGuess)) {
            val guessesWords = currentState.guessesWords.toMutableList()

            val guessWord = convertGuessWord(currentGuess, currentState.targetWord)
            guessesWords[currentState.currentRow] = guessWord

            val draftKeyboard = updateKeyboardState(currentState, guessWord)

            _gameState.update { state ->
                val isWin = currentGuess == currentState.targetWord
                state.copy(
                    isWin = isWin,
                    currentRow = currentState.currentRow + 1,
                    currentGuess = "",
                    guessesWords = guessesWords,
                    keyboardState = draftKeyboard,
                    isFinished = isWin || currentState.currentRow == 5
                )
            }
        }
    }

    private fun updateKeyboardState(
        currentState: GameState,
        guessWord: Word
    ): MutableMap<Char, LetterState> {
        val draftKeyboard = currentState.keyboardState.toMutableMap()
        guessWord.letters.forEach { letter ->
            // 如果是正確的字母，就不要再變更狀態
            val currentKeyState = draftKeyboard[letter.char] ?: return@forEach
            val currentLetterState = letter.state
            if (currentLetterState.weight > currentKeyState.weight) {
                draftKeyboard[letter.char] = currentLetterState
            }
        }
        return draftKeyboard
    }

    private fun convertGuessWord(currentGuess: String, targetWord: String): Word {
        val result =
            currentGuess.toCharArray().map { Letter(it, LetterState.ABSENT) }.toMutableList()
        val targetChars = targetWord.toCharArray()

        val unmatchedCharIndices = mutableListOf<Int>()

        // 目標單字字母的出現次數
        val targetCharCountMap =
            targetChars.groupBy { it }.mapValues { it.value.size }.toMutableMap()

        processCorrectPositions(
            currentGuess,
            targetWord,
            result,
            targetCharCountMap,
            unmatchedCharIndices
        )
        processIncorrectPositions(currentGuess, result, targetCharCountMap, unmatchedCharIndices)

        return Word(result)
    }

    /**
     * 處理位置正確的字母
     *
     * @param currentGuess
     * @param targetWord
     * @param result
     * @param targetCharCountMap
     * @param unmatchedCharIndices
     */
    private fun processCorrectPositions(
        currentGuess: String,
        targetWord: String,
        result: MutableList<Letter>,
        targetCharCountMap: MutableMap<Char, Int>,
        unmatchedCharIndices: MutableList<Int>
    ) {
        for (i in targetWord.indices) {
            val targetChar = targetWord[i]
            val currentChar = currentGuess[i]
            if (targetChar == currentChar) {
                // 位置正確
                targetCharCountMap[targetChar] =
                    targetCharCountMap.getOrDefault(targetChar, 0) - 1
                result[i] = Letter(targetChar, LetterState.CORRECT)
            } else {
                // 位置不正確
                unmatchedCharIndices.add(i)
            }
        }
    }

    /**
     * 處理位置不正確的字母
     *
     * @param currentGuess
     * @param result
     * @param targetCharCountMap
     * @param unmatchedCharIndices
     */
    private fun processIncorrectPositions(
        currentGuess: String,
        result: MutableList<Letter>,
        targetCharCountMap: MutableMap<Char, Int>,
        unmatchedCharIndices: List<Int>
    ) {
        for (i in unmatchedCharIndices) {
            val char = currentGuess[i]
            val remains = targetCharCountMap.getOrDefault(char, 0)

            if (remains > 0) {
                result[i] = Letter(char, LetterState.PRESENT)
                targetCharCountMap[char] = remains - 1
            }
        }
    }

    fun restartGame() {
        _gameState.update {
            GameState(targetWord = repository.getRandomWord())
        }
    }
}