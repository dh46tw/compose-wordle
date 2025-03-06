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

        if (currentGuess == currentState.targetWord) {
            val guessesWords =
                currentState.guessesWords.toMutableList()
            val letterList = currentGuess.toCharArray()
                .map {
                    Letter(it, LetterState.CORRECT)
                }.toList()
            guessesWords[currentState.currentRow] = Word(letters = letterList)

            _gameState.update { state ->
                state.copy(
                    isWin = true,
                    guessesWords = guessesWords
                )
            }
        }
    }
}