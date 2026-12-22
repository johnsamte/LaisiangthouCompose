package com.johnsamte.laisiangthou.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.johnsamte.laisiangthou.data.model.Book
import com.johnsamte.laisiangthou.data.model.Bookmark
import com.johnsamte.laisiangthou.data.model.Highlight
import com.johnsamte.laisiangthou.data.model.Note
import com.johnsamte.laisiangthou.data.model.Verse

@Database(
    entities = [Book::class, Verse::class, Bookmark::class, Highlight::class, Note::class],
    version = 5,
    exportSchema = true
)
abstract class BibleDatabase : RoomDatabase() {

    abstract fun bibleDao(): BibleDao

    companion object {
        @Volatile
        private var INSTANCE: BibleDatabase? = null

        fun getDatabase(context: Context): BibleDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BibleDatabase::class.java,
                    "laisiangthou.db"
                )
                    .createFromAsset("database/laisiangthou.db")
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(BibleDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class BibleDatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Database pre-populated from asset: database/laisiangthou.db
            }
        }
    }
}
