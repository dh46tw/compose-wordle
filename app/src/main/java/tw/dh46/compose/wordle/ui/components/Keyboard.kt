package tw.dh46.compose.wordle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.dh46.compose.wordle.domain.model.LetterState
import tw.dh46.compose.wordle.ui.theme.ComposewordleandroidTheme
import tw.dh46.compose.wordle.ui.theme.LocalWordleColors


/**
 * Created by danielhuang on 2025/3/5
 *
 * 鍵盤
 *
 * @param keyboardState
 * @param onKeyPressed
 * @param onDelete
 * @param onSubmit
 * @param modifier
 * @receiver
 * @receiver
 * @receiver
 */
@Composable
fun Keyboard(
    keyboardState: Map<Char, LetterState>,
    onKeyPressed: (Char) -> Unit,
    onDelete: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        KeyboardRow {
            LetterKeys("QWERTYUIOP", keyboardState, onKeyPressed)
        }
        KeyboardRow {
            Spacer(Modifier.weight(0.5f))
            LetterKeys("ASDFGHJKL", keyboardState, onKeyPressed)
            Spacer(Modifier.weight(0.5f))
        }
        KeyboardRow {
            ActionKey('✓', onSubmit)
            LetterKeys("ZXCVBNM", keyboardState, onKeyPressed)
            ActionKey('⌫', onDelete)
        }
    }
}

@Composable
private fun KeyboardRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        content = content
    )
}

@Composable
private fun RowScope.LetterKeys(
    letters: String,
    keyboardState: Map<Char, LetterState>,
    onKeyPressed: (Char) -> Unit
) {
    letters.forEach { letter ->
        KeyboardKey(
            key = letter,
            state = keyboardState[letter] ?: LetterState.UNUSED,
            onClick = onKeyPressed,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RowScope.ActionKey(symbol: Char, onClick: () -> Unit) {
    KeyboardKey(
        key = symbol,
        state = LetterState.UNUSED,
        onClick = { onClick() },
        modifier = Modifier.weight(1.5f)
    )
}

@Composable
fun KeyboardKey(
    key: Char,
    state: LetterState,
    onClick: (Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalWordleColors.current
    val haptic = LocalHapticFeedback.current

    val backgroundColor = when (state) {
        LetterState.CORRECT -> colors.correct
        LetterState.PRESENT -> colors.present
        LetterState.ABSENT -> colors.absent
        LetterState.UNUSED -> colors.unused
    }

    val textColor = if (state == LetterState.UNUSED) colors.onUnused else colors.onColored
    val keyShape = RoundedCornerShape(4.dp)

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape = keyShape)
            .background(backgroundColor, shape = keyShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick(key)
            }
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = key.toString().uppercase(),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

// ----------------- Preview -----------------

@Composable
private fun KeyboardSample() {
    Keyboard(
        keyboardState = mapOf(
            'A' to LetterState.UNUSED,
            'B' to LetterState.UNUSED,
            'C' to LetterState.PRESENT,
            'D' to LetterState.UNUSED,
            'E' to LetterState.UNUSED,
            'F' to LetterState.UNUSED,
            'G' to LetterState.UNUSED,
            'H' to LetterState.CORRECT,
            'I' to LetterState.UNUSED,
            'J' to LetterState.UNUSED,
            'K' to LetterState.UNUSED,
            'L' to LetterState.ABSENT,
            'M' to LetterState.UNUSED,
            'N' to LetterState.UNUSED,
            'O' to LetterState.PRESENT,
            'P' to LetterState.UNUSED,
            'Q' to LetterState.UNUSED,
            'R' to LetterState.UNUSED,
            'S' to LetterState.CORRECT,
            'T' to LetterState.UNUSED,
            'U' to LetterState.UNUSED,
            'V' to LetterState.UNUSED,
            'W' to LetterState.UNUSED,
            'X' to LetterState.UNUSED,
            'Y' to LetterState.UNUSED,
            'Z' to LetterState.UNUSED,
        ),
        onKeyPressed = {},
        onDelete = {},
        onSubmit = {}
    )
}

@Preview(widthDp = 360)
@Composable
fun KeyboardLightPreview() {
    ComposewordleandroidTheme(darkTheme = false) { KeyboardSample() }
}

@Preview
@Composable
fun KeyboardDarkPreview() {
    ComposewordleandroidTheme(darkTheme = true) { KeyboardSample() }
}

@Preview
@Composable
fun KeyboardKeyPreview() {
    KeyboardKey(
        key = 'A',
        state = LetterState.UNUSED,
        onClick = {},
        modifier = Modifier.width(36.dp)
    )
}