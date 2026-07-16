package com.wanlearning.plus.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wanlearning.plus.core.database.dao.ArticleDao
import com.wanlearning.plus.core.database.dao.SearchHistoryDao
import com.wanlearning.plus.core.database.entity.ArticleEntity
import com.wanlearning.plus.core.database.entity.SearchHistoryEntity

@Database(
    entities = [ArticleEntity::class, SearchHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WanLearningDatabase : RoomDatabase() {

    abstract fun articleDao(): ArticleDao
    abstract fun searchHistoryDao(): SearchHistoryDao
}
