package com.wanlearning.plus.core.database.di

import android.content.Context
import androidx.room.Room
import com.wanlearning.plus.core.database.WanLearningDatabase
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
            // TODO: 开发阶段使用破坏性迁移，正式发布前需实现显式 Migration
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideSearchHistoryDao(database: WanLearningDatabase): SearchHistoryDao {
        return database.searchHistoryDao()
    }
}
