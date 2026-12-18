package tw.dh46.compose.wordle.ui

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import tw.dh46.compose.wordle.MainDispatcherRule
import tw.dh46.compose.wordle.data.model.GameStatistics
import tw.dh46.compose.wordle.data.model.LetterState
import tw.dh46.compose.wordle.data.repository.GameStatisticRepository
import tw.dh46.compose.wordle.data.repository.WordRepository
import tw.dh46.compose.wordle.ui.game.Dialog
import tw.dh46.compose.wordle.ui.game.WordleGameViewModel

/**
 *  Created by danielhuang on 2025/3/6
 */
class WordleGameViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun initViewModel(
        targetWord: String,
        wordList: List<String> = listOf("HELLO", "WORLD")
    ): WordleGameViewModel {
        val fakeRepository = object : WordRepository {
            override fun getRandomWord(): String {
                return targetWord
            }

            override fun isValidWord(userWord: String): Boolean {
                return wordList.contains(userWord)
            }
        }

        val fakeStatisticRepository = object : GameStatisticRepository {
            override fun getGameStatistics(): Flow<GameStatistics> {
                return MutableStateFlow(GameStatistics())
            }

            override suspend fun updateGameStatics(gameStatistics: GameStatistics) {}
        }

        return WordleGameViewModel(fakeRepository, fakeStatisticRepository)
    }

    private fun WordleGameViewModel.typeIn(word: String) {
        word.forEach {
            onKeyPressed(it)
        }
    }

    // ----------------------- onKeyPressed -----------------------

    @Test
    fun `onKeyPressed when currentGuess is not full should add letter to currentGuess`() {
        // Arrange
        val viewModel = initViewModel("WORLD")

        // Act
        viewModel.onKeyPressed('L')

        // Assert
        assertEquals("L", viewModel.gameState.value.gameState.currentGuess)
    }

    @Test
    fun `onKeyPressed when currentGuess is full should not add letter to currentGuess`() {
        val viewModel = initViewModel("WORLD")

        viewModel.typeIn("HHHHHL")

        assertEquals("HHHHH", viewModel.gameState.value.gameState.currentGuess)
    }

    // ----------------------- onDelete -----------------------

    @Test
    fun `onDelete when currentGuess is not empty should remove last letter`() {
        // Arrange
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("HE")

        // Act
        viewModel.onDelete()

        // Assert
        assertEquals("H", viewModel.gameState.value.gameState.currentGuess)
    }

    @Test
    fun `onDelete when currentGuess is empty should not remove any letter`() {
        // Arrange
        val viewModel = initViewModel("WORLD")
        // Act
        viewModel.onDelete()

        // Assert
        assertEquals("", viewModel.gameState.value.gameState.currentGuess)
    }

    // ----------------------- onSubmit -----------------------

    @Test
    fun `onSubmit when currentGuess is empty should not do anything`() {
        // Arrange
        val viewModel = initViewModel("WORLD")

        // Act
        viewModel.onSubmit()

        // Assert
        assertEquals("", viewModel.gameState.value.gameState.currentGuess)
        assertEquals(0, viewModel.gameState.value.gameState.currentRow)
    }

    @Test
    fun `onSubmit when currentGuess is less than 5 should not do anything`() {
        // Arrange
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("HE")

        // Act
        viewModel.onSubmit()

        // Assert
        assertEquals("HE", viewModel.gameState.value.gameState.currentGuess)
        assertEquals(0, viewModel.gameState.value.gameState.currentRow)
    }

    @Test
    fun `onSubmit when currentGuess is not in word lists should do nothing`() {
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("NIGHT")

        viewModel.onSubmit()

        assertEquals("NIGHT", viewModel.gameState.value.gameState.currentGuess)
        assertEquals(0, viewModel.gameState.value.gameState.currentRow)
    }

    @Test
    fun `onSubmit when currentGuess matches targetWord should finishGame and letter state all equal to correct`() {
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("WORLD")

        viewModel.onSubmit()

        val gameState = viewModel.gameState.value.gameState
        assertTrue("isWin is false", gameState.isWin)

        val lastGuessIndex = gameState.currentRow - 1
        val lastGuess = gameState.guessesWords[lastGuessIndex]
        lastGuess.letters.forEach {
            assertEquals(LetterState.CORRECT, it.state)
        }

        assertTrue(gameState.isFinished)
    }

    @Test
    fun `onSubmit when guess has duplicate letters but targetWord has only one should mark only one instance`() {
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("HELLO")

        viewModel.onSubmit()

        assertEquals("", viewModel.gameState.value.gameState.currentGuess)
        assertEquals(1, viewModel.gameState.value.gameState.currentRow)

        val word = viewModel.gameState.value.gameState.guessesWords[0]
        assertEquals("HELLO", word.getWord())

        assertEquals(LetterState.ABSENT, word.letters[0].state)
        assertEquals(LetterState.ABSENT, word.letters[1].state)
        assertEquals(LetterState.ABSENT, word.letters[2].state)
        assertEquals(LetterState.CORRECT, word.letters[3].state)
        assertEquals(LetterState.PRESENT, word.letters[4].state)
    }

    @Test
    fun `onSubmit when targetWord has duplicate letters should mark all matching instances correctly`() {
        val viewModel = initViewModel("HELLO")
        viewModel.typeIn("WORLD")

        viewModel.onSubmit()

        assertEquals("", viewModel.gameState.value.gameState.currentGuess)
        assertEquals(1, viewModel.gameState.value.gameState.currentRow)

        val word = viewModel.gameState.value.gameState.guessesWords[0]
        assertEquals("WORLD", word.getWord())

        assertEquals(LetterState.ABSENT, word.letters[0].state)
        assertEquals(LetterState.PRESENT, word.letters[1].state)
        assertEquals(LetterState.ABSENT, word.letters[2].state)
        assertEquals(LetterState.CORRECT, word.letters[3].state)
        assertEquals(LetterState.ABSENT, word.letters[4].state)
    }

    @Test
    fun `onSubmit when game is in final row and mismatched should set isWin to false`() {
        // Arrange
        val viewModel = initViewModel("APPLE")

        // Act
        for (i in 0 until 6) {
            viewModel.typeIn("HELLO")
            viewModel.onSubmit()
        }

        // Assert
        val gameState = viewModel.gameState.value.gameState
        assertFalse(gameState.isWin)
        assertTrue(gameState.isFinished)
    }

    // ----------------------- updateKeyboardState -----------------------

    @Test
    fun `init game all keyboard state should be UNUSED`() {
        // Arrange
        val viewModel = initViewModel("WORLD")

        // Assert
        viewModel.gameState.value.gameState.keyboardState.forEach { (c, letterState) ->
            assertEquals(LetterState.UNUSED, letterState)
        }
    }

    @Test
    fun `onSubmit no letter in target word should update guess letter keyboard state with absent`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "FJINK"))

        // Act
        viewModel.typeIn("FJINK")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['F'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['J'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['I'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['N'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['K'])

        assertEquals(LetterState.UNUSED, viewModel.gameState.value.gameState.keyboardState['W'])
    }

    @Test
    fun `onSubmit correct should update keyboard correct states`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "FJINK"))

        // Act
        viewModel.typeIn("WORLD")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['W'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['O'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['R'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['L'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['D'])
    }

    @Test
    fun `onSubmit guess with mixed letter matches should update guess letter keyboard state with absent, present and correct`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "HELLO"))

        // Act
        viewModel.typeIn("HELLO")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['H'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['E'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['L'])
        assertEquals(LetterState.PRESENT, viewModel.gameState.value.gameState.keyboardState['O'])
    }

    @Test
    fun `onSubmit subsequent guess with upgraded letter states should update guess letter keyboard state with best state`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "HELLO", "WORMS"))

        // Act
        viewModel.typeIn("HELLO")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['H'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['E'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['L'])
        assertEquals(LetterState.PRESENT, viewModel.gameState.value.gameState.keyboardState['O'])

        // Act
        viewModel.typeIn("WORMS")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['H'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['E'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['M'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['S'])

        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['W'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['O'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['R'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['L'])
    }

    @Test
    fun `onSubmit guess with duplicate letters should update guess letter keyboard state with aggregated best state`() {
        // Arrange
        val viewModel = initViewModel("APPLE", listOf("APPLE", "ALLEY", "WORMS"))

        // Act
        viewModel.typeIn("ALLEY")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.gameState.keyboardState['A'])
        assertEquals(LetterState.PRESENT, viewModel.gameState.value.gameState.keyboardState['L'])
        assertEquals(LetterState.PRESENT, viewModel.gameState.value.gameState.keyboardState['E'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.gameState.keyboardState['Y'])
    }

    // ----------------------- restartGame -----------------------

    @Test
    fun `restartGame should reset game state and clear dialog`() {
        // Arrange
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("HELLO")
        viewModel.onSubmit()

        // Act
        viewModel.restartGame()

        // Assert
        val gameState = viewModel.gameState.value.gameState
        assertEquals("", gameState.currentGuess)
        assertEquals(0, gameState.currentRow)
        assertFalse(gameState.isWin)
        assertFalse(gameState.isFinished)

        gameState.keyboardState.forEach { c, letterState ->
            assertEquals(LetterState.UNUSED, letterState)
        }
        assertEquals(Dialog.None, viewModel.gameState.value.dialog)
    }
}