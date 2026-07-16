package com.wanlearning.plus.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "articles",
    indices = [
        Index(value = ["page"]),
        Index(value = ["publish_time"])
    ]
)
data class ArticleEntity(
    @PrimaryKey
    val id: Long,
    val title: String = "",
    val author: String = "",
    @ColumnInfo(name = "share_user")
    val shareUser: String = "",
    @ColumnInfo(name = "super_chapter_name")
    val superChapterName: String = "",
    @ColumnInfo(name = "chapter_name")
    val chapterName: String = "",
    val link: String = "",
    @ColumnInfo(name = "publish_time")
    val publishTime: Long = 0,
    @ColumnInfo(name = "nice_date")
    val niceDate: String = "",
    val collect: Boolean = false,
    @ColumnInfo(name = "envelope_pic")
    val envelopePic: String = "",
    @ColumnInfo(name = "origin_id")
    val originId: Long = -1,
    val fresh: Boolean = false,
    @ColumnInfo(name = "page")
    val page: Int = 0
)
