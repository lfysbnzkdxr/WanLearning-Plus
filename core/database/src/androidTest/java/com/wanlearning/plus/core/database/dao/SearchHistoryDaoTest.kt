package com.wanlearning.plus.core.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wanlearning.plus.core.database.WanLearningDatabase
import com.wanlearning.plus.core.database.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchHistoryDaoTest {

    private lateinit var database: WanLearningDatabase
    private lateinit var searchHistoryDao: SearchHistoryDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WanLearningDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        searchHistoryDao = database.searchHistoryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insert_and_getRecentHistory() = runTest {
        searchHistoryDao.insert(SearchHistoryEntity(keyword = "Kotlin", timestamp = 1000))
        searchHistoryDao.insert(SearchHistoryEntity(keyword = "Compose", timestamp = 2000))

        val result = searchHistoryDao.getRecentHistory().first()
        assertEquals(2, result.size)
        // Ordered by timestamp DESC
        assertEquals("Compose", result[0].keyword)
        assertEquals("Kotlin", result[1].keyword)
    }

    @Test
    fun getRecentHistory_limits_to_10() = runTest {
        for (i in 1..15) {
            searchHistoryDao.insert(
                SearchHistoryEntity(keyword = "keyword$i", timestamp = i.toLong())
            )
        }

        val result = searchHistoryDao.getRecentHistory().first()
        assertEquals(10, result.size)
        // Most recent first
        assertEquals("keyword15", result[0].keyword)
    }

    @Test
    fun deleteById() = runTest {
        searchHistoryDao.insert(SearchHistoryEntity(keyword = "to_delete", timestamp = 1000))
        searchHistoryDao.insert(SearchHistoryEntity(keyword = "to_keep", timestamp = 2000))

        val allBefore = searchHistoryDao.getRecentHistory().first()
        assertEquals(2, allBefore.size)

        val idToDelete = allBefore.find { it.keyword == "to_delete" }!!.id
        searchHistoryDao.deleteById(idToDelete)

        val result = searchHistoryDao.getRecentHistory().first()
        assertEquals(1, result.size)
        assertEquals("to_keep", result[0].keyword)
    }

    @Test
    fun deleteAll() = runTest {
        searchHistoryDao.insert(SearchHistoryEntity(keyword = "A"))
        searchHistoryDao.insert(SearchHistoryEntity(keyword = "B"))

        searchHistoryDao.deleteAll()

        val result = searchHistoryDao.getRecentHistory().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun exists_returns_count_when_keyword_exists() = runTest {
        searchHistoryDao.insert(SearchHistoryEntity(keyword = "Kotlin"))

        val count = searchHistoryDao.exists("Kotlin")
        assertEquals(1, count)
    }

    @Test
    fun exists_returns_zero_when_keyword_not_exists() = runTest {
        val count = searchHistoryDao.exists("NonExistent")
        assertEquals(0, count)
    }

    @Test
    fun insert_with_auto_generated_id() = runTest {
        searchHistoryDao.insert(SearchHistoryEntity(keyword = "Auto1"))
        searchHistoryDao.insert(SearchHistoryEntity(keyword = "Auto2"))

        val result = searchHistoryDao.getRecentHistory().first()
        assertEquals(2, result.size)
        assertNotEquals(result[0].id, result[1].id)
    }
}
