package com.johnsamte.laisiangthou.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.johnsamte.laisiangthou.data.local.BibleDatabase
import com.johnsamte.laisiangthou.data.repository.BibleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

enum class VerseSearchScope {
    WHOLE_BOOK,
    WHOLE_CHAPTER
}

private data class VerseSearchCriteria(
    val query: String,
    val scope: VerseSearchScope,
    val bookId: Int,
    val chapter: Int
)

class SearchVerseViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository: BibleRepository

    private val searchQuery = MutableStateFlow("")
    private val searchScope =
        MutableStateFlow(VerseSearchScope.WHOLE_CHAPTER)

    private val selectedBookId = MutableStateFlow(-1)
    private val selectedChapter = MutableStateFlow(1)

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    val searchResults: StateFlow<List<BibleSearchResult>>

    init {
        val db = BibleDatabase.getDatabase(application)
        repository = BibleRepository(db.bibleDao())

        val criteriaFlow = combine(
            searchQuery
                .debounce(300)
                .distinctUntilChanged(),
            searchScope,
            selectedBookId,
            selectedChapter
        ) { query, scope, bookId, chapter ->
            VerseSearchCriteria(
                query = query.trim(),
                scope = scope,
                bookId = bookId,
                chapter = chapter
            )
        }

        searchResults = criteriaFlow
            .flatMapLatest { criteria ->

                if (criteria.query.isBlank() || criteria.bookId == -1) {
                    flowOf(emptyList())
                } else {
                    val versesFlow = when (criteria.scope) {
                        VerseSearchScope.WHOLE_BOOK ->
                            repository.getVersesForBook(criteria.bookId)

                        VerseSearchScope.WHOLE_CHAPTER ->
                            repository.getVerses(
                                criteria.bookId,
                                criteria.chapter
                            )
                    }

                    versesFlow.map { verses ->
                        verses.filter { verse ->
                            containsWholeWord(
                                verse.text,
                                criteria.query
                            )
                        }
                    }
                }
            }
            .combine(repository.getBooks()) { verses, books ->
                val bookMap = books.associateBy { it.id }

                verses.mapNotNull { verse ->
                    bookMap[verse.bookId]?.let { book ->
                        BibleSearchResult(
                            book = book,
                            verse = verse
                        )
                    }
                }
            }
            .onEach {
                _isSearching.value = false
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun setSearchLocation(bookId: Int, chapter: Int) {
        if (
            selectedBookId.value != bookId ||
            selectedChapter.value != chapter
        ) {
            _isSearching.value = searchQuery.value.isNotBlank()
        }

        selectedBookId.value = bookId
        selectedChapter.value = chapter
    }

    fun updateSearchQuery(query: String) {
        val trimmedQuery = query.trim()

        if (trimmedQuery.isBlank()) {
            _isSearching.value = false
        } else if (trimmedQuery != searchQuery.value.trim()) {
            _isSearching.value = true
        }

        searchQuery.value = query
    }

    fun setSearchScope(scope: VerseSearchScope) {
        if (searchScope.value != scope) {
            _isSearching.value = searchQuery.value.isNotBlank()
        }

        searchScope.value = scope
    }

    fun clearSearch() {
        searchQuery.value = ""
        _isSearching.value = false
    }
}

private fun containsWholeWord(text: String, query: String): Boolean {
    val pattern = Regex(
        """(?<![\p{L}\p{N}_])${Regex.escape(query.trim())}(?![\p{L}\p{N}_])""",
        RegexOption.IGNORE_CASE
    )

    return pattern.containsMatchIn(text)
}