package com.wanlearning.plus.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wanlearning.plus.core.database.dao.SearchHistoryDao
import com.wanlearning.plus.core.database.entity.SearchHistoryEntity

@Database(
    entities = [SearchHistoryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class WanLearningDatabase : RoomDatabase() {

    abstract fun searchHistoryDao(): SearchHistoryDao
}
