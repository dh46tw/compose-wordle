package tw.dh46.compose.wordle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.dh46.compose.wordle.domain.model.Letter
import tw.dh46.compose.wordle.domain.model.LetterState
import tw.dh46.compose.wordle.ui.theme.ComposewordleandroidTheme
import tw.dh46.compose.wordle.ui.theme.LocalWordleColors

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
    val colors = LocalWordleColors.current

    val backgroundColor = when (letter.state) {
        LetterState.UNUSED -> colors.unused
        LetterState.CORRECT -> colors.correct
        LetterState.PRESENT -> colors.present
        LetterState.ABSENT -> colors.absent
    }

    val borderColor = if (letter.char.isWhitespace()) colors.emptyBorder else colors.filledBorder

    val boxShape = RoundedCornerShape(4.dp)

    val textColor = if (letter.state == LetterState.UNUSED) {
        colors.onUnused
    } else {
        colors.onColored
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

@Composable
private fun LetterBoxStates() {
    Row {
        LetterState.entries.forEach { LetterBox(letter = Letter('A', it)) }
        LetterBox(letter = Letter(' '))
    }
}

@Preview
@Composable
fun LetterBoxLightPreview() {
    ComposewordleandroidTheme(darkTheme = false) { LetterBoxStates() }
}

@Preview
@Composable
fun LetterBoxDarkPreview() {
    ComposewordleandroidTheme(darkTheme = true) { LetterBoxStates() }
}
