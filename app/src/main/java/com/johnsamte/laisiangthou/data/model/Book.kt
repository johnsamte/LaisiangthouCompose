package com.johnsamte.laisiangthou.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Testament {
    OLD,
    NEW
}

@Entity(tableName = "books")
data class Book(
    @PrimaryKey val id: Int,
    val name: String,
    val testament: String, // "OLD" or "NEW"
    @ColumnInfo(name = "total_chapters") val totalChapters: Int,
    val abbreviation: String,
    @ColumnInfo(name = "subtitle", defaultValue = "") val subtitle: String = ""
)
