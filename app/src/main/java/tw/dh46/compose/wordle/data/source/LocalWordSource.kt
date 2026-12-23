package tw.dh46.compose.wordle.data.source

import android.content.res.AssetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 *  Created by danielhuang on 2025/3/6
 */
class LocalWordSource @Inject constructor(private val assetManager: AssetManager) : WordSource {

    private val mutex = Mutex()
    @Volatile
    private var cache: Set<String>? = null

    override suspend fun getWords(): Set<String> {
        return cache ?: mutex.withLock {
            cache ?: withContext(Dispatchers.IO) {
                assetManager.open("words.txt")
                    .bufferedReader()
                    .readLines().toHashSet()
            }.also { cache = it }
        }
    }
}