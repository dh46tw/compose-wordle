package tw.dh46.compose.wordle.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import tw.dh46.compose.wordle.data.model.GameState
import tw.dh46.compose.wordle.data.model.Word
import tw.dh46.compose.wordle.data.repository.WordRepository
import javax.inject.Inject

/**
 *  Created by danielhuang on 2025/3/6
 */
@HiltViewModel
class WordleGameViewModel @Inject constructor(
    repository: WordRepository
) : ViewModel() {

    private val _gameState = MutableStateFlow(GameState(
        targetWord = repository.getRandomWord(),
        guessesWords = List(6) { Word(5) }
    ))
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    fun onKeyPressed(letter: Char) {
        TODO("Not yet implemented")
    }

    fun onDelete() {
        TODO("Not yet implemented")
    }

    fun onSubmit() {
        TODO("Not yet implemented")
    }
}