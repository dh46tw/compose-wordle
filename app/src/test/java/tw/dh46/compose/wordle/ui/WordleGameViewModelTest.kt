package tw.dh46.compose.wordle.ui

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import tw.dh46.compose.wordle.MainDispatcherRule
import tw.dh46.compose.wordle.data.repository.GameStatisticRepository
import tw.dh46.compose.wordle.data.repository.WordRepository
import tw.dh46.compose.wordle.domain.model.GameState
import tw.dh46.compose.wordle.domain.model.GameStatistics
import tw.dh46.compose.wordle.domain.model.GameStatus
import tw.dh46.compose.wordle.domain.model.LetterState
import tw.dh46.compose.wordle.ui.game.Dialog
import tw.dh46.compose.wordle.ui.game.GameEvent
import tw.dh46.compose.wordle.ui.game.WordleGameViewModel

/**
 *  Created by danielhuang on 2025/3/6
 */
class WordleGameViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeGameStatisticRepository : GameStatisticRepository {
        private val statistics = MutableStateFlow(GameStatistics())

        var updateCount = 0
            private set

        override fun getGameStatistics(): Flow<GameStatistics> = statistics
        override suspend fun recordGame(
            attempts: Int,
            status: GameStatus
        ) {
            updateCount++
            statistics.value = statistics.value.recordGame(attempts, status)
        }
    }

    private fun initViewModel(
        targetWord: String,
        wordList: List<String> = listOf("HELLO", "WORLD"),
        statisticRepository: GameStatisticRepository = FakeGameStatisticRepository(),
        gate: CompletableDeferred<Unit> = CompletableDeferred(Unit),
        savedStateHandle: SavedStateHandle = SavedStateHandle()
    ): WordleGameViewModel {
        val fakeRepository = object : WordRepository {
            override suspend fun getRandomWord(): String {
                gate.await()
                return targetWord
            }

            override suspend fun isValidWord(userWord: String): Boolean {
                gate.await()
                return wordList.contains(userWord)
            }
        }

        return WordleGameViewModel(
            repository = fakeRepository,
            gameStatisticRepository = statisticRepository,
            stateHandle = savedStateHandle
        )
    }

    private fun WordleGameViewModel.typeIn(word: String) {
        word.forEach {
            onKeyPressed(it)
        }
    }

    private fun createSavedStateHandle(
        target: String? = null, guessedWords: ArrayList<String>? = null
    ): SavedStateHandle {
        val handle = SavedStateHandle()
        if (!target.isNullOrEmpty()) {
            handle[WordleGameViewModel.KEY_TARGET_WORD] = target
        }
        if (!guessedWords.isNullOrEmpty()) {
            handle[WordleGameViewModel.KEY_GUESSED_WORDS] = guessedWords
        }
        return handle
    }

    // ----------------------- onKeyPressed -----------------------

    @Test
    fun `onKeyPressed when currentGuess is not full should add letter to currentGuess`() {
        // Arrange
        val viewModel = initViewModel("WORLD")

        // Act
        viewModel.onKeyPressed('L')

        // Assert
        assertEquals("L", viewModel.uiState.value.gameState.currentGuess)
    }

    @Test
    fun `onKeyPressed when currentGuess is full should not add letter to currentGuess`() {
        val viewModel = initViewModel("WORLD")

        viewModel.typeIn("HHHHHL")

        assertEquals("HHHHH", viewModel.uiState.value.gameState.currentGuess)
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
        assertEquals("H", viewModel.uiState.value.gameState.currentGuess)
    }

    @Test
    fun `onDelete when currentGuess is empty should not remove any letter`() {
        // Arrange
        val viewModel = initViewModel("WORLD")
        // Act
        viewModel.onDelete()

        // Assert
        assertEquals("", viewModel.uiState.value.gameState.currentGuess)
    }

    // ----------------------- onSubmit -----------------------

    @Test
    fun `onSubmit when words are loading, then input should be ignored`() {
        // Arrange
        val gate = CompletableDeferred<Unit>()
        val viewModel = initViewModel("WORLD", gate = gate)

        // Act
        viewModel.typeIn("HELLO")
        viewModel.onSubmit()

        // Assert
        val gameState = viewModel.uiState.value.gameState
        assertEquals("", gameState.currentGuess)
        assertEquals(0, gameState.guessedWords.size)
    }

    @Test
    fun `given user submitted while loading, when words are loaded, then game is winnable`() {
        // Arrange
        val gate = CompletableDeferred<Unit>()
        val viewModel = initViewModel("WORLD", gate = gate)
        viewModel.typeIn("WORLD")
        viewModel.onSubmit()

        // Act
        gate.complete(Unit)
        viewModel.typeIn("WORLD")
        viewModel.onSubmit()

        // Assert
        val gameState = viewModel.uiState.value.gameState
        assertEquals(GameStatus.WON, gameState.status)
    }

    @Test
    fun `onSubmit when currentGuess is empty should not do anything`() {
        // Arrange
        val viewModel = initViewModel("WORLD")

        // Act
        viewModel.onSubmit()

        // Assert
        val gameState = viewModel.uiState.value.gameState
        assertEquals("", gameState.currentGuess)
        assertEquals(0, gameState.guessedWords.size)
    }

    @Test
    fun `onSubmit when guess is valid then should not send GameEvent`() = runTest {
        // Arrange
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("HELLO")

        // Assert
        viewModel.uiEvent.test {
            // Act
            viewModel.onSubmit()
            expectNoEvents()
        }
        val gameState = viewModel.uiState.value.gameState
        assertEquals("HELLO", gameState.guessedWords[0].getWord())
        assertEquals(1, gameState.guessedWords.size)
    }

    @Test
    fun `onSubmit when currentGuess is less than 5 should send NotEnoughLetters event`() =
        runTest {
            // Arrange
            val viewModel = initViewModel("WORLD")
            viewModel.typeIn("HE")

            // Assert
            viewModel.uiEvent.test {
                // Act
                viewModel.onSubmit()
                assertEquals(GameEvent.NotEnoughLetters, awaitItem())
            }
            val gameState = viewModel.uiState.value.gameState
            assertEquals("HE", gameState.currentGuess)
            assertEquals(0, gameState.guessedWords.size)
        }

    @Test
    fun `onSubmit when currentGuess is not in word lists send NotInWordList event`() =
        runTest {
            val viewModel = initViewModel("WORLD")
            viewModel.typeIn("NIGHT")

            viewModel.uiEvent.test {
                viewModel.onSubmit()
                assertEquals(GameEvent.NotInWordList, awaitItem())
            }
            val gameState = viewModel.uiState.value.gameState
            assertEquals("NIGHT", gameState.currentGuess)
            assertEquals(0, gameState.guessedWords.size)
        }

    @Test
    fun `onSubmit when currentGuess matches targetWord should finishGame and letter state all equal to correct`() {
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("WORLD")

        viewModel.onSubmit()

        val gameState = viewModel.uiState.value.gameState
        assertEquals(GameStatus.WON, gameState.status)

        val lastGuess = gameState.guessedWords.last()
        lastGuess.letters.forEach {
            assertEquals(LetterState.CORRECT, it.state)
        }
    }

    @Test
    fun `onSubmit when guess has duplicate letters but targetWord has only one should mark only one instance`() {
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("HELLO")

        viewModel.onSubmit()

        val gameState = viewModel.uiState.value.gameState
        assertEquals("", gameState.currentGuess)
        assertEquals(1, gameState.guessedWords.size)

        val word = gameState.guessedWords[0]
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

        val gameState = viewModel.uiState.value.gameState
        assertEquals("", gameState.currentGuess)
        assertEquals(1, gameState.guessedWords.size)

        val word = gameState.guessedWords[0]
        assertEquals("WORLD", word.getWord())

        assertEquals(LetterState.ABSENT, word.letters[0].state)
        assertEquals(LetterState.PRESENT, word.letters[1].state)
        assertEquals(LetterState.ABSENT, word.letters[2].state)
        assertEquals(LetterState.CORRECT, word.letters[3].state)
        assertEquals(LetterState.ABSENT, word.letters[4].state)
    }

    @Test
    fun `onSubmit when game is in final row and mismatched should set GameStatus to LOST`() {
        // Arrange
        val viewModel = initViewModel("APPLE")

        // Act
        for (i in 0 until 6) {
            viewModel.typeIn("HELLO")
            viewModel.onSubmit()
        }

        // Assert
        val gameState = viewModel.uiState.value.gameState
        assertEquals(GameStatus.LOST, gameState.status)
    }

    @Test
    fun `onSubmit when duplicate guess letter exhausts target count by PRESENT should mark extra instance ABSENT`() {
        val viewModel = initViewModel("APPLE", listOf("APPLE", "ALLEY"))
        viewModel.typeIn("ALLEY")

        viewModel.onSubmit()

        val states = viewModel.uiState.value.gameState.guessedWords[0].letters.map { it.state }
        assertEquals(
            listOf(
                LetterState.CORRECT,
                LetterState.PRESENT,
                LetterState.ABSENT,
                LetterState.PRESENT,
                LetterState.ABSENT,
            ),
            states
        )
    }

    @Test
    fun `onSubmit when guess matches targetWord on final row should set GameStatus to WON`() {
        val viewModel = initViewModel("WORLD")
        repeat(GameState.MAX_ATTEMPTS - 1) {
            viewModel.typeIn("HELLO")
            viewModel.onSubmit()
        }

        viewModel.typeIn("WORLD")
        viewModel.onSubmit()

        val gameState = viewModel.uiState.value.gameState
        assertEquals(GameStatus.WON, gameState.status)
        assertEquals(GameState.MAX_ATTEMPTS, gameState.guessedWords.size)
    }

    @Test
    fun `given GameStatus is IN_PROGRESS, when onSubmit loses on final row, then should update game statistics once`() {
        val fakeStatisticRepository = FakeGameStatisticRepository()
        val viewModel = initViewModel("WORLD", statisticRepository = fakeStatisticRepository)

        repeat(GameState.MAX_ATTEMPTS) {
            viewModel.typeIn("HELLO")
            viewModel.onSubmit()
        }

        assertEquals(GameStatus.LOST, viewModel.uiState.value.gameState.status)
        assertEquals(1, fakeStatisticRepository.updateCount)
    }

    @Test
    fun `given GameStatus is IN_PROGRESS, when WON at first guess, then should update game statistics`() =
        runTest {
            // Arrange
            val fakeGameStatisticRepository = FakeGameStatisticRepository()
            val viewModel =
                initViewModel(
                    targetWord = "HELLO",
                    statisticRepository = fakeGameStatisticRepository
                )
            // Act
            viewModel.typeIn("HELLO")
            viewModel.onSubmit()

            // Assert
            assertEquals(
                listOf(1, 0, 0, 0, 0, 0),
                fakeGameStatisticRepository.getGameStatistics().first().guessDistribution
            )
        }

    @Test
    fun `given GameStatus is IN_PROGRESS, when WON at last guess, then should update game statistics`() =
        runTest {
            // Arrange
            val fakeGameStatisticRepository = FakeGameStatisticRepository()
            val viewModel =
                initViewModel(
                    targetWord = "HELLO",
                    statisticRepository = fakeGameStatisticRepository
                )
            repeat(GameState.MAX_ATTEMPTS - 1) {
                viewModel.typeIn("WORLD")
                viewModel.onSubmit()
            }

            // Act
            viewModel.typeIn("HELLO")
            viewModel.onSubmit()

            // Assert
            assertEquals(
                listOf(0, 0, 0, 0, 0, 1),
                fakeGameStatisticRepository.getGameStatistics().first().guessDistribution
            )
        }

    @Test
    fun `onKeyPressed when game is finished should not add letter to currentGuess`() {
        val viewModel = initViewModel("WORLD")
        viewModel.typeIn("WORLD")
        viewModel.onSubmit()

        viewModel.onKeyPressed('A')

        assertEquals("", viewModel.uiState.value.gameState.currentGuess)
    }

    // ----------------------- updateKeyboardState -----------------------

    @Test
    fun `onSubmit subsequent guess with weaker letter state should not downgrade keyboard state`() {
        val viewModel = initViewModel("WORLD", listOf("WORLD", "HELLO", "LUNAR"))
        viewModel.typeIn("HELLO")
        viewModel.onSubmit()
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['L'])

        viewModel.typeIn("LUNAR")
        viewModel.onSubmit()

        val guessedL = viewModel.uiState.value.gameState.guessedWords[1].letters[0]
        assertEquals(LetterState.PRESENT, guessedL.state)
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['L'])
    }

    @Test
    fun `init game all keyboard state should be UNUSED`() {
        // Arrange
        val viewModel = initViewModel("WORLD")

        // Assert
        viewModel.uiState.value.gameState.keyboardState.forEach { (c, letterState) ->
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
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['F'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['J'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['I'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['N'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['K'])

        assertEquals(LetterState.UNUSED, viewModel.uiState.value.gameState.keyboardState['W'])
    }

    @Test
    fun `onSubmit correct should update keyboard correct states`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "FJINK"))

        // Act
        viewModel.typeIn("WORLD")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['W'])
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['O'])
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['R'])
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['L'])
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['D'])
    }

    @Test
    fun `onSubmit guess with mixed letter matches should update guess letter keyboard state with absent, present and correct`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "HELLO"))

        // Act
        viewModel.typeIn("HELLO")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['H'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['E'])
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['L'])
        assertEquals(LetterState.PRESENT, viewModel.uiState.value.gameState.keyboardState['O'])
    }

    @Test
    fun `onSubmit subsequent guess with upgraded letter states should update guess letter keyboard state with best state`() {
        // Arrange
        val viewModel = initViewModel("WORLD", listOf("WORLD", "HELLO", "WORMS"))

        // Act
        viewModel.typeIn("HELLO")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['H'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['E'])
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['L'])
        assertEquals(LetterState.PRESENT, viewModel.uiState.value.gameState.keyboardState['O'])

        // Act
        viewModel.typeIn("WORMS")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['H'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['E'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['M'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['S'])

        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['W'])
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['O'])
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['R'])
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['L'])
    }

    @Test
    fun `onSubmit guess with duplicate letters should update guess letter keyboard state with aggregated best state`() {
        // Arrange
        val viewModel = initViewModel("APPLE", listOf("APPLE", "ALLEY", "WORMS"))

        // Act
        viewModel.typeIn("ALLEY")
        viewModel.onSubmit()

        // Assert
        assertEquals(LetterState.CORRECT, viewModel.uiState.value.gameState.keyboardState['A'])
        assertEquals(LetterState.PRESENT, viewModel.uiState.value.gameState.keyboardState['L'])
        assertEquals(LetterState.PRESENT, viewModel.uiState.value.gameState.keyboardState['E'])
        assertEquals(LetterState.ABSENT, viewModel.uiState.value.gameState.keyboardState['Y'])
    }

    @Test
    fun `given GameStatus is IN_PROGRESS, when onSubmit with wrong word, then should not update game statistics`() {
        // Arrange
        val fakeStatisticRepository = FakeGameStatisticRepository()
        val viewModel = initViewModel(
            "HELLO",
            statisticRepository = fakeStatisticRepository
        )

        // Act
        viewModel.typeIn("WORLD")
        viewModel.onSubmit()

        // Assert
        val gameState = viewModel.uiState.value.gameState
        assertEquals(1, gameState.guessedWords.size)
        assertEquals(GameStatus.IN_PROGRESS, gameState.status)
        assertEquals(0, fakeStatisticRepository.updateCount)
    }

    @Test
    fun `given GameStatus is IN_PROGRESS, when onSubmit with correct word, then should set GameStatus to WON and update GameStatistics and show result dialog`() {
        // Arrange
        val fakeStatisticRepository = FakeGameStatisticRepository()
        val viewModel = initViewModel(
            "HELLO",
            statisticRepository = fakeStatisticRepository
        )

        // Act
        viewModel.typeIn("HELLO")
        viewModel.onSubmit()

        // Assert
        assertEquals(GameStatus.WON, viewModel.uiState.value.gameState.status)
        assertEquals(1, fakeStatisticRepository.updateCount)
        Assert.assertTrue(viewModel.uiState.value.dialog is Dialog.Result)
    }

    @Test
    fun `given game is finished, when onSubmit, then should show game stats without changes`() {
        // Arrange
        val fakeStatisticRepository = FakeGameStatisticRepository()
        val viewModel = initViewModel(
            "HELLO",
            statisticRepository = fakeStatisticRepository
        )
        viewModel.typeIn("HELLO")
        viewModel.onSubmit()
        viewModel.clearDialog()

        // Act
        viewModel.onSubmit()
        assertEquals(1, fakeStatisticRepository.updateCount)
        assertEquals(Dialog.Result(true), viewModel.uiState.value.dialog)
    }

    @Test
    fun `given game is in progress, when requestShowStatistics, should show dialog without restart ui`() {
        // Arrange
        val fakeStatisticRepository = FakeGameStatisticRepository()
        val viewModel = initViewModel(
            "HELLO",
            statisticRepository = fakeStatisticRepository
        )

        viewModel.requestShowStatistics()

        assertEquals(Dialog.Result(false), viewModel.uiState.value.dialog)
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
        val gameState = viewModel.uiState.value.gameState
        assertEquals("", gameState.currentGuess)
        assertEquals(0, gameState.guessedWords.size)
        assertEquals(GameStatus.IN_PROGRESS, gameState.status)

        gameState.keyboardState.forEach { c, letterState ->
            assertEquals(LetterState.UNUSED, letterState)
        }
        assertEquals(Dialog.None, viewModel.uiState.value.dialog)
    }

    // ----------------------- SavedStateHandle -----------------------

    @Test
    fun `init should start new game when savedStateHandle has no data`() {
        val stateHandle = createSavedStateHandle()
        val viewModel = initViewModel(targetWord = "WORLD", savedStateHandle = stateHandle)

        assertEquals(
            GameState("WORLD"),
            viewModel.uiState.value.gameState
        )
    }

    @Test
    fun `init should restore in progress game state when savedStateHandle has data`() {
        val stateHandle = createSavedStateHandle(
            "HELLO",
            arrayListOf("WORLD")
        )
        val viewModel = initViewModel(targetWord = "", savedStateHandle = stateHandle)

        val gameState = viewModel.uiState.value.gameState
        assertEquals(GameStatus.IN_PROGRESS, gameState.status)
        assertEquals("HELLO", gameState.targetWord)
        assertEquals(listOf("WORLD"), gameState.guessedWords.map { it.getWord() })
    }

    @Test
    fun `init should restore won game state and show dialog when savedStateHandle has data`() {
        val stateHandle = createSavedStateHandle(
            "WORLD",
            arrayListOf("WORLD")
        )
        val viewModel = initViewModel(targetWord = "", savedStateHandle = stateHandle)

        val uiState = viewModel.uiState.value
        val gameState = uiState.gameState
        assertEquals(GameStatus.WON, gameState.status)
        assertEquals("WORLD", gameState.targetWord)
        assertEquals(listOf("WORLD"), gameState.guessedWords.map { it.getWord() })
        assertEquals(Dialog.Result(true), uiState.dialog)
    }

    @Test
    fun `init should restore lost game state and show dialog when savedStateHandle has data`() {
        // Arrange
        val target = "WORLD"
        val guessedWords = arrayListOf("AAAAA", "AAAAA", "AAAAA", "AAAAA", "AAAAA", "AAAAA")
        val stateHandle = createSavedStateHandle(target, guessedWords)

        // Act
        val viewModel = initViewModel(targetWord = "", savedStateHandle = stateHandle)

        // Assert
        val uiState = viewModel.uiState.value
        val gameState = uiState.gameState
        assertEquals(GameStatus.LOST, gameState.status)
        assertEquals(target, gameState.targetWord)
        assertEquals(guessedWords, gameState.guessedWords.map { it.getWord() })
        assertEquals(Dialog.Result(true), uiState.dialog)
    }

    @Test
    fun `init should restore finished game state without update statistics when savedStateHandle has data`() =
        runTest {
            val stateHandle = createSavedStateHandle(
                "WORLD",
                arrayListOf("WORLD")
            )
            val statisticsRepository = FakeGameStatisticRepository()
            statisticsRepository.recordGame(1, GameStatus.WON)
            val viewModel = initViewModel(
                targetWord = "",
                statisticRepository = statisticsRepository,
                savedStateHandle = stateHandle
            )

            val uiState = viewModel.uiState.value
            val gameState = uiState.gameState
            assertEquals(GameStatus.WON, gameState.status)
            assertEquals(1, statisticsRepository.updateCount)
        }

    @Test
    fun `init should restore the game saved by previous viewModel after onSubmit`() {
        // Arrange
        val stateHandle = SavedStateHandle()
        val previous = initViewModel(targetWord = "WORLD", savedStateHandle = stateHandle)
        previous.typeIn("HELLO")
        previous.onSubmit()

        // Act
        val restored = initViewModel(targetWord = "APPLE", savedStateHandle = stateHandle)

        // Assert
        val gameState = restored.uiState.value.gameState
        assertEquals(listOf("HELLO"), gameState.guessedWords.map { it.getWord() })
        assertEquals(previous.uiState.value.gameState, gameState)
    }

    @Test
    fun `init should not restore the old game after restartGame`() {
        // Arrange
        val stateHandle = createSavedStateHandle("WORLD", arrayListOf("WORLD"))
        val previous = initViewModel(targetWord = "HELLO", savedStateHandle = stateHandle)
        assertEquals(GameStatus.WON, previous.uiState.value.gameState.status)

        // Act
        previous.restartGame()
        val restored = initViewModel(targetWord = "HELLO", savedStateHandle = stateHandle)

        // Assert
        assertEquals(GameState("HELLO"), previous.uiState.value.gameState)
        assertEquals(GameState("HELLO"), restored.uiState.value.gameState)
    }

    @Test
    fun `given restored game and words are loading, when onSubmit twice, then should update statistics once`() {
        // Arrange
        val gate = CompletableDeferred<Unit>()
        val statisticRepository = FakeGameStatisticRepository()
        val viewModel = initViewModel(
            targetWord = "",
            statisticRepository = statisticRepository,
            gate = gate,
            savedStateHandle = createSavedStateHandle("WORLD", arrayListOf("HELLO"))
        )
        viewModel.typeIn("WORLD")

        // Act
        viewModel.onSubmit()
        viewModel.onSubmit()
        gate.complete(Unit)

        // Assert
        assertEquals(GameStatus.WON, viewModel.uiState.value.gameState.status)
        assertEquals(1, statisticRepository.updateCount)
    }
}
