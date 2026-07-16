package com.wanlearning.plus.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.wanlearning.plus.core.database.entity.ArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query("SELECT * FROM articles ORDER BY publish_time DESC")
    fun getAllArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE page = :page ORDER BY publish_time DESC")
    fun getArticlesByPage(page: Int): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :id")
    suspend fun getArticleById(id: Long): ArticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(articles: List<ArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(article: ArticleEntity)

    @Query("DELETE FROM articles WHERE page = :page")
    suspend fun deleteByPage(page: Int)

    @Query("DELETE FROM articles")
    suspend fun deleteAll()

    @Query("UPDATE articles SET collect = :isCollected WHERE id = :articleId")
    suspend fun updateCollectStatus(articleId: Long, isCollected: Boolean)

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun getCount(): Int
}
