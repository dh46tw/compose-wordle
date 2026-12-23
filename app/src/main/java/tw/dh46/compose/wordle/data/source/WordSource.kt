package tw.dh46.compose.wordle.data.source

/**
 *  Created by danielhuang on 2025/3/5
 */
interface WordSource {

    suspend fun getWords(): Set<String>
}