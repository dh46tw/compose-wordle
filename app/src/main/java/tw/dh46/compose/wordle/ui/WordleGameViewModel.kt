package tw.dh46.compose.wordle.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tw.dh46.compose.wordle.data.model.GameState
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

        // 完全正確
        if (currentGuess == currentState.targetWord) {
            val guessesWords =
                currentState.guessesWords.toMutableList()

            guessesWords[currentState.currentRow] = convertGuessWord(currentGuess, currentState.targetWord)

            _gameState.update { state ->
                state.copy(
                    isWin = true,
                    guessesWords = guessesWords
                )
            }
        } else if (repository.isValidWord(currentGuess)) {
            val guessesWords = currentState.guessesWords.toMutableList()

            guessesWords[currentState.currentRow] = convertGuessWord(currentGuess, currentState.targetWord)

            _gameState.update { state ->
                state.copy(
                    currentRow = state.currentRow + 1,
                    currentGuess = "",
                    guessesWords = guessesWords
                )
            }
        }
    }

    private fun convertGuessWord(currentGuess: String, targetWord: String): Word {
        val targetChars = targetWord.toCharArray()

        val letters = currentGuess.toCharArray()
            .mapIndexed { index, char ->
                val state = mapLetterState(targetChars, char, index)
                Letter(char, state)
            }.toList()

        return Word(letters)
    }

    private fun mapLetterState(
        targetChars: CharArray,
        char: Char,
        index: Int
    ) = if (targetChars.contains(char)) {
        if (targetChars[index] == char) {
            LetterState.CORRECT
        } else {
            LetterState.PRESENT
        }
    } else {
        LetterState.ABSENT
    }
}