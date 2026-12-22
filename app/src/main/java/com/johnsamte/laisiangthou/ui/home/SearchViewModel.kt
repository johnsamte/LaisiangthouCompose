package com.johnsamte.laisiangthou.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.johnsamte.laisiangthou.data.local.BibleDatabase
import com.johnsamte.laisiangthou.data.model.Book
import com.johnsamte.laisiangthou.data.model.Verse
import com.johnsamte.laisiangthou.data.repository.BibleRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*

data class BibleSearchResult(
    val book: Book,
    val verse: Verse
)

class SearchViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository: BibleRepository

    private val searchQuery = MutableStateFlow("")

    val books: StateFlow<List<Book>>

    val searchResults: StateFlow<List<BibleSearchResult>>

    init {
        val db = BibleDatabase.getDatabase(application)
        repository = BibleRepository(db.bibleDao())

        books = repository.getBooks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        searchResults = searchQuery
            .debounce(300)
            .distinctUntilChanged()
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    flowOf(emptyList())
                } else {
                    repository.searchVerses(query.trim())
                }
            }
            .combine(books) { verses, bookList ->

                val bookMap = bookList.associateBy { it.id }

                verses.mapNotNull { verse ->
                    bookMap[verse.bookId]?.let { book ->
                        BibleSearchResult(
                            book = book,
                            verse = verse
                        )
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    suspend fun findBibleReference(query: String): BibleSearchResult? {

        val match = Regex(
            """^(.+?)\s+(\d+):(\d+)$"""
        ).matchEntire(query.trim()) ?: return null

        val requestedBook = match.groupValues[1]
            .lowercase()
            .filter { it.isLetterOrDigit() }

        val chapter = match.groupValues[2].toIntOrNull() ?: return null
        val verseNumber = match.groupValues[3].toIntOrNull() ?: return null

        if (chapter < 1 || verseNumber < 1) return null

        // Find the book by its full name or abbreviation
        val bookList = repository.getBooks().first()

        val book = bookList.firstOrNull { candidate ->

            val fullName = candidate.name
                .lowercase()
                .filter { it.isLetterOrDigit() }

            val abbreviation = candidate.abbreviation
                .lowercase()
                .filter { it.isLetterOrDigit() }

            requestedBook == fullName ||
                    requestedBook == abbreviation
        } ?: return null

        // Find the requested verse
        val verses = repository
            .getVerses(book.id, chapter)
            .first()

        val foundVerse = verses.firstOrNull {
            it.verse == verseNumber
        } ?: return null

        return BibleSearchResult(
            book = book,
            verse = foundVerse
        )
    }
}

