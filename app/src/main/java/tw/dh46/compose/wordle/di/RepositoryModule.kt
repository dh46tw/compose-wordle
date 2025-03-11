package tw.dh46.compose.wordle.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import tw.dh46.compose.wordle.data.repository.GameStatisticRepository
import tw.dh46.compose.wordle.data.repository.GameStatisticRepositoryImpl
import tw.dh46.compose.wordle.data.repository.WordRepository
import tw.dh46.compose.wordle.data.repository.WordRepositoryImpl
import tw.dh46.compose.wordle.data.source.WordSource
import javax.inject.Singleton

/**
 *  Created by danielhuang on 2025/3/6
 */
@InstallIn(SingletonComponent::class)
@Module
object RepositoryModule {

    @Singleton
    @Provides
    fun provideWordRepository(wordSource: WordSource): WordRepository {
        return WordRepositoryImpl(wordSource)
    }

    @Singleton
    @Provides
    fun provideGameStatisticRepository(dataStore: DataStore<Preferences>): GameStatisticRepository {
        return GameStatisticRepositoryImpl(dataStore)
    }
}