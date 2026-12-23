package tw.dh46.compose.wordle.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tw.dh46.compose.wordle.data.repository.GameStatisticRepository
import tw.dh46.compose.wordle.data.repository.WordRepository
import tw.dh46.compose.wordle.domain.SubmitResult
import tw.dh46.compose.wordle.domain.WordleEngine
import tw.dh46.compose.wordle.domain.model.GameState
import tw.dh46.compose.wordle.domain.model.GameStatistics
import tw.dh46.compose.wordle.domain.model.GameStatus
import javax.inject.Inject

/**
 *  Created by danielhuang on 2025/3/6
 */
@HiltViewModel
class WordleGameViewModel @Inject constructor(
    private val repository: WordRepository,
    private val gameStatisticRepository: GameStatisticRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState(GameState()))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<GameEvent>(Channel.BUFFERED)
    val uiEvent: Flow<GameEvent> = _uiEvent.receiveAsFlow()

    private val _gameStatistics = gameStatisticRepository.getGameStatistics().stateIn(
        viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameStatistics() // 預設值
    )
    val gameStatistics: StateFlow<GameStatistics> = _gameStatistics

    init {
        restartGame()
    }

    fun onKeyPressed(letter: Char) {
        _uiState.update { state ->
            if (state.isLoading) return@update state
            state.copy(gameState = WordleEngine.type(state.gameState, letter))
        }
    }

    fun onDelete() {
        _uiState.update { state ->
            if (state.isLoading) return@update state
            state.copy(gameState = WordleEngine.delete(state.gameState))
        }
    }

    fun onSubmit() {
        viewModelScope.launch {
            if (_uiState.value.isLoading) return@launch

            val currentState = _uiState.value.gameState
            val isInWordList = repository.isValidWord(currentState.currentGuess)
            val result = WordleEngine.submit(
                gameState = currentState,
                isInWordList = { isInWordList }
            )

            when (result) {
                is SubmitResult.Success -> {
                    val newGameState = result.gameState
                    val dialog = if (newGameState.status != GameStatus.IN_PROGRESS) {
                        Dialog.Result(true)
                    } else {
                        Dialog.None
                    }
                    updateGameStatistics(
                        attempts = newGameState.guessedWords.size,
                        status = newGameState.status
                    )
                    _uiState.update { state ->
                        state.copy(
                            gameState = newGameState,
                            dialog = dialog
                        )
                    }
                }

                is SubmitResult.InvalidWordLength -> {
                    _uiEvent.send(GameEvent.NotEnoughLetters)
                }

                is SubmitResult.NotInWordList -> {
                    _uiEvent.send(GameEvent.NotInWordList)
                }
                is SubmitResult.GameAlreadyFinished -> {
                    requestShowStatistics()
                }
            }
        }
    }

    private fun updateGameStatistics(attempts: Int, status: GameStatus) {
        if (status == GameStatus.IN_PROGRESS) return

        viewModelScope.launch {
            gameStatisticRepository.recordGame(attempts, status)
        }
    }

    fun restartGame() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true)
            }
            val targetWord = repository.getRandomWord()
            _uiState.update { state ->
                state.copy(
                    gameState = GameState(targetWord = targetWord),
                    dialog = Dialog.None,
                    isLoading = false
                )
            }
        }
    }

    fun requestShowStatistics() {
        _uiState.update { state ->
            state.copy(dialog = Dialog.Result(state.gameState.isFinished))
        }
    }

    fun clearDialog() {
        _uiState.update { state ->
            state.copy(dialog = Dialog.None)
        }
    }
}