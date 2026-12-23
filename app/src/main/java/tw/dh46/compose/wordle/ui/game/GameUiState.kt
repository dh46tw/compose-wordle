package tw.dh46.compose.wordle.ui.game

import tw.dh46.compose.wordle.domain.model.GameState

/**
 *  Created by danielhuang on 2026/12/18
 */
data class GameUiState(
    val gameState: GameState,
    val dialog: Dialog = Dialog.None,
    val isLoading: Boolean = true,
)

sealed interface Dialog {
    object None: Dialog
    data class Result(val showShareUi: Boolean): Dialog
}

sealed interface GameEvent {
    data object NotEnoughLetters: GameEvent
    data object NotInWordList: GameEvent
}
