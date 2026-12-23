package tw.dh46.compose.wordle.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import tw.dh46.compose.wordle.domain.model.GameStatistics
import tw.dh46.compose.wordle.domain.model.GameStatus
import java.io.File

/**
 *  Created by danielhuang on 2026/12/22
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GameStatisticRepositoryImplTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testScope = TestScope(UnconfinedTestDispatcher())

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repository: GameStatisticRepository

    @Before
    fun setup() {
        dataStore = PreferenceDataStoreFactory.create(
            scope = testScope.backgroundScope,
            produceFile = {
                File(tempFolder.root, "test.preferences_pb")
            }
        )
        repository = GameStatisticRepositoryImpl(dataStore)
    }

    @Test
    fun `getGameStatistics with default value when no local data`() =
        testScope.runTest {
            Assert.assertEquals(
                GameStatistics(),
                repository.getGameStatistics().first()
            )
        }

    @Test
    fun `recordGame with win data should write and read correctly`() =
        testScope.runTest {
            repository.recordGame(2, GameStatus.WON)

            val updated = repository.getGameStatistics().first()
            Assert.assertEquals(1, updated.games)
            Assert.assertEquals(1, updated.wins)
            Assert.assertEquals(1, updated.maxStreak)
            Assert.assertEquals(1, updated.winStreak)
            Assert.assertEquals(100, updated.winRate)
            Assert.assertEquals(
                listOf(0, 1, 0, 0, 0, 0),
                updated.guessDistribution
            )
        }

    @Test
    fun `recordGame when win in 2 streak should accumulate correctly`() =
        testScope.runTest {
            repository.recordGame(2, GameStatus.WON)
            repository.recordGame(3, GameStatus.WON)

            val updated = repository.getGameStatistics().first()
            Assert.assertEquals(2, updated.games)
            Assert.assertEquals(2, updated.wins)
            Assert.assertEquals(2, updated.maxStreak)
            Assert.assertEquals(2, updated.winStreak)
            Assert.assertEquals(100, updated.winRate)
            Assert.assertEquals(listOf(0, 1, 1, 0, 0, 0), updated.guessDistribution)
        }

    @Test
    fun `recordGame with multiple launch should accumulate correctly`() =
        testScope.runTest {
            List(50) {
                launch(Dispatchers.Default) {
                    repository.recordGame(1, GameStatus.WON)
                }
            }.joinAll()

            Assert.assertEquals(
                50,
                repository.getGameStatistics().first().games
            )
        }
}