package tw.dh46.compose.wordle.domain

import tw.dh46.compose.wordle.domain.model.GameState
import tw.dh46.compose.wordle.domain.model.GameStatus
import tw.dh46.compose.wordle.domain.model.Letter
import tw.dh46.compose.wordle.domain.model.LetterState
import tw.dh46.compose.wordle.domain.model.Word

/**
 *  Created by danielhuang on 2026/12/18
 */
object WordleEngine {

    fun type(gameState: GameState, letter: Char): GameState {
        if (gameState.isFinished) return gameState

        val currentGuess = gameState.currentGuess
        if (currentGuess.length == GameState.LETTER_COUNT) {
            return gameState
        }

        return gameState.copy(
            currentGuess = currentGuess + letter
        )
    }

    fun delete(gameState: GameState): GameState {
        if (gameState.isFinished) return gameState

        if (gameState.currentGuess.isEmpty()) return gameState

        return gameState.copy(
            currentGuess = gameState.currentGuess.dropLast(1)
        )
    }

    fun submit(gameState: GameState, isInWordList: (String) -> Boolean): SubmitResult {
        if (gameState.isFinished) return SubmitResult.GameAlreadyFinished

        val currentGuess = gameState.currentGuess
        if (currentGuess.length != GameState.LETTER_COUNT) return SubmitResult.InvalidWordLength

        if (!isInWordList(currentGuess)) return SubmitResult.NotInWordList

        val guessWord = convertGuessWord(currentGuess, gameState.targetWord)
        val newGuessWords = gameState.guessedWords + guessWord

        val draftKeyboard = updateKeyboardState(
            guessWord,
            gameState.keyboardState
        )

        return SubmitResult.Success(
            gameState.copy(
                currentGuess = "",
                guessedWords = newGuessWords,
                keyboardState = draftKeyboard,
                status = resolveGameStatus(
                    guess = currentGuess,
                    target = gameState.targetWord,
                    attempts = newGuessWords.size
                )
            )
        )
    }

    fun restore(target: String, guesses: List<String>): GameState {
        return guesses.fold(GameState(targetWord = target)) { state, guess ->
            val submitResult = submit(state.copy(currentGuess = guess)) { true }
            when (submitResult) {
                is SubmitResult.Success -> {
                    submitResult.gameState
                }
                else -> {
                    state
                }
            }
        }
    }

    // ---------------------------------------------------

    private fun resolveGameStatus(
        guess: String,
        target: String,
        attempts: Int
    ): GameStatus {
        return when {
            guess == target -> GameStatus.WON
            attempts < GameState.MAX_ATTEMPTS -> GameStatus.IN_PROGRESS
            else -> GameStatus.LOST
        }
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

    private fun updateKeyboardState(
        guessWord: Word,
        keyboardState: Map<Char, LetterState>
    ): Map<Char, LetterState> {
        val draftKeyboard = keyboardState.toMutableMap()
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


}

sealed interface SubmitResult {
    data object GameAlreadyFinished : SubmitResult
    data object InvalidWordLength : SubmitResult
    data object NotInWordList : SubmitResult
    data class Success(val gameState: GameState) : SubmitResult
}