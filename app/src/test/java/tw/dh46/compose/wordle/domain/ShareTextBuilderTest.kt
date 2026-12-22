package tw.dh46.compose.wordle.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import tw.dh46.compose.wordle.domain.model.GameState

class ShareTextBuilderTest {

    private fun play(target: String, vararg guesses: String): GameState {
        return guesses.fold(GameState(targetWord = target)) { state, guess ->
            val result = WordleEngine.submit(state.copy(currentGuess = guess)) { true }
            (result as SubmitResult.Success).gameState
        }
    }

    @Test
    fun `won game shows attempts and one emoji row per guess`() {
        val state = play("WORLD", "HELLO", "WORLD")

        assertEquals(
            "Wordle 2/6\n\n⬛⬛⬛🟩🟨\n🟩🟩🟩🟩🟩",
            buildShareText("Wordle", state)
        )
    }

    @Test
    fun `game won on final attempt shows six of six`() {
        val state = play("WORLD", "HELLO", "HELLO", "HELLO", "HELLO", "HELLO", "WORLD")

        assertEquals("Wordle 6/6", buildShareText("Wordle", state).lines().first())
    }

    @Test
    fun `lost game shows X and all six rows`() {
        val state = play("WORLD", "HELLO", "HELLO", "HELLO", "HELLO", "HELLO", "HELLO")

        val lines = buildShareText("Wordle", state).lines()

        assertEquals("Wordle X/6", lines.first())
        assertEquals(List(6) { "⬛⬛⬛🟩🟨" }, lines.drop(2))
    }

    @Test
    fun `share text does not reveal target or guesses`() {
        val state = play("WORLD", "HELLO", "WORLD")

        val text = buildShareText("Wordle", state)

        assertFalse(text.contains("WORLD"))
        assertFalse(text.contains("HELLO"))
    }
}
