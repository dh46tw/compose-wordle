package tw.dh46.compose.wordle.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import tw.dh46.compose.wordle.domain.model.GameStatistics
import tw.dh46.compose.wordle.domain.model.GameStatus

/**
 *  Created by danielhuang on 2025/3/11
 */
interface GameStatisticRepository {

    fun getGameStatistics(): Flow<GameStatistics>
    suspend fun recordGame(attempts: Int, status: GameStatus)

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

    override suspend fun recordGame(
        attempts: Int,
        status: GameStatus
    ) {
        dataStore.edit { prefs ->
            val updated = mapPreferencesToData(prefs).recordGame(attempts, status)
            prefs.writeGameStatistics(updated)
        }
    }

    private fun MutablePreferences.writeGameStatistics(updated: GameStatistics) {
        this[PreferencesKeys.WINS] = updated.wins
        this[PreferencesKeys.GAMES] = updated.games
        this[PreferencesKeys.GUESS_DISTRIBUTION] =
            updated.guessDistribution.joinToString(",")
        this[PreferencesKeys.WIN_STREAK] = updated.winStreak
        this[PreferencesKeys.MAX_STREAK] = updated.maxStreak
    }
}