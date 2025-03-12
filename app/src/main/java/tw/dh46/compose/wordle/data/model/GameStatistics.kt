package tw.dh46.compose.wordle.data.model

import kotlin.math.roundToInt

/**
 * Created by danielhuang on 2025/3/10
 *
 * Game statics
 *
 * @property wins Number of wins
 * @property loses Number of loses
 * @property guessDistribution Distribution of guesses
 * @property winStreak Current win streak
 * @property maxStreak Maximum win streak
 * @constructor Create empty Game statics
 */
data class GameStatistics(
    val wins: Int = 0,
    val games: Int = 0,
    val guessDistribution: List<Int> = emptyList(),
    val winStreak: Int = 0,
    val maxStreak: Int = 0
) {
    val winRate: Int
        get() = if (games == 0) 0 else (wins / games.toFloat()).times(100).roundToInt()
}