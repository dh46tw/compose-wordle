package tw.dh46.compose.wordle.domain

import org.junit.Assert
import org.junit.Test
import tw.dh46.compose.wordle.domain.model.GameState
import tw.dh46.compose.wordle.domain.model.GameStatus
import tw.dh46.compose.wordle.domain.model.LetterState
import tw.dh46.compose.wordle.domain.model.Word

/**
 *  Created by danielhuang on 2026/12/21
 */
class WordleEngineTest {

    @Test
    fun `submit is ignored when game is finished`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.WON,
            currentGuess = "HELLO"
        )

        val result = WordleEngine.submit(state) { true }

        Assert.assertEquals(SubmitResult.GameAlreadyFinished, result)
    }

    @Test
    fun `submit rejects guess longer than five letters`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "ABCDEF"
        )

        val result = WordleEngine.submit(state) { true }
        Assert.assertEquals(SubmitResult.InvalidWordLength, result)
    }

    @Test
    fun `submit rejects guess shorter than five letters`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "WOR"
        )

        val result = WordleEngine.submit(state) { true }
        Assert.assertEquals(SubmitResult.InvalidWordLength, result)
    }

    @Test
    fun `submit rejects guess not in word list`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "APPLE"
        )

        val result = WordleEngine.submit(state) { false }
        Assert.assertEquals(SubmitResult.NotInWordList, result)
    }

    @Test
    fun `submit advances to next row and clears input`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "AAAAA",
            guessedWords = createGuessedWords(2, "BBBBB")
        )

        val resultState = submitSuccess(state)

        val expectedGuess = ""
        val expectedAttempts = 3

        Assert.assertEquals(expectedGuess, resultState.currentGuess)
        Assert.assertEquals(expectedAttempts, resultState.guessedWords.size)
        Assert.assertEquals("AAAAA", resultState.guessedWords[2].getWord())
    }

    @Test
    fun `submit marks letter in right position as correct`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "HXXXX"
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(states("G...."), resultState.rowStates(0))
    }

    @Test
    fun `submit marks letter in wrong position as present`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "XHXXX"
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(states(".Y..."), resultState.rowStates(0))
    }

    @Test
    fun `submit marks letter not in target as absent`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "XXXXX"
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(states("....."), resultState.rowStates(0))
    }

    @Test
    fun `submit marks repeated letter only as many times as in target`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "LLLLL"
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(states("..GG."), resultState.rowStates(0))
    }

    //--------------------------- Keyboard ------------------------------

    @Test
    fun `submit upgrades keyboard key from present to correct`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "XEXXX",
            keyboardState = keyboardWith('E' to LetterState.PRESENT)
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(
            keyboardWith('E' to LetterState.CORRECT, 'X' to LetterState.ABSENT),
            resultState.keyboardState
        )
    }

    @Test
    fun `submit never downgrade a correct keyboard key`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "EXXXX",
            keyboardState = keyboardWith('E' to LetterState.CORRECT)
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(
            keyboardWith('E' to LetterState.CORRECT, 'X' to LetterState.ABSENT),
            resultState.keyboardState
        )
    }

    @Test
    fun `submit keeps highest state for letter repeated in one guess`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "SHELL"
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(
            keyboardWith(
                'S' to LetterState.ABSENT,
                'H' to LetterState.PRESENT,
                'E' to LetterState.PRESENT,
                'L' to LetterState.CORRECT
            ),
            resultState.keyboardState
        )
    }

    //--------------------------- GameStatus ------------------------------

    @Test
    fun `submit keeps game in progress after fifth wrong guess`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "WORLD",
            guessedWords = createGuessedWords(4, "WORLD")
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(GameStatus.IN_PROGRESS, resultState.status)
    }

    @Test
    fun `submit loses game after sixth wrong guess`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "WORLD",
            guessedWords = createGuessedWords(5, "WORLD")
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(GameStatus.LOST, resultState.status)
    }

    @Test
    fun `submit wins game when sixth guess is correct`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "HELLO",
            guessedWords = createGuessedWords(5, "WORLD")
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(GameStatus.WON, resultState.status)
    }

    @Test
    fun `submit wins game when guess matches target`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "HELLO",
        )

        val resultState = submitSuccess(state)
        Assert.assertEquals(GameStatus.WON, resultState.status)
    }

    //--------------------------- type ------------------------------

    @Test
    fun `type is ignored when game is finished`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.WON,
            currentGuess = "HELLO"
        )

        val newState = WordleEngine.type(state, 'A')
        Assert.assertEquals("HELLO", newState.currentGuess)
    }

    @Test
    fun `type updates guess word when game in progress and current guess not complete`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "HEL"
        )

        val newState = WordleEngine.type(state, 'L')

        Assert.assertEquals("HELL", newState.currentGuess)
    }

    //--------------------------- delete ------------------------------

    @Test
    fun `delete is ignored when game in progress and current guess is empty`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = ""
        )

        val newState = WordleEngine.delete(state)

        Assert.assertEquals("", newState.currentGuess)
    }

    @Test
    fun `delete removes last char when game in progress`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.IN_PROGRESS,
            currentGuess = "HE"
        )

        val newState = WordleEngine.delete(state)

        Assert.assertEquals("H", newState.currentGuess)
    }

    @Test
    fun `delete is ignored when game is finished`() {
        val state = GameState(
            targetWord = "HELLO",
            status = GameStatus.LOST,
            currentGuess = "WORLD"
        )

        val newState = WordleEngine.delete(state)

        Assert.assertEquals("WORLD", newState.currentGuess)
    }

    // ------------------------ restore --------------------------

    @Test
    fun `restore returns empty state with target when no guesses`() {
        val restored = WordleEngine.restore("HELLO", emptyList())

        Assert.assertEquals(GameState("HELLO"), restored)
    }

    @Test
    fun `restore returns in progress state when game is in progress`() {
        val initState = GameState(targetWord = "WORLD")
        val first = submitSuccess(typeIn("HELLO", initState))
        val second = submitSuccess(typeIn("LUNAR", first))

        val restored = WordleEngine.restore(
            target = second.targetWord,
            guesses = second.guessedWords.map { it.getWord() }
        )

        Assert.assertEquals(second, restored)
    }

    @Test
    fun `restore returns won state when game was won at last row`() {
        var state = GameState(targetWord = "WORLD")

        repeat(5) {
            state = submitSuccess(typeIn("HELLO", state))
        }

        state = submitSuccess(typeIn("WORLD", state))

        val restored = WordleEngine.restore(
            target = state.targetWord,
            guesses = state.guessedWords.map { it.getWord() }
        )

        Assert.assertEquals(state, restored)
        Assert.assertEquals(GameStatus.WON, restored.status)
    }

    @Test
    fun `restore returns lost state when game was lost at last row`() {
        var state = GameState(targetWord = "WORLD")

        repeat(6) {
            state = submitSuccess(typeIn("HELLO", state))
        }

        val restored = WordleEngine.restore(
            target = state.targetWord,
            guesses = state.guessedWords.map { it.getWord() }
        )

        Assert.assertEquals(state, restored)
        Assert.assertEquals(GameStatus.LOST, restored.status)
    }

    // ------------------------ helper methods --------------------------

    private fun typeIn(word: String, gameState: GameState): GameState {
        var state = gameState
        word.forEach {
            state = WordleEngine.type(state, it)
        }
        return state
    }

    private fun createGuessedWords(times: Int, guess: String): List<Word> {
        return List(times) { Word(guess) }
    }

    /**
     * 將測試用字串轉換為 domain model
     *
     * @param pattern
     * @return the letter states
     * @throws IllegalArgumentException
     */
    private fun states(pattern: String): List<LetterState> {
        return pattern.map {
            when (it) {
                'G' -> LetterState.CORRECT
                'Y' -> LetterState.PRESENT
                '.' -> LetterState.ABSENT
                else -> {
                    throw IllegalArgumentException("Invalid pattern char '$it' in \"$pattern\"")
                }
            }
        }
    }

    /**
     * 執行 submit，isInWordList 一律回傳 true，並取出 Success 裡的 gameState
     *
     * @param state
     * @return the game state
     */
    private fun submitSuccess(state: GameState): GameState {
        val result = WordleEngine.submit(state) { true }

        return when (result) {
            is SubmitResult.Success -> result.gameState
            else -> {
                throw AssertionError("Expected Success but was $result")
            }
        }
    }

    /**
     * 取出指定列每個字母的狀態，和 states() 的結果比對
     *
     * @param row
     * @return the letter states
     */
    private fun GameState.rowStates(row: Int): List<LetterState> {
        return this.guessedWords[row].letters.map {
            it.state
        }
    }

    private fun keyboardWith(vararg overrides: Pair<Char, LetterState>): Map<Char, LetterState> {
        return GameState().keyboardState + overrides
    }
}