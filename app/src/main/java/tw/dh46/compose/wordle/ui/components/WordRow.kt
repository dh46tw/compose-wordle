package tw.dh46.compose.wordle.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tw.dh46.compose.wordle.domain.model.Word

/**
 *  Created by danielhuang on 2025/3/5
 */

@Composable
fun WordRow(
    word: Word,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        word.letters.forEach {
            LetterBox(letter = it)
        }
    }
}


@Preview
@Composable
fun WordRowPreview() {
    WordRow(Word("HELLO"))
}