package tw.dh46.compose.wordle.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

data class WordleColors(
    val correct: Color,
    val present: Color,
    val absent: Color,
    val unused: Color,
    val onUnused: Color,
    val onColored: Color,
    val emptyBorder: Color,
    val filledBorder: Color,
    val divider: Color
)

val LightWordleColors = WordleColors(
    correct = Color(0xFF6AAA64),
    present = Color(0xFFC9B458),
    absent = Color(0xFF787C7E),
    unused = Color(0xFFD3D6DA),
    onUnused = Color.Black,
    onColored = Color.White,
    emptyBorder = Color.LightGray,
    filledBorder = Color.White,
    divider = Color.LightGray
)

val DarkWordleColors = WordleColors(
    correct = Color(0xFF538D4E),
    present = Color(0xFFB59F3B),
    absent = Color(0xFF3A3A3C),
    unused = Color(0xFF6B6D70),
    onUnused = Color.White,
    onColored = Color.White,
    emptyBorder = Color(0xFF6B6D70),
    filledBorder = Color.Transparent,
    divider = Color(0xFF3A3A3C)
)
