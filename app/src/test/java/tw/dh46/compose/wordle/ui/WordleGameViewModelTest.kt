package tw.dh46.compose.wordle.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import tw.dh46.compose.wordle.data.model.LetterState
import tw.dh46.compose.wordle.data.repository.WordRepository

/**
*  Created by danielhuang on 2025/3/6
*/
class WordleGameViewModelTest {

    private val wordList = listOf("HELLO", "WORLD")

    private val fakeRepository = object : WordRepository {
        override fun getRandomWord(): String {
            return wordList[1]
        }

        override fun isValidWord(userWord: String): Boolean {
            return wordList.contains(userWord)
        }
    }

    private val viewModel = WordleGameViewModel(fakeRepository)

    // ----------------------- onKeyPressed -----------------------

    @Test
    fun `onKeyPressed when currentGuess is not full should add letter to currentGuess`() {
        // Arrange

        // Act
        viewModel.onKeyPressed('L')

        // Assert
        assertEquals("L", viewModel.gameState.value.currentGuess)
    }

    @Test
    fun `onKeyPressed when currentGuess is full should not add letter to currentGuess`() {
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

        // Act
        viewModel.onDelete()

        // Assert
        assertEquals("", viewModel.gameState.value.currentGuess)
    }

    // ----------------------- onSubmit -----------------------

    @Test
    fun `onSubmit when currentGuess is empty should not do anything`() {
        // Arrange

        // Act
        viewModel.onSubmit()

        // Assert
        assertEquals("", viewModel.gameState.value.currentGuess)
        assertEquals(0, viewModel.gameState.value.currentRow)
    }

    @Test
    fun `onSubmit when currentGuess is less than 5 should not do anything`() {
        // Arrange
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
        viewModel.onKeyPressed('W')
        viewModel.onKeyPressed('O')
        viewModel.onKeyPressed('R')
        viewModel.onKeyPressed('L')
        viewModel.onKeyPressed('D')

        viewModel.onSubmit()

        assertTrue("isWin is false",viewModel.gameState.value.isWin)

        viewModel.gameState.value.guessesWords[viewModel.gameState.value.currentRow].letters.forEach {
            assertEquals(LetterState.CORRECT, it.state)
        }
    }

    @Test
    fun `onSubmit when currentGuess is in wordList but not match targetWord should update guessesWords and currentRow`() {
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
        assertEquals(LetterState.PRESENT, word.letters[2].state)
        assertEquals(LetterState.CORRECT, word.letters[3].state)
        assertEquals(LetterState.PRESENT, word.letters[4].state)
    }
}