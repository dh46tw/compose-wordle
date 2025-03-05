package tw.dh46.compose.wordle.data.repository

import org.junit.Assert
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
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
        Assert.assertTrue(word.isNotEmpty())
    }

    @Test
    fun `getRandomWord should return word from source`() {
        // Arrange
        val wordSource = getWordSource()
        val repository = WordRepositoryImpl(wordSource)

        // Act
        val word = repository.getRandomWord()

        // Assert
        Assert.assertTrue(word in wordSource.getWords())
    }

    @Test
    fun `getRandomWord should throw exception when source is empty`() {
        // Arrange
        val wordSource = object : WordSource {
            override fun getWords(): List<String> {
                return emptyList()
            }
        }
        val repository = WordRepositoryImpl(wordSource)

        // Act
        assertThrows(NoSuchElementException::class.java) {
            repository.getRandomWord()
        }
    }

    // ---------------------------------------------------

    @Test
    fun `isValidWord should return true if word is in source`() {
        // Arrange
        val wordSource = object : WordSource {
            override fun getWords(): List<String> {
                return listOf("HELLO")
            }
        }
        val repository = WordRepositoryImpl(wordSource)

        // Assert
        val result = repository.isValidWord("HELLO")

        // Assert
        Assert.assertTrue(result)
    }

    @Test
    fun `isValidWord should return false if word is not in source`() {
        // Arrange
        val wordSource = object : WordSource {
            override fun getWords(): List<String> {
                return listOf("HELLO")
            }
        }
        val repository = WordRepositoryImpl(wordSource)

        // Assert
        val result = repository.isValidWord("WORLD")

        // Assert
        assertFalse(result)
    }

    @Test
    fun `isValidWord should return false if word is empty`() {
        // Arrange
        val wordSource = object : WordSource {
            override fun getWords(): List<String> {
                return listOf("HELLO")
            }
        }
        val repository = WordRepositoryImpl(wordSource)

        // Assert
        val result = repository.isValidWord("")

        // Assert
        assertFalse(result)
    }

    @Test
    fun `isValidWord is not case sensitive`() {
        // Arrange
        val wordSource = object : WordSource {
            override fun getWords(): List<String> {
                return listOf("HELLO")
            }
        }
        val repository = WordRepositoryImpl(wordSource)

        // Assert
        val result = repository.isValidWord("hello")

        // Assert
        Assert.assertTrue(result)
    }
}