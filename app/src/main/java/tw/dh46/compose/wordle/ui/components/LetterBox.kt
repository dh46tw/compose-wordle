package tw.dh46.compose.wordle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.dh46.compose.wordle.data.model.Letter
import tw.dh46.compose.wordle.data.model.LetterState
import tw.dh46.compose.wordle.ui.theme.AbsentColor
import tw.dh46.compose.wordle.ui.theme.CorrectColor
import tw.dh46.compose.wordle.ui.theme.PresentColor
import tw.dh46.compose.wordle.ui.theme.UnusedColor

/**
 * Created by danielhuang on 2025/3/5
 * 字母方塊
 *
 * @param letter
 * @param modifier
 */
@Composable
fun LetterBox(
    letter: Letter,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (letter.state) {
        LetterState.UNUSED -> UnusedColor
        LetterState.CORRECT -> CorrectColor
        LetterState.PRESENT -> PresentColor
        LetterState.ABSENT -> AbsentColor
    }

    val borderColor = if (letter.char.isWhitespace()) Color.LightGray else Color.White

    val boxShape = RoundedCornerShape(4.dp)

    val textColor = if (letter.state == LetterState.UNUSED) {
        Color.Black
    } else {
        Color.White
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .background(backgroundColor, shape = boxShape)
            .border(width = 1.dp, color = borderColor, shape = boxShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.char.toString(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
fun LetterBoxUnusedPreview() {
    LetterBox(letter = Letter('A', LetterState.UNUSED))
}

@Preview
@Composable
fun LetterBoxCorrectPreview() {
    LetterBox(letter = Letter('A', LetterState.CORRECT))
}

@Preview
@Composable
fun LetterBoxPresentPreview() {
    LetterBox(letter = Letter('A', LetterState.PRESENT))
}

@Preview
@Composable
fun LetterBoxAbsentPreview() {
    LetterBox(letter = Letter('A', LetterState.ABSENT))
}