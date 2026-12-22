package com.johnsamte.laisiangthou.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "verses",
    indices = [
        Index(value = ["book_id", "chapter"], name = "idx_verses_book_chapter"),
        Index(value = ["book_id", "chapter", "verse"], name = "idx_verses_book_chapter_verse")
    ]
)
data class Verse(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "book_id") val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val title: String? = null,
    val title0: String? = null,
    val title1: String? = null,
    val title2: String? = null,
    val title3: String? = null,
    val text: String
)
