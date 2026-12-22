package tw.dh46.compose.wordle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import tw.dh46.compose.wordle.R
import tw.dh46.compose.wordle.domain.model.GameStatistics
import tw.dh46.compose.wordle.ui.theme.ComposewordleandroidTheme
import tw.dh46.compose.wordle.ui.theme.LocalWordleColors

/**
 * Created by danielhuang on 2025/3/6
 * 遊戲結果 Dialog
 *
 * @param isWon 是否猜中
 * @param targetWord 正確答案
 * @param attempts 猜測次數
 * @param onDismiss 關閉 Dialog
 * @param onPlayAgain 再玩一次
 * @receiver
 * @receiver
 */
@Composable
fun GameResultDialog(
    gameStatistics: GameStatistics,
    isFinished: Boolean,
    onDismiss: () -> Unit,
    onPlayAgain: () -> Unit,
    onShare: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            shape = RoundedCornerShape(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 顯示標題
                Text(
                    text = stringResource(R.string.settings_statistics),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatsItem(
                        value = gameStatistics.games.toString(),
                        title = stringResource(R.string.statistics_game_count)
                    )
                    StatsItem(
                        value = "${gameStatistics.winRate}%",
                        title = stringResource(R.string.statistics_win_rate)
                    )
                    StatsItem(
                        value = gameStatistics.winStreak.toString(),
                        title = stringResource(R.string.statistics_win_streak)
                    )
                    StatsItem(
                        value = gameStatistics.maxStreak.toString(),
                        title = stringResource(R.string.statistics_max_win_streak)
                    )
                }

                Text(
                    text = stringResource(R.string.statistics_distribution),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    fontSize = 16.sp
                )

                BarChart(gameStatistics.guessDistribution)

                // 顯示按鈕
                if (isFinished) {
                    ButtonsRow(onPlayAgain, onShare)
                }
            }
        }
    }
}

@Composable
fun BarChart(guessDistribution: List<Int>) {
    val colors = LocalWordleColors.current
    val maxCount = guessDistribution.max()

    Column(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        guessDistribution.forEachIndexed { index, value ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = (index + 1).toString())
                if (value > 0) {
                    Text(
                        text = "$value  ",
                        modifier = Modifier
                            .fillMaxWidth(guessDistribution[index] / maxCount.toFloat())
                            .background(color = colors.absent),
                        textAlign = TextAlign.End,
                        fontWeight = FontWeight.Bold,
                        color = colors.onColored
                    )
                }
            }
        }
    }
}

@Composable
private fun ButtonsRow(onPlayAgain: () -> Unit, onShare: () -> Unit) {
    val wordleColors = LocalWordleColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = wordleColors.correct,
                contentColor = wordleColors.onColored
            ),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text(text = stringResource(R.string.play_again), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = stringResource(R.string.share)
            )
        }

        Button(
            onClick = onShare,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = wordleColors.absent,
                contentColor = wordleColors.onColored
            ),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text(text = stringResource(R.string.share))
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = stringResource(R.string.share)
            )
        }
    }
}

@Composable
fun StatsItem(value: String, title: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = value, fontSize = 24.sp)
        Text(text = title, fontSize = 14.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun StatsItemPreview() {
    StatsItem("19", "Wins")
}

@Preview
@Composable
fun GameResultDialogLightPreview() {
    ComposewordleandroidTheme(darkTheme = false) { GameResultDialogSample() }
}

@Preview
@Composable
fun GameResultDialogDarkPreview() {
    ComposewordleandroidTheme(darkTheme = true) { GameResultDialogSample() }
}

@Composable
private fun GameResultDialogSample() {
    GameResultDialog(
        GameStatistics(
            1,
            2,
            listOf(0, 2, 3, 4, 5, 6),
            3,
            2
        ),
        isFinished = true,
        onDismiss = {},
        onPlayAgain = {},
        onShare = {})
}