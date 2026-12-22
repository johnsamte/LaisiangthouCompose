package com.johnsamte.laisiangthou.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class KjvCache(context: Context) {

    private val dbHelper = KjvDatabaseHelper(
        context.applicationContext
    )

    fun getVerse(
        book: String,
        chapter: Int,
        verse: Int,
        translation: String = "kjv"
    ): String? {

        val db = dbHelper.readableDatabase

        db.query(
            "bible_verses",
            arrayOf("text"),
            "book = ? AND chapter = ? AND verse = ? AND translation = ?",
            arrayOf(
                book,
                chapter.toString(),
                verse.toString(),
                translation
            ),
            null,
            null,
            null
        ).use { cursor ->

            return if (cursor.moveToFirst()) {
                cursor.getString(
                    cursor.getColumnIndexOrThrow("text")
                )
            } else {
                null
            }
        }
    }

    fun saveVerse(
        book: String,
        chapter: Int,
        verse: Int,
        text: String,
        translation: String = "kjv"
    ) {

        val values = ContentValues().apply {
            put("book", book)
            put("chapter", chapter)
            put("verse", verse)
            put("text", text)
            put("translation", translation)
        }

        dbHelper.writableDatabase.insertWithOnConflict(
            "bible_verses",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }
}

private class KjvDatabaseHelper(
    context: Context
) : SQLiteOpenHelper(
    context,
    "kjv_cache.db",
    null,
    2
) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE bible_verses (
                book TEXT NOT NULL,
                chapter INTEGER NOT NULL,
                verse INTEGER NOT NULL,
                text TEXT NOT NULL,
                translation TEXT NOT NULL,
                PRIMARY KEY (book, chapter, verse, translation)
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        if (oldVersion < 2) {

            db.execSQL(
                """
                CREATE TABLE bible_verses (
                    book TEXT NOT NULL,
                    chapter INTEGER NOT NULL,
                    verse INTEGER NOT NULL,
                    text TEXT NOT NULL,
                    translation TEXT NOT NULL,
                    PRIMARY KEY (book, chapter, verse, translation)
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                INSERT INTO bible_verses (
                    book,
                    chapter,
                    verse,
                    text,
                    translation
                )
                SELECT
                    book,
                    chapter,
                    verse,
                    text,
                    'kjv'
                FROM kjv_verses
                """.trimIndent()
            )

            db.execSQL("DROP TABLE kjv_verses")
        }
    }
}