package tw.dh46.compose.wordle.data.source

/**
 *  Created by danielhuang on 2025/3/6
 */
class LocalWordSource: WordSource {
    override fun getWords(): List<String> {
        return listOf(
            "APPLE", "BEACH", "BRAIN", "CHASE", "CLOCK",
            "DREAM", "DRINK", "EARTH", "FLASH", "FRUIT",
            "GHOST", "GRAPE", "HEART", "HOUSE", "IMAGE",
            "JOINT", "JUICE", "KNIFE", "LAUGH", "LEMON",
            "MOUSE", "MUSIC", "NIGHT", "OCEAN", "PLANE",
            "QUIET", "RADIO", "RIVER", "ROBOT", "SHARP",
            "SNAKE", "SPACE", "STONE", "SUGAR", "TABLE",
            "TIGER", "TRAIN", "VOICE", "WATER", "WORLD"
        )
    }
}