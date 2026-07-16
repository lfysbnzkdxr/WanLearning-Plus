package com.wanlearning.plus.core.database.di

import android.content.Context
import androidx.room.Room
import com.wanlearning.plus.core.database.WanLearningDatabase
import com.wanlearning.plus.core.database.dao.ArticleDao
import com.wanlearning.plus.core.database.dao.SearchHistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WanLearningDatabase {
        return Room.databaseBuilder(
            context,
            WanLearningDatabase::class.java,
            "wanlearning_plus.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideArticleDao(database: WanLearningDatabase): ArticleDao {
        return database.articleDao()
    }

    @Provides
    @Singleton
    fun provideSearchHistoryDao(database: WanLearningDatabase): SearchHistoryDao {
        return database.searchHistoryDao()
    }
}
