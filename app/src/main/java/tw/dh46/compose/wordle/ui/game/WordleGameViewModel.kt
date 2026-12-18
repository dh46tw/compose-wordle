package tw.dh46.compose.wordle.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tw.dh46.compose.wordle.data.model.GameState
import tw.dh46.compose.wordle.data.model.GameStatistics
import tw.dh46.compose.wordle.data.model.GameStatus
import tw.dh46.compose.wordle.data.model.Letter
import tw.dh46.compose.wordle.data.model.LetterState
import tw.dh46.compose.wordle.data.model.Word
import tw.dh46.compose.wordle.data.repository.GameStatisticRepository
import tw.dh46.compose.wordle.data.repository.WordRepository
import javax.inject.Inject

/**
 *  Created by danielhuang on 2025/3/6
 */
@HiltViewModel
class WordleGameViewModel @Inject constructor(
    private val repository: WordRepository,
    private val gameStatisticRepository: GameStatisticRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GameUiState(
            GameState(
                targetWord = repository.getRandomWord(),
            )))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _gameStatistics = gameStatisticRepository.getGameStatistics().stateIn(
        viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameStatistics() // 預設值
    )
    val gameStatistics: StateFlow<GameStatistics> = _gameStatistics

    fun onKeyPressed(letter: Char) {
        val currentState = _uiState.value.gameState

        if (currentState.isFinished) return

        val currentGuess = currentState.currentGuess

        if (currentGuess.length == GameState.LETTER_COUNT) {
            return
        }

        _uiState.update { state ->
            state.copy(gameState = state.gameState.copy(currentGuess = currentGuess + letter))
        }
    }

    fun onDelete() {
        val currentState = _uiState.value.gameState
        val currentGuess = currentState.currentGuess

        if (currentGuess.isEmpty()) {
            return
        }

        _uiState.update { state ->
            state.copy(gameState = state.gameState.copy(currentGuess = currentGuess.dropLast(1)))
        }
    }

    fun onSubmit() {
        val currentState = _uiState.value.gameState
        val currentGuess = currentState.currentGuess

        if (currentGuess.length < GameState.LETTER_COUNT) return

        if (repository.isValidWord(currentGuess)) {
            val guessesWords = currentState.guessedWords.toMutableList()

            val guessWord = convertGuessWord(currentGuess, currentState.targetWord)
            guessesWords[currentState.currentRow] = guessWord

            val draftKeyboard = updateKeyboardState(currentState, guessWord)

            val status = resolveGameStatus(currentGuess, currentState)
            updateGameStatistics(currentState.currentRow, status)
            val dialog = if (status != GameStatus.IN_PROGRESS) {
                Dialog.Result(true)
            } else {
                Dialog.None
            }

            _uiState.update { state ->
                state.copy(
                    gameState = state.gameState.copy(
                        currentRow = currentState.currentRow + 1,
                        currentGuess = "",
                        guessedWords = guessesWords,
                        keyboardState = draftKeyboard,
                        status = status
                    ),
                    dialog = dialog
                )
            }
        }
    }

    private fun resolveGameStatus(
        currentGuess: String,
        currentState: GameState
    ): GameStatus {
        val attemptsUsed = currentState.currentRow + 1
        return when {
            currentGuess == currentState.targetWord -> GameStatus.WON
            attemptsUsed < GameState.MAX_ATTEMPTS -> GameStatus.IN_PROGRESS
            else -> GameStatus.LOST
        }
    }

    /**
     * Update game statics
     *
     * @param currentRow
     * @param status
     */
    private fun updateGameStatistics(currentRow: Int, status: GameStatus) {
        if (status == GameStatus.IN_PROGRESS) return

        viewModelScope.launch {
            val current = gameStatisticRepository.getGameStatistics().first()
            gameStatisticRepository.updateGameStatics(current.recordGame(currentRow, status))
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
        _uiState.update { state ->
            state.copy(
                gameState = GameState(targetWord = repository.getRandomWord()),
                dialog = Dialog.None
            )
        }
    }

    fun requestShowStatistics() {
        _uiState.update { state ->
            state.copy(dialog = Dialog.Result(false))
        }
    }

    fun clearDialog() {
        _uiState.update { state ->
            state.copy(dialog = Dialog.None)
        }
    }
}