package com.johnsamte.laisiangthou.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.johnsamte.laisiangthou.data.model.Book
import com.johnsamte.laisiangthou.data.model.Bookmark
import com.johnsamte.laisiangthou.data.model.Highlight
import com.johnsamte.laisiangthou.data.model.Note
import com.johnsamte.laisiangthou.data.model.Verse
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {
    // Books
    @Query("SELECT * FROM books ORDER BY id ASC")
    fun getBooksFlow(): Flow<List<Book>>

    @Query("SELECT * FROM books ORDER BY id ASC")
    suspend fun getBooks(): List<Book>

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    suspend fun getBookById(bookId: Int): Book?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<Book>)

    // Verses
    @Query("SELECT * FROM verses WHERE book_id = :bookId AND chapter = :chapter ORDER BY verse ASC")
    fun getVersesForChapterFlow(bookId: Int, chapter: Int): Flow<List<Verse>>

    @Query("SELECT * FROM verses WHERE book_id = :bookId AND chapter = :chapter ORDER BY verse ASC")
    suspend fun getVersesForChapter(bookId: Int, chapter: Int): List<Verse>

    @Query("SELECT * FROM verses WHERE book_id = :bookId AND chapter = :chapter AND verse = :verse LIMIT 1")
    suspend fun getVerse(bookId: Int, chapter: Int, verse: Int): Verse?

    @Query("""
    SELECT * FROM verses
    WHERE text LIKE '%' || :query || '%' COLLATE NOCASE
    ORDER BY book_id ASC, chapter ASC, verse ASC
""")
    fun searchVersesFlow(query: String): Flow<List<Verse>>

    @Query("SELECT * FROM verses ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomVerse(): Verse?

    @Query("""
    SELECT v.* FROM verses v
    INNER JOIN books b ON v.book_id = b.id
    WHERE b.testament = :testament
    AND v.text LIKE '%' || :query || '%' COLLATE NOCASE
    ORDER BY v.book_id ASC, v.chapter ASC, v.verse ASC
""")
    fun searchVersesByTestamentFlow(
        query: String,
        testament: String
    ): Flow<List<Verse>>

    // Get all verses from the selected book
    @Query("""
    SELECT * FROM verses
    WHERE book_id = :bookId
    ORDER BY chapter ASC, verse ASC
""")
    fun getVersesForBookFlow(
        bookId: Int
    ): Flow<List<Verse>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<Verse>)

    @Query("SELECT COUNT(*) FROM books")
    suspend fun getBooksCount(): Int

    @Query("SELECT COUNT(*) FROM verses")
    suspend fun getVersesCount(): Int

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getBookmarksFlow(): Flow<List<Bookmark>>

    @Query("SELECT * FROM bookmarks WHERE book_id = :bookId AND chapter = :chapter")
    fun getBookmarksForChapterFlow(bookId: Int, chapter: Int): Flow<List<Bookmark>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE book_id = :bookId AND chapter = :chapter AND verse = :verse)")
    fun isBookmarkedFlow(bookId: Int, chapter: Int, verse: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: Bookmark)

    @Query("DELETE FROM bookmarks WHERE book_id = :bookId AND chapter = :chapter AND verse = :verse")
    suspend fun deleteBookmarkByLocation(bookId: Int, chapter: Int, verse: Int)

    @Delete
    suspend fun deleteBookmark(bookmark: Bookmark)

    // Highlights
    @Query("SELECT * FROM highlights ORDER BY timestamp DESC")
    fun getHighlightsFlow(): Flow<List<Highlight>>

    @Query("SELECT * FROM highlights WHERE book_id = :bookId AND chapter = :chapter AND verse = :verse LIMIT 1")
    fun getHighlightForVerseFlow(bookId: Int, chapter: Int, verse: Int): Flow<Highlight?>

    @Query("SELECT * FROM highlights WHERE book_id = :bookId AND chapter = :chapter")
    fun getHighlightsForChapterFlow(bookId: Int, chapter: Int): Flow<List<Highlight>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: Highlight)

    @Query("DELETE FROM highlights WHERE book_id = :bookId AND chapter = :chapter AND verse = :verse")
    suspend fun deleteHighlightByLocation(bookId: Int, chapter: Int, verse: Int)

    @Delete
    suspend fun deleteHighlight(highlight: Highlight)

    // Notes
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getNotesFlow(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE book_id = :bookId AND chapter = :chapter AND verse = :verse ORDER BY timestamp DESC")
    fun getNotesForVerseFlow(bookId: Int, chapter: Int, verse: Int): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE book_id = :bookId AND chapter = :chapter ORDER BY verse ASC")
    fun getNotesForChapterFlow(bookId: Int, chapter: Int): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)
}
