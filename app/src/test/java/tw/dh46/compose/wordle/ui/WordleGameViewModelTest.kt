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

    // ----------------------- onKeyPressed -----------------------

    @Test
    fun `onKeyPressed when currentGuess is not full should add letter to currentGuess`() {
        // Arrange
        val viewModel = initViewModel("WORLD")

        // Act
        viewModel.onKeyPressed('L')

        // Assert
        assertEquals("L", viewModel.gameState.value.currentGuess)
    }

    @Test
    fun `onKeyPressed when currentGuess is full should not add letter to currentGuess`() {
        val viewModel = initViewModel("WORLD")

        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('L')

        assertEquals("HHHHH", viewModel.gameState.value.currentGuess)
    }

    // ----------------------- onDelete -----------------------

    @Test
    fun `onDelete when currentGuess is not empty should remove last letter`() {
        // Arrange
        val viewModel = initViewModel("WORLD")
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('E')

        // Act
        viewModel.onDelete()

        // Assert
        assertEquals("H", viewModel.gameState.value.currentGuess)
    }

    @Test
    fun `onDelete when currentGuess is empty should not remove any letter`() {
        // Arrange
        val viewModel = initViewModel("WORLD")
        // Act
        viewModel.onDelete()

        // Assert
        assertEquals("", viewModel.gameState.value.currentGuess)
    }

    // ----------------------- onSubmit -----------------------

    @Test
    fun `onSubmit when currentGuess is empty should not do anything`() {
        // Arrange
        val viewModel = initViewModel("WORLD")

        // Act
        viewModel.onSubmit()

        // Assert
        assertEquals("", viewModel.gameState.value.currentGuess)
        assertEquals(0, viewModel.gameState.value.currentRow)
    }

    @Test
    fun `onSubmit when currentGuess is less than 5 should not do anything`() {
        // Arrange
        val viewModel = initViewModel("WORLD")
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('E')

        // Act
        viewModel.onSubmit()

        // Assert
        assertEquals("HE", viewModel.gameState.value.currentGuess)
        assertEquals(0, viewModel.gameState.value.currentRow)
    }

    @Test
    fun `onSubmit when currentGuess is not in word lists should do nothing`() {
        val viewModel = initViewModel("WORLD")
        viewModel.onKeyPressed('N')
        viewModel.onKeyPressed('I')
        viewModel.onKeyPressed('G')
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('T')

        viewModel.onSubmit()

        assertEquals("NIGHT", viewModel.gameState.value.currentGuess)
        assertEquals(0, viewModel.gameState.value.currentRow)
    }

    @Test
    fun `onSubmit when currentGuess matches targetWord should finishGame and letter state all equal to correct`() {
        val viewModel = initViewModel("WORLD")
        viewModel.onKeyPressed('W')
        viewModel.onKeyPressed('O')
        viewModel.onKeyPressed('R')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('D')

        viewModel.onSubmit()

        val gameState = viewModel.gameState.value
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
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('E')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('O')

        viewModel.onSubmit()

        assertEquals("", viewModel.gameState.value.currentGuess)
        assertEquals(1, viewModel.gameState.value.currentRow)

        val word = viewModel.gameState.value.guessesWords[0]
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
        viewModel.onKeyPressed('W')
        viewModel.onKeyPressed('O')
        viewModel.onKeyPressed('R')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('D')

        viewModel.onSubmit()

        assertEquals("", viewModel.gameState.value.currentGuess)
        assertEquals(1, viewModel.gameState.value.currentRow)

        val word = viewModel.gameState.value.guessesWords[0]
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
            viewModel.onKeyPressed('H')
            viewModel.onKeyPressed('E')
            viewModel.onKeyPressed('L')
            viewModel.onKeyPressed('L')
            viewModel.onKeyPressed('O')
            viewModel.onSubmit()
        }

        // Assert
        val gameState = viewModel.gameState.value
        assertFalse(gameState.isWin)
        assertTrue(gameState.isFinished)
    }

    // ----------------------- updateKeyboardState -----------------------

    @Test
    fun `init game all keyboard state should be UNUSED`() {
        // Arrange
        val viewModel = initViewModel("WORLD")

        // Assert
        viewModel.gameState.value.keyboardState.forEach { (c, letterState) ->
            assertEquals(LetterState.UNUSED, letterState)
        }
    }

    @Test
    fun `onSubmit no letter in target word should update guess letter keyboard state with absent`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "FJINK"))

        // Act
        viewModel.onKeyPressed('F')
        viewModel.onKeyPressed('J')
        viewModel.onKeyPressed('I')
        viewModel.onKeyPressed('N')
        viewModel.onKeyPressed('K')
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['F'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['J'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['I'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['N'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['K'])

        assertEquals(LetterState.UNUSED, viewModel.gameState.value.keyboardState['W'])
    }

    @Test
    fun `onSubmit correct should update keyboard correct states`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "FJINK"))

        // Act
        viewModel.onKeyPressed('W')
        viewModel.onKeyPressed('O')
        viewModel.onKeyPressed('R')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('D')
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['W'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['O'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['R'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['L'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['D'])
    }

    @Test
    fun `onSubmit guess with mixed letter matches should update guess letter keyboard state with absent, present and correct`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "HELLO"))

        // Act
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('E')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('O')
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['H'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['E'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['L'])
        assertEquals(LetterState.PRESENT, viewModel.gameState.value.keyboardState['O'])
    }

    @Test
    fun `onSubmit subsequent guess with upgraded letter states should update guess letter keyboard state with best state`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "HELLO", "WORMS"))

        // Act
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('E')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('O')
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['H'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['E'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['L'])
        assertEquals(LetterState.PRESENT, viewModel.gameState.value.keyboardState['O'])

        // Act
        viewModel.onKeyPressed('W')
        viewModel.onKeyPressed('O')
        viewModel.onKeyPressed('R')
        viewModel.onKeyPressed('M')
        viewModel.onKeyPressed('S')
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['H'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['E'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['M'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['S'])

        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['W'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['O'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['R'])
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['L'])
    }

    @Test
    fun `onSubmit guess with duplicate letters should update guess letter keyboard state with aggregated best state`() {
        // Arrange
        val viewModel = initViewModel("APPLE", listOf("APPLE", "ALLEY", "WORMS"))

        // Act
        viewModel.onKeyPressed('A')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('E')
        viewModel.onKeyPressed('Y')
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.CORRECT, viewModel.gameState.value.keyboardState['A'])
        assertEquals(LetterState.PRESENT, viewModel.gameState.value.keyboardState['L'])
        assertEquals(LetterState.PRESENT, viewModel.gameState.value.keyboardState['E'])
        assertEquals(LetterState.ABSENT, viewModel.gameState.value.keyboardState['Y'])
    }

    // ----------------------- restartGame -----------------------

    @Test
    fun `restartGame should reset game state`() {
        // Arrange
        val viewModel = initViewModel("WORLD")
        viewModel.onKeyPressed('H')
        viewModel.onKeyPressed('E')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('O')
        viewModel.onSubmit()

        // Act
        viewModel.restartGame()

        // Assert
        val gameState = viewModel.gameState.value
        assertEquals("", gameState.currentGuess)
        assertEquals(0, gameState.currentRow)
        assertFalse(gameState.isWin)
        assertFalse(gameState.isFinished)

        gameState.keyboardState.forEach { c, letterState ->
            assertEquals(LetterState.UNUSED, letterState)
        }
    }
}