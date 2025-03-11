package tw.dh46.compose.wordle.data.model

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
data class GameStatics(
    val wins: Int,
    val loses: Int,
    val guessDistribution: List<Int>,
    val winStreak: Int,
    val maxStreak: Int
) {
    val winRate: Int
        get() = if (wins + loses == 0) 0 else wins / (wins + loses)


    val gameCounts: Int
        get() = wins + loses
}