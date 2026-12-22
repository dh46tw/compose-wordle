package tw.dh46.compose.wordle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.DpSize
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
    val haptic = LocalHapticFeedback.current

    val keyRows = listOf(
        "QWERTYUIOP".toList(),
        "ASDFGHJKL".toList(),
        "ZXCVBNM".toList()
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        keyRows.forEachIndexed { index, chars ->
            val isLastRow = index == keyRows.size - 1
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isLastRow) {
                    KeyboardKey('✓', LetterState.UNUSED, {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSubmit()
                    }, isWide = true)
                }
                chars.forEach { char ->
                    KeyboardKey(
                        key = char,
                        state = keyboardState[char] ?: LetterState.UNUSED,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onKeyPressed(it)
                        })
                }

                if (isLastRow) {
                    KeyboardKey('⌫', LetterState.UNUSED, {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDelete()
                    }, isWide = true)
                }
            }
        }
    }
}

@Preview
@Composable
fun KeyboardLightPreview() {
    ComposewordleandroidTheme(darkTheme = false) { KeyboardSample() }
}

@Preview
@Composable
fun KeyboardDarkPreview() {
    ComposewordleandroidTheme(darkTheme = true) { KeyboardSample() }
}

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

@Composable
fun KeyboardKey(
    key: Char,
    state: LetterState,
    onClick: (Char) -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false
) {
    val colors = LocalWordleColors.current

    val backgroundColor = when (state) {
        LetterState.CORRECT -> colors.correct
        LetterState.PRESENT -> colors.present
        LetterState.ABSENT -> colors.absent
        LetterState.UNUSED -> colors.unused
    }

    val textColor = if (state == LetterState.UNUSED) colors.onUnused else colors.onColored
    val keyShape = RoundedCornerShape(4.dp)
    val keySize = if (isWide) DpSize(60.dp, 48.dp) else DpSize(36.dp, 48.dp)

    Box(
        modifier = modifier
            .size(keySize)
            .clip(shape = keyShape)
            .background(backgroundColor, shape = keyShape)
            .padding(4.dp)
            .clickable { onClick(key) },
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

@Preview
@Composable
fun KeyboardKeyPreview() {
    KeyboardKey(
        key = 'A',
        state = LetterState.UNUSED,
        onClick = {}
    )
}