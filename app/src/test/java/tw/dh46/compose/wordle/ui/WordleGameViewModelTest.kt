package tw.dh46.compose.wordle.ui

import org.junit.Assert.assertEquals
import org.junit.Test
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


}