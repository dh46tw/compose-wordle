package tw.dh46.compose.wordle.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import tw.dh46.compose.wordle.data.source.LocalWordSource
import tw.dh46.compose.wordle.data.source.WordSource
import javax.inject.Singleton

/**
 *  Created by danielhuang on 2025/3/6
 */
@InstallIn(SingletonComponent::class)
@Module
object SourceModule {

    @Singleton
    @Provides
    fun provideLocalWordSource(@ApplicationContext context: Context): WordSource {
        return LocalWordSource(context.assets)
    }
}