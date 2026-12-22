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

    private val _showSearchResults = MutableStateFlow(true)
    val showSearchResults: StateFlow<Boolean> =
        _showSearchResults.asStateFlow()

    val searchResults: StateFlow<List<BibleSearchResult>>

    private val _searchEnabled = MutableStateFlow(false)
    private val _searchRequest = MutableStateFlow(0)

    init {
        val db = BibleDatabase.getDatabase(application)
        repository = BibleRepository(db.bibleDao())

        val criteriaFlow = combine(
            searchQuery.debounce(300).distinctUntilChanged(),
            searchScope,
            selectedBookId,
            selectedChapter,
            _searchEnabled
        ) { query, scope, bookId, chapter, enabled ->
            if (!enabled) {
                null
            } else {
                VerseSearchCriteria(
                    query = query.trim(),
                    scope = scope,
                    bookId = bookId,
                    chapter = chapter
                )
            }
        }

        _searchRequest
            .map { request ->
                if (request == 0 || !_searchEnabled.value) {
                    null
                } else {
                    VerseSearchCriteria(
                        query = searchQuery.value.trim(),
                        scope = searchScope.value,
                        bookId = selectedBookId.value,
                        chapter = selectedChapter.value
                    )
                }
            }
            .flatMapLatest { criteria ->

                if (
                    criteria == null ||
                    criteria.query.isBlank() ||
                    criteria.bookId == -1
                ) {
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
            ).also {
                searchResults = it
            }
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
        searchQuery.value = query

        if (query.isBlank()) {
            _isSearching.value = false
            _searchEnabled.value = false
        }
    }

    fun setSearchScope(scope: VerseSearchScope) {
        if (searchScope.value != scope) {
            _searchEnabled.value = false
            _isSearching.value = false
            searchScope.value = scope
            _searchRequest.value++
        }
    }

    fun performSearch() {
        if (searchQuery.value.isBlank() || _isSearching.value) return

        _searchEnabled.value = true
        _isSearching.value = true
        _searchRequest.value++
    }

    fun clearSearch() {
        searchQuery.value = ""
        _searchEnabled.value = false
        _isSearching.value = false
        _searchRequest.value++
    }
}




private fun containsWholeWord(text: String, query: String): Boolean {
    val pattern = Regex(
        """(?<![\p{L}\p{N}_])${Regex.escape(query.trim())}(?![\p{L}\p{N}_])""",
        RegexOption.IGNORE_CASE
    )

    return pattern.containsMatchIn(text)
}