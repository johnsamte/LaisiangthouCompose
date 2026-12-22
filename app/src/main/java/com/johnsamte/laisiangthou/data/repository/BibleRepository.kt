package com.johnsamte.laisiangthou.data.repository

import com.johnsamte.laisiangthou.data.local.BibleDao
import com.johnsamte.laisiangthou.data.model.Book
import com.johnsamte.laisiangthou.data.model.Bookmark
import com.johnsamte.laisiangthou.data.model.Highlight
import com.johnsamte.laisiangthou.data.model.Note
import com.johnsamte.laisiangthou.data.model.Verse
import kotlinx.coroutines.flow.Flow

class BibleRepository(
    private val bibleDao: BibleDao
) {
    fun getBooks(): Flow<List<Book>> = bibleDao.getBooksFlow()

    suspend fun getBookById(bookId: Int): Book? = bibleDao.getBookById(bookId)

    fun getVerses(bookId: Int, chapter: Int): Flow<List<Verse>> =
        bibleDao.getVersesForChapterFlow(bookId, chapter)

    // Get all verses from an entire book
    fun getVersesForBook(bookId: Int): Flow<List<Verse>> =
        bibleDao.getVersesForBookFlow(bookId)

    suspend fun getVerseText(bookId: Int, chapter: Int, verse: Int): String? =
        bibleDao.getVerse(bookId, chapter, verse)?.text

    suspend fun getRandomVerse(): Verse? = bibleDao.getRandomVerse()

    fun searchVerses(query: String, testamentFilter: String? = null): Flow<List<Verse>> {
        return if (testamentFilter.isNullOrBlank() || testamentFilter == "ALL") {
            bibleDao.searchVersesFlow(query)
        } else {
            bibleDao.searchVersesByTestamentFlow(query, testamentFilter)
        }
    }

    // User data
    fun getBookmarks(): Flow<List<Bookmark>> = bibleDao.getBookmarksFlow()

    fun getBookmarksForChapter(bookId: Int, chapter: Int): Flow<List<Bookmark>> =
        bibleDao.getBookmarksForChapterFlow(bookId, chapter)

    fun isBookmarked(bookId: Int, chapter: Int, verse: Int): Flow<Boolean> =
        bibleDao.isBookmarkedFlow(bookId, chapter, verse)

    suspend fun addBookmark(bookId: Int, chapter: Int, verse: Int) {
        bibleDao.insertBookmark(Bookmark(bookId = bookId, chapter = chapter, verse = verse))
    }

    suspend fun toggleBookmark(bookId: Int, chapter: Int, verse: Int, isBookmarked: Boolean) {
        if (isBookmarked) {
            bibleDao.deleteBookmarkByLocation(bookId, chapter, verse)
        } else {
            bibleDao.insertBookmark(Bookmark(bookId = bookId, chapter = chapter, verse = verse))
        }
    }

    fun getHighlights(): Flow<List<Highlight>> = bibleDao.getHighlightsFlow()

    fun getHighlightsForChapter(bookId: Int, chapter: Int): Flow<List<Highlight>> =
        bibleDao.getHighlightsForChapterFlow(bookId, chapter)

    suspend fun setHighlight(bookId: Int, chapter: Int, verse: Int, colorHex: String) {
        bibleDao.insertHighlight(
            Highlight(bookId = bookId, chapter = chapter, verse = verse, colorHex = colorHex)
        )
    }

    suspend fun removeHighlight(bookId: Int, chapter: Int, verse: Int) {
        bibleDao.deleteHighlightByLocation(bookId, chapter, verse)
    }

    suspend fun deleteHighlight(highlight: Highlight) {
        bibleDao.deleteHighlight(highlight)
    }

    fun getNotes(): Flow<List<Note>> = bibleDao.getNotesFlow()

    fun getNotesForChapter(bookId: Int, chapter: Int): Flow<List<Note>> =
        bibleDao.getNotesForChapterFlow(bookId, chapter)

    suspend fun addNote(
        bookId: Int,
        chapter: Int,
        verseNumbers: Set<Int>,
        noteText: String
    ) {
        if (verseNumbers.isEmpty()) return
        val sorted = verseNumbers.sorted()
        val primaryVerse = sorted.first()
        val formattedRanges = formatVerseNumbers(sorted)

        bibleDao.insertNote(
            Note(
                bookId = bookId,
                chapter = chapter,
                verse = primaryVerse,
                verseNumbers = formattedRanges,
                noteText = noteText
            )
        )
    }

    suspend fun getVerseTextForNote(note: Note): String? {
        if (note.verseNumbers.isNotBlank()) {
            val numbersList = parseVerseNumbers(note.verseNumbers)
            if (numbersList.isNotEmpty()) {
                val chapterVerses = bibleDao.getVersesForChapter(note.bookId, note.chapter)
                val verseMap = chapterVerses.associateBy { it.verse }
                val selectedTexts = numbersList.mapNotNull { vNum ->
                    verseMap[vNum]?.let { v ->
                        val cleanText = v.text.replace("\\n", " ").replace("\r", "").trim()
                        if (numbersList.size > 1) "${v.verse} $cleanText" else cleanText
                    }
                }
                if (selectedTexts.isNotEmpty()) {
                    return selectedTexts.joinToString("\n")
                }
            }
        }
        return getVerseText(note.bookId, note.chapter, note.verse)
    }

    suspend fun deleteNote(note: Note) {
        bibleDao.deleteNote(note)
    }
}

fun parseVerseNumbers(verseNumbersStr: String): List<Int> {
    if (verseNumbersStr.isBlank()) return emptyList()
    val result = mutableListOf<Int>()
    val parts = verseNumbersStr.split(",")
    for (part in parts) {
        val trimmed = part.trim()
        if (trimmed.contains("-")) {
            val rangeParts = trimmed.split("-")
            if (rangeParts.size == 2) {
                val start = rangeParts[0].trim().toIntOrNull()
                val end = rangeParts[1].trim().toIntOrNull()
                if (start != null && end != null && start <= end) {
                    for (v in start..end) {
                        result.add(v)
                    }
                }
            }
        } else {
            trimmed.toIntOrNull()?.let { result.add(it) }
        }
    }
    return result.distinct().sorted()
}

fun formatVerseNumbers(verses: List<Int>): String {
    if (verses.isEmpty()) return ""

    val sortedVerses = verses.distinct().sorted()
    val ranges = mutableListOf<String>()

    var start = sortedVerses.first()
    var end = start

    for (i in 1 until sortedVerses.size) {
        val current = sortedVerses[i]

        if (current == end + 1) {
            end = current
        } else {
            ranges.add(if (start == end) "$start" else "$start-$end")
            start = current
            end = current
        }
    }

    ranges.add(if (start == end) "$start" else "$start-$end")

    return ranges.joinToString(", ")
}
