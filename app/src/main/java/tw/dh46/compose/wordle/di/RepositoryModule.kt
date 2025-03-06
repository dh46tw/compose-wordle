package tw.dh46.compose.wordle.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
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
}