package tw.dh46.compose.wordle.data.repository

import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import tw.dh46.compose.wordle.data.source.WordSource
import kotlin.test.assertFailsWith

/**
 *  Created by danielhuang on 2025/3/5
 */
class WordRepositoryImplTest {

    private lateinit var repository: WordRepository

    @Before
    fun setup() {
        val wordsSource = createFakeSource(hashSetOf("HELLO","WORLD"))
        repository = WordRepositoryImpl(wordsSource)
    }

    @Test
    fun `getRandomWord should not be empty`() = runTest {
        // Act
        val word = repository.getRandomWord()

        // Assert
        Assert.assertTrue(word.isNotEmpty())
    }

    @Test
    fun `getRandomWord should return word from source`() = runTest {
        // Arrange
        val wordSource = createFakeSource(hashSetOf(
            "HELLO",
            "WORLD"
        ))
        val repository = WordRepositoryImpl(wordSource)

        // Act
        val word = repository.getRandomWord()

        // Assert
        Assert.assertTrue(word in wordSource.getWords())
    }

    @Test
    fun `getRandomWord should throw exception when source is empty`() = runTest {
        // Arrange
        val wordSource = createFakeSource(hashSetOf())
        val repository = WordRepositoryImpl(wordSource)

        // Act
        assertFailsWith<NoSuchElementException> {
            repository.getRandomWord()
        }
    }

    // ---------------------------------------------------

    @Test
    fun `isValidWord should return true if word is in source`() = runTest {
        // Assert
        val result = repository.isValidWord("HELLO")

        // Assert
        Assert.assertTrue(result)
    }

    @Test
    fun `isValidWord should return false if word is not in source`() = runTest {
        // Assert
        val result = repository.isValidWord("AAAAA")

        // Assert
        assertFalse(result)
    }

    @Test
    fun `isValidWord should return false if word is empty`() = runTest {
        // Assert
        val result = repository.isValidWord("")

        // Assert
        assertFalse(result)
    }

    @Test
    fun `isValidWord is not case sensitive`() = runTest {
        // Assert
        val result = repository.isValidWord("hello")

        // Assert
        Assert.assertTrue(result)
    }

    // ---------------------- helpers ---------------------

    private fun createFakeSource(
        wordSet: HashSet<String>
    ): WordSource {
        return object : WordSource {
            override suspend fun getWords(): HashSet<String> {
                return wordSet
            }
        }
    }
}