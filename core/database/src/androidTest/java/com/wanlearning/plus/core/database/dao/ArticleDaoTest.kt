package com.wanlearning.plus.core.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wanlearning.plus.core.database.WanLearningDatabase
import com.wanlearning.plus.core.database.entity.ArticleEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArticleDaoTest {

    private lateinit var database: WanLearningDatabase
    private lateinit var articleDao: ArticleDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WanLearningDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        articleDao = database.articleDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAll_and_getAllArticles() = runTest {
        val articles = listOf(
            ArticleEntity(id = 1, title = "Article1", publishTime = 1000, page = 0),
            ArticleEntity(id = 2, title = "Article2", publishTime = 2000, page = 0)
        )
        articleDao.insertAll(articles)

        val result = articleDao.getAllArticles().first()
        assertEquals(2, result.size)
        // Ordered by publishTime DESC
        assertEquals("Article2", result[0].title)
        assertEquals("Article1", result[1].title)
    }

    @Test
    fun getArticlesByPage() = runTest {
        val page0Articles = listOf(
            ArticleEntity(id = 1, title = "P0-A1", page = 0),
            ArticleEntity(id = 2, title = "P0-A2", page = 0)
        )
        val page1Articles = listOf(
            ArticleEntity(id = 3, title = "P1-A1", page = 1)
        )
        articleDao.insertAll(page0Articles)
        articleDao.insertAll(page1Articles)

        val result0 = articleDao.getArticlesByPage(0).first()
        assertEquals(2, result0.size)

        val result1 = articleDao.getArticlesByPage(1).first()
        assertEquals(1, result1.size)
        assertEquals("P1-A1", result1[0].title)
    }

    @Test
    fun getArticleById() = runTest {
        articleDao.insert(ArticleEntity(id = 42, title = "Target Article"))

        val result = articleDao.getArticleById(42)
        assertNotNull(result)
        assertEquals("Target Article", result?.title)
    }

    @Test
    fun getArticleById_returns_null_for_non_existent() = runTest {
        val result = articleDao.getArticleById(999)
        assertNull(result)
    }

    @Test
    fun insert_replaces_on_conflict() = runTest {
        articleDao.insert(ArticleEntity(id = 1, title = "Original"))
        articleDao.insert(ArticleEntity(id = 1, title = "Updated"))

        val result = articleDao.getArticleById(1)
        assertEquals("Updated", result?.title)
    }

    @Test
    fun deleteByPage() = runTest {
        articleDao.insertAll(
            listOf(
                ArticleEntity(id = 1, title = "P0", page = 0),
                ArticleEntity(id = 2, title = "P1", page = 1)
            )
        )

        articleDao.deleteByPage(0)

        val remaining = articleDao.getAllArticles().first()
        assertEquals(1, remaining.size)
        assertEquals("P1", remaining[0].title)
    }

    @Test
    fun deleteAll() = runTest {
        articleDao.insertAll(
            listOf(
                ArticleEntity(id = 1, title = "A1"),
                ArticleEntity(id = 2, title = "A2")
            )
        )

        articleDao.deleteAll()

        val result = articleDao.getAllArticles().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun updateCollectStatus() = runTest {
        articleDao.insert(ArticleEntity(id = 1, title = "Test", collect = false))

        articleDao.updateCollectStatus(1, true)

        val result = articleDao.getArticleById(1)
        assertTrue(result!!.collect)
    }

    @Test
    fun updateCollectStatus_uncollect() = runTest {
        articleDao.insert(ArticleEntity(id = 1, title = "Test", collect = true))

        articleDao.updateCollectStatus(1, false)

        val result = articleDao.getArticleById(1)
        assertFalse(result!!.collect)
    }

    @Test
    fun getCount() = runTest {
        assertEquals(0, articleDao.getCount())

        articleDao.insertAll(
            listOf(
                ArticleEntity(id = 1, title = "A1"),
                ArticleEntity(id = 2, title = "A2"),
                ArticleEntity(id = 3, title = "A3")
            )
        )

        assertEquals(3, articleDao.getCount())
    }
}
