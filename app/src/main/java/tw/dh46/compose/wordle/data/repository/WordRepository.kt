package tw.dh46.compose.wordle.data.repository

import tw.dh46.compose.wordle.data.source.WordSource
import javax.inject.Inject

/**
*  Created by danielhuang on 2025/3/5
*/
interface WordRepository {
    /**
     * 取得隨機單字
     * @return
     */
    fun getRandomWord(): String

    /**
     * 是否為有效單字
     * @return
     */
    fun isValidWord(userWord: String): Boolean
}

class WordRepositoryImpl @Inject constructor(private val wordsSource: WordSource): WordRepository {

    override fun getRandomWord(): String {
        return wordsSource.getWords().random()
    }

    override fun isValidWord(userWord: String): Boolean {
        if (userWord.isEmpty()) {
            return false
        }
        return wordsSource.getWords().contains(userWord.uppercase())
    }

}