package com.johnsamte.laisiangthou.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.johnsamte.laisiangthou.data.local.BibleDatabase
import com.johnsamte.laisiangthou.data.local.UserPreferencesRepository
import com.johnsamte.laisiangthou.data.model.Book
import com.johnsamte.laisiangthou.data.model.Bookmark
import com.johnsamte.laisiangthou.data.model.Highlight
import com.johnsamte.laisiangthou.data.model.Note
import com.johnsamte.laisiangthou.data.model.Verse
import com.johnsamte.laisiangthou.data.repository.BibleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BibleRepository

    val books: StateFlow<List<Book>>
    val bookmarks: StateFlow<List<Bookmark>>
    val notes: StateFlow<List<Note>>
    val highlights: StateFlow<List<Highlight>>

    init {
        val db = BibleDatabase.getDatabase(application)
        repository = BibleRepository(db.bibleDao())
        books = repository.getBooks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        bookmarks = repository.getBookmarks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        notes = repository.getNotes().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        highlights = repository.getHighlights().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun getVersesForChapter(bookId: Int, chapter: Int): Flow<List<Verse>> {
        return repository.getVerses(bookId, chapter)
    }

    fun getBookmarksForChapter(bookId: Int, chapter: Int): Flow<List<Bookmark>> {
        return repository.getBookmarksForChapter(bookId, chapter)
    }

    fun getNotesForChapter(bookId: Int, chapter: Int): Flow<List<Note>> {
        return repository.getNotesForChapter(bookId, chapter)
    }

    fun getHighlightsForChapter(bookId: Int, chapter: Int): Flow<List<Highlight>> {
        return repository.getHighlightsForChapter(bookId, chapter)
    }

    fun addBookmarks(bookId: Int, chapter: Int, verseNumbers: Set<Int>) {
        viewModelScope.launch {
            verseNumbers.forEach { verse ->
                repository.addBookmark(bookId, chapter, verse)
            }
        }
    }

    fun addNotes(bookId: Int, chapter: Int, verseNumbers: Set<Int>, noteText: String) {
        viewModelScope.launch {
            repository.addNote(bookId, chapter, verseNumbers, noteText)
        }
    }

    fun addHighlights(bookId: Int, chapter: Int, verseNumbers: Set<Int>, colorHex: String) {
        viewModelScope.launch {
            verseNumbers.forEach { verse ->
                repository.setHighlight(bookId, chapter, verse, colorHex)
            }
        }
    }

    fun removeHighlights(bookId: Int, chapter: Int, verseNumbers: Set<Int>) {
        viewModelScope.launch {
            verseNumbers.forEach { verse ->
                repository.removeHighlight(bookId, chapter, verse)
            }
        }
    }

    fun removeHighlight(highlight: Highlight) {
        viewModelScope.launch {
            repository.deleteHighlight(highlight)
        }
    }

    fun removeNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    suspend fun getVerseText(bookId: Int, chapter: Int, verse: Int): String? {
        return repository.getVerseText(bookId, chapter, verse)
    }

    suspend fun getVerseTextForNote(note: Note): String? {
        return repository.getVerseTextForNote(note)
    }

    fun removeBookmark(bookmark: Bookmark) {
        viewModelScope.launch {
            repository.toggleBookmark(bookmark.bookId, bookmark.chapter, bookmark.verse, isBookmarked = true)
        }
    }

    fun checkDailyVerse(onVerseReady: (DailyVerseData) -> Unit) {
        viewModelScope.launch {
            val userPrefs = UserPreferencesRepository(getApplication())
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val lastDate = userPrefs.lastDailyVerseDateFlow.first()
            if (lastDate != today) {
                val randomVerse = repository.getRandomVerse()
                if (randomVerse != null) {
                    val book = repository.getBookById(randomVerse.bookId)
                    if (book != null) {
                        userPrefs.setLastDailyVerseDate(today)
                        onVerseReady(DailyVerseData(randomVerse, book))
                    }
                }
            }
        }
    }
}

data class DailyVerseData(
    val verse: Verse,
    val book: Book
)
