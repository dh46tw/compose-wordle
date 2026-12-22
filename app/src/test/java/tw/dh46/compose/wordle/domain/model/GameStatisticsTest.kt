package tw.dh46.compose.wordle.domain.model

import org.junit.Assert
import org.junit.Test

/**
 *  Created by danielhuang on 2026/12/18
 */
class GameStatisticsTest {

    @Test
    fun `given statistic is initial state, when user wins, then all stats add 1`() {
        val gameStatistics = GameStatistics()
        val attempts = 1
        val newStatistics = gameStatistics.recordGame(attempts = attempts, status = GameStatus.WON)

        Assert.assertEquals(1, newStatistics.games)
        Assert.assertEquals(1, newStatistics.wins)
        Assert.assertEquals(1, newStatistics.winStreak)
        Assert.assertEquals(1, newStatistics.maxStreak)
        Assert.assertEquals(listOf(1, 0, 0, 0, 0, 0), newStatistics.guessDistribution)
    }

    @Test
    fun `given has win games, when user loses, then winStreak should set to 0 and guessDistribution stays the same`() {
        val gameStatistics = GameStatistics(
            wins = 2,
            games = 2,
            guessDistribution = listOf(1, 1, 0, 0, 0, 0),
            winStreak = 2,
            maxStreak = 2
        )
        val attempts = GameState.MAX_ATTEMPTS

        val newStatistics = gameStatistics.recordGame(attempts = attempts, status = GameStatus.LOST)

        Assert.assertEquals(3, newStatistics.games)
        Assert.assertEquals(2, newStatistics.wins)
        Assert.assertEquals(0, newStatistics.winStreak)
        Assert.assertEquals(2, newStatistics.maxStreak)
        Assert.assertArrayEquals(
            gameStatistics.guessDistribution.toIntArray(),
            newStatistics.guessDistribution.toIntArray()
        )
    }

}