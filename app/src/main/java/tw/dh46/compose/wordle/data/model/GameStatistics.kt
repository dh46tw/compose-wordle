package tw.dh46.compose.wordle.data.model

import kotlin.math.roundToInt

/**
 * Created by danielhuang on 2025/3/10
 *
 * Game statistics
 *
 * @property wins Number of wins
 * @property games Number of games played
 * @property guessDistribution Distribution of guesses
 * @property winStreak Current win streak
 * @property maxStreak Maximum win streak
 * @constructor Create empty Game statics
 */
data class GameStatistics(
    val wins: Int = 0,
    val games: Int = 0,
    val guessDistribution: List<Int> = List(GameState.MAX_ATTEMPTS) { 0 },
    val winStreak: Int = 0,
    val maxStreak: Int = 0
) {
    val winRate: Int
        get() = if (games == 0) 0 else (wins / games.toFloat()).times(100).roundToInt()

    fun recordGame(currentRow: Int, status: GameStatus): GameStatistics {
        val win = status == GameStatus.WON
        return this.copy(
            wins = this.wins + if (win) 1 else 0,
            games = this.games + 1,
            winStreak = if (win) this.winStreak + 1 else 0,
            maxStreak = if (win && this.winStreak + 1 > this.maxStreak) {
                this.winStreak + 1
            } else {
                this.maxStreak
            },
            guessDistribution = updateGuessDistribution(currentRow, win)
        )
    }

    private fun updateGuessDistribution(
        currentRow: Int,
        isWin: Boolean
    ): List<Int> {
        return if (isWin) {
            guessDistribution.toMutableList().apply {
                this[currentRow] = this[currentRow] + 1
            }
        } else {
            guessDistribution
        }
    }
}