package tw.dh46.compose.wordle.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import tw.dh46.compose.wordle.ui.theme.CorrectColor
import tw.dh46.compose.wordle.ui.theme.PresentColor

/**
 *  Created by danielhuang on 2025/3/6
 */
/**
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
    isWon: Boolean,
    targetWord: String,
    attempts: Int,
    onDismiss: () -> Unit,
    onPlayAgain: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 顯示標題
                val title = if (isWon) "恭喜猜對！" else "可惜沒猜中！"
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                // 顯示猜測次數
                val details =
                    if (isWon) "你在 $attempts 次內猜中了 $targetWord" else "正確答案是 $targetWord"
                Text(text = details, fontSize = 16.sp, textAlign = TextAlign.Center)

                // 顯示按鈕
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = ButtonDefaults.buttonColors().copy(PresentColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "關閉")
                    }

                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = ButtonDefaults.buttonColors().copy(CorrectColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "再玩一次")
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun GameResultDialogPreview() {
    GameResultDialog(
        isWon = true,
        targetWord = "HELLO",
        attempts = 3,
        onDismiss = {},
        onPlayAgain = {}
    )
}