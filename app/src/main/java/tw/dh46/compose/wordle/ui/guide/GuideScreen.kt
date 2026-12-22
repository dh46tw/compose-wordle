package tw.dh46.compose.wordle.ui.guide

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.dh46.compose.wordle.R
import tw.dh46.compose.wordle.domain.model.Letter
import tw.dh46.compose.wordle.domain.model.LetterState
import tw.dh46.compose.wordle.domain.model.Word
import tw.dh46.compose.wordle.ui.components.WordRow
import tw.dh46.compose.wordle.ui.theme.LocalWordleColors

/**
 *  Created by danielhuang on 2025/3/7
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(
    onDismiss: () -> Unit
) {
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = {
            Text(stringResource(R.string.how_to_play), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }, actions = {
            IconButton(onClick = { onDismiss() }) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close"
                )
            }
        })
    }) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 0.dp)
            ) {
                Text(
                    stringResource(R.string.how_to_play_description_1),
                    modifier = Modifier.padding(4.dp)
                )
                Text(
                    stringResource(R.string.how_to_play_description_2),
                    modifier = Modifier.padding(4.dp, 8.dp)
                )

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(LocalWordleColors.current.divider)
                )

                WordRow(
                    Word(
                        listOf(
                            Letter('H', LetterState.CORRECT),
                            Letter('E', LetterState.UNUSED),
                            Letter('L', LetterState.UNUSED),
                            Letter('L', LetterState.UNUSED),
                            Letter('O', LetterState.UNUSED)
                        )
                    ),
                    modifier = Modifier.padding(
                        start = 0.dp,
                        top = 4.dp,
                        end = 0.dp,
                        bottom = 0.dp
                    )
                )

                Text(
                    stringResource(R.string.how_to_play_correct_spot),
                    modifier = Modifier.padding(4.dp, 8.dp)
                )

                WordRow(
                    Word(
                        listOf(
                            Letter('W', LetterState.UNUSED),
                            Letter('O', LetterState.UNUSED),
                            Letter('R', LetterState.PRESENT),
                            Letter('L', LetterState.UNUSED),
                            Letter('D', LetterState.UNUSED)
                        )
                    )
                )

                Text(
                    stringResource(R.string.how_to_play_correct_in_the_word_but_wrong_spot),
                    modifier = Modifier.padding(4.dp, 8.dp)
                )

                WordRow(
                    Word(
                        listOf(
                            Letter('W', LetterState.UNUSED),
                            Letter('O', LetterState.UNUSED),
                            Letter('R', LetterState.UNUSED),
                            Letter('L', LetterState.UNUSED),
                            Letter('D', LetterState.ABSENT)
                        )
                    )
                )

                Text(
                    stringResource(R.string.how_to_play_correct_not_in_the_word),
                    modifier = Modifier.padding(4.dp, 8.dp)
                )

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(LocalWordleColors.current.divider)
                )
            }

        }
    }
}

@Preview
@Composable
fun GuideDialogPreview() {
    GuideScreen {}
}