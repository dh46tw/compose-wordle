package tw.dh46.compose.wordle.data.source

import android.content.res.AssetManager
import javax.inject.Inject

/**
 *  Created by danielhuang on 2025/3/6
 */
class LocalWordSource @Inject constructor(assetManager: AssetManager): WordSource {

    private val words = assetManager.open("words.txt")
        .bufferedReader()
        .readLines()

    override fun getWords(): List<String> {
        return words
    }
}