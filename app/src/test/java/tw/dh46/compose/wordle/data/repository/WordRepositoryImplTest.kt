package tw.dh46.compose.wordle.data.repository

import org.junit.Before
import org.junit.Test
import tw.dh46.compose.wordle.data.source.WordSource

/**
 *  Created by danielhuang on 2025/3/5
 */
class WordRepositoryImplTest {


    private fun getWordSource(): WordSource {
        return object : WordSource {
            override fun getWords(): List<String> {
                return listOf("HELLO", "WORLD")
            }
        }
    }

    @Test
    fun `getRandomWord should not be empty`() {
        // Arrange
        val wordSource = getWordSource()
        val repository = WordRepositoryImpl(wordSource)

        // Act
        val word = repository.getRandomWord()

        // Assert
        assert(word.isNotEmpty())
    }
}