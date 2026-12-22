package com.johnsamte.laisiangthou.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["book_id", "chapter", "verse"], name = "idx_bookmarks", unique = true)]
)
data class Bookmark(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "book_id") val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "highlights",
    indices = [Index(value = ["book_id", "chapter", "verse"], name = "idx_highlights", unique = true)]
)
data class Highlight(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "book_id") val bookId: Int,
    val chapter: Int,
    val verse: Int,
    @ColumnInfo(name = "color_hex") val colorHex: String, // e.g. "#FFF59D" (Yellow), "#A5D6A7" (Green), "#90CAF9" (Blue), "#F48FB1" (Pink)
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notes",
    indices = [Index(value = ["book_id", "chapter", "verse"], name = "idx_notes")]
)
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "book_id") val bookId: Int,
    val chapter: Int,
    val verse: Int,
    @ColumnInfo(name = "verse_numbers", defaultValue = "") val verseNumbers: String = "",
    @ColumnInfo(name = "note_text") val noteText: String,
    val timestamp: Long = System.currentTimeMillis()
)
