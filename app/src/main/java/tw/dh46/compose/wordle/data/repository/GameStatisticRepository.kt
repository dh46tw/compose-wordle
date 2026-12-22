package tw.dh46.compose.wordle.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import tw.dh46.compose.wordle.domain.model.GameStatistics

/**
 *  Created by danielhuang on 2025/3/11
 */
interface GameStatisticRepository {

    fun getGameStatistics(): Flow<GameStatistics>

    suspend fun updateGameStatics(gameStatistics: GameStatistics)

}

class GameStatisticRepositoryImpl(private val dataStore: DataStore<Preferences>) :
    GameStatisticRepository {

    private object PreferencesKeys {
        val WINS = intPreferencesKey("wins")
        val GAMES = intPreferencesKey("games")
        val GUESS_DISTRIBUTION = stringPreferencesKey("guess_distribution")
        val WIN_STREAK = intPreferencesKey("win_streak")
        val MAX_STREAK = intPreferencesKey("max_streak")
    }

    private val gameStatisticsFlow: Flow<GameStatistics> = dataStore.data.map {
        mapPreferencesToData(it)
    }

    override fun getGameStatistics(): Flow<GameStatistics> {
        return gameStatisticsFlow
    }

    private fun mapPreferencesToData(it: Preferences) = GameStatistics(
        wins = it[PreferencesKeys.WINS] ?: 0,
        games = it[PreferencesKeys.GAMES] ?: 0,
        guessDistribution = getGuessDistribution(it),
        winStreak = it[PreferencesKeys.WIN_STREAK] ?: 0,
        maxStreak = it[PreferencesKeys.MAX_STREAK] ?: 0
    )

    private fun getGuessDistribution(preferences: Preferences): List<Int> {
        val list =
            preferences[PreferencesKeys.GUESS_DISTRIBUTION]?.split(",")?.map { it.toInt() }
        return if (list.isNullOrEmpty()) {
            listOf(0, 0, 0, 0, 0, 0)
        } else {
            list
        }
    }

    override suspend fun updateGameStatics(gameStatistics: GameStatistics) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                it[PreferencesKeys.WINS] = gameStatistics.wins
                it[PreferencesKeys.GAMES] = gameStatistics.games
                it[PreferencesKeys.GUESS_DISTRIBUTION] =
                    gameStatistics.guessDistribution.joinToString(",")
                it[PreferencesKeys.WIN_STREAK] = gameStatistics.winStreak
                it[PreferencesKeys.MAX_STREAK] = gameStatistics.maxStreak
            }
        }
    }
}