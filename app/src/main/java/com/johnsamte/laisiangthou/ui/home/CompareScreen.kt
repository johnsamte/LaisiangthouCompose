package com.johnsamte.laisiangthou.ui.home

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.johnsamte.laisiangthou.data.local.KjvCache
import com.johnsamte.laisiangthou.data.model.Book
import com.johnsamte.laisiangthou.data.model.Verse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(
    modifier: Modifier,
    book: Book,
    chapter: Int,
    verses: List<Verse>,
    onBackClick: () -> Unit
) {
    val verseNumber = formatVerseNumbers(verses)
    val kjvBookName = bibleBookMapping[book.name]

    val context = LocalContext.current

    val kjvCache = remember { KjvCache(context.applicationContext) }
    var kjvText by remember { mutableStateOf("") }
    var isKjvLoading by remember { mutableStateOf(false) }
    var kjvError by remember { mutableStateOf<String?>(null) }

    var webText by remember { mutableStateOf("") }
    var isWebLoading by remember { mutableStateOf(false) }
    var webError by remember { mutableStateOf<String?>(null) }

    var bbeText by remember { mutableStateOf("") }
    var isBbeLoading by remember { mutableStateOf(false) }
    var bbeError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(book.name, chapter, verses) {

        if (kjvBookName == null || verses.isEmpty()) {
            kjvText = ""
            kjvError = "Book mapping not found."
            return@LaunchedEffect
        }

        isKjvLoading = true
        kjvError = null
        kjvText = ""

        try {
            val selectedVerses = verses
                .distinctBy { it.verse }
                .sortedBy { it.verse }

            val result = selectedVerses.map { verse ->

                val cachedText = withContext(Dispatchers.IO) {
                    kjvCache.getVerse(
                        book = kjvBookName,
                        chapter = chapter,
                        verse = verse.verse
                    )
                }

                if (cachedText != null) {
                    cachedText
                } else {

                    val downloadedText = fetchKjvVerse(
                        bookName = kjvBookName,
                        chapter = chapter,
                        verse = verse.verse
                    )

                    withContext(Dispatchers.IO) {
                        kjvCache.saveVerse(
                            book = kjvBookName,
                            chapter = chapter,
                            verse = verse.verse,
                            text = downloadedText
                        )
                    }

                    downloadedText
                }
            }

            kjvText = result.joinToString("\n\n")

        } catch (e: Exception) {

            Log.e("CompareScreen", "KJV fetch failed", e)

            kjvError = "Unable to load KJV. Please check your internet connection."

        } finally {
            isKjvLoading = false
        }
    }
    LaunchedEffect(book.name, chapter, verses) {

        if (kjvBookName == null || verses.isEmpty()) {
            webText = ""
            webError = "Book mapping not found."
            return@LaunchedEffect
        }

        isWebLoading = true
        webError = null
        webText = ""

        try {
            val selectedVerses = verses
                .distinctBy { it.verse }
                .sortedBy { it.verse }

            val result = selectedVerses.map { verse ->

                val cachedText = withContext(Dispatchers.IO) {
                    kjvCache.getVerse(
                        book = kjvBookName,
                        chapter = chapter,
                        verse = verse.verse,
                        translation = "web"
                    )
                }

                if (cachedText != null) {
                    cachedText
                } else {

                    val downloadedText = fetchKjvVerse(
                        bookName = kjvBookName,
                        chapter = chapter,
                        verse = verse.verse,
                        translation = "web"
                    )

                    withContext(Dispatchers.IO) {
                        kjvCache.saveVerse(
                            book = kjvBookName,
                            chapter = chapter,
                            verse = verse.verse,
                            text = downloadedText,
                            translation = "web"
                        )
                    }

                    downloadedText
                }
            }

            webText = result.joinToString("\n\n")

        } catch (e: Exception) {

            Log.e("CompareScreen", "WEB fetch failed", e)

            webError = "Unable to load WEB. Please check your internet connection."

        } finally {
            isWebLoading = false
        }
    }

    LaunchedEffect(book.name, chapter, verses) {

        if (kjvBookName == null || verses.isEmpty()) {
            bbeText = ""
            bbeError = "Book mapping not found."
            return@LaunchedEffect
        }

        isBbeLoading = true
        bbeError = null
        bbeText = ""

        try {
            val selectedVerses = verses
                .distinctBy { it.verse }
                .sortedBy { it.verse }

            val result = selectedVerses.map { verse ->

                val cachedText = withContext(Dispatchers.IO) {
                    kjvCache.getVerse(
                        book = kjvBookName,
                        chapter = chapter,
                        verse = verse.verse,
                        translation = "bbe"
                    )
                }

                if (cachedText != null) {
                    cachedText
                } else {
                    val downloadedText = fetchKjvVerse(
                        bookName = kjvBookName,
                        chapter = chapter,
                        verse = verse.verse,
                        translation = "bbe"
                    )

                    withContext(Dispatchers.IO) {
                        kjvCache.saveVerse(
                            book = kjvBookName,
                            chapter = chapter,
                            verse = verse.verse,
                            text = downloadedText,
                            translation = "bbe"
                        )
                    }

                    downloadedText
                }
            }

            bbeText = result.joinToString("\n\n")

        } catch (e: Exception) {

            Log.e("CompareScreen", "BBE fetch failed", e)

            bbeError = "Unable to load BBE. Please check your internet connection."

        } finally {
            isBbeLoading = false
        }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
           LargeTopAppBar(
                title = {
                    Text (
                        text = "${book.name} $chapter:$verseNumber",
                        style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },

                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

             Text(
              text = "Pathian Laisiangthou",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary
              )
            Spacer(modifier = Modifier.height(16.dp))
            verses.forEach { verse ->

                Text(
                    text = verse.text
                        .replace("\\n", " ")
                        .replace("\n\n", " ")
                        .replace("\n", " ")
                        .replace(Regex("[ \t]+"), " ")
                        .trim(),
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                text = "King James Version (KJV)",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            when {
                isKjvLoading -> {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }

                kjvError != null -> {

                    Text(
                        text = kjvError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                kjvText.isNotBlank() -> {

                    Text(
                        text = kjvText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                text = "World English Bible (WEB)",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            when {
                isWebLoading -> {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }

                webError != null -> {

                    Text(
                        text = webError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                webText.isNotBlank() -> {

                    Text(
                        text = webText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                text = "Bible In Basic English (BBE)",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            when {
                isBbeLoading -> {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }

                bbeError != null -> {

                    Text(
                        text = webError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                bbeText.isNotBlank() -> {

                    Text(
                        text = webText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

        }
    }
}
private fun formatVerseNumbers(verses: List<Verse>): String {
    val numbers = verses
        .map { it.verse }
        .distinct()
        .sorted()

    if (numbers.isEmpty()) return ""

    val ranges = mutableListOf<String>()
    var start = numbers.first()
    var end = start

    for (i in 1 until numbers.size) {
        val current = numbers[i]

        if (current == end + 1) {
            end = current
        } else {
            ranges.add(
                if (start == end) "$start" else "$start-$end"
            )
            start = current
            end = current
        }
    }

    ranges.add(
        if (start == end) "$start" else "$start-$end"
    )

    return ranges.joinToString(", ")
}

private suspend fun fetchKjvVerse(
    bookName: String,
    chapter: Int,
    verse: Int,
    translation: String = "kjv"
): String = withContext(Dispatchers.IO) {

    val reference = "$bookName+$chapter:$verse"

    val encodedReference = URLEncoder.encode(
        reference,
        "UTF-8"
    )

    val url = URL(
        "https://bible-api.com/$encodedReference?translation=$translation"
    )

    val connection = url.openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 15000

        val responseCode = connection.responseCode

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw Exception("API error: $responseCode")
        }

        val response = connection.inputStream
            .bufferedReader()
            .use { it.readText() }

        val json = JSONObject(response)

        json.getString("text")
            .replace("\\n", " ")
            .replace("\n\n", " ")
            .replace("\n", " ")
            .trim()

    } finally {
        connection.disconnect()
    }
}

private val bibleBookMapping = mapOf(
    "Genesis" to "Genesis",
    "Eksodas" to "Exodus",
    "Levitikas" to "Leviticus",
    "Nambars" to "Numbers",
    "Diuteronomi" to "Deuteronomy",
    "Joshua" to "Joshua",
    "Vaihawmte" to "Judges",
    "Ruth" to "Ruth",
    "1 Samuel" to "1 Samuel",
    "2 Samuel" to "2 Samuel",
    "1 Kumpipate" to "1 Kings",
    "2 Kumpipate" to "2 Kings",
    "1 Kronikil" to "1 Chronicles",
    "2 Kronikil" to "2 Chronicles",
    "Ezra" to "Ezra",
    "Nehemiah" to "Nehemiah",
    "Esther" to "Esther",
    "Job" to "Job",
    "Sam" to "Psalms",
    "Paunakte" to "Proverbs",
    "Eklisiasti" to "Ecclesiastes",
    "Solomon Late" to "Song of Solomon",
    "Isai" to "Isaiah",
    "Jeremiah" to "Jeremiah",
    "Kahlate" to "Lamentations",
    "Ezekiel" to "Ezekiel",
    "Daniel" to "Daniel",
    "Hosia" to "Hosea",
    "Joel" to "Joel",
    "Amos" to "Amos",
    "Obadiah" to "Obadiah",
    "Jonah" to "Jonah",
    "Mikah" to "Micah",
    "Nahum" to "Nahum",
    "Habakkuk" to "Habakkuk",
    "Zephaniah" to "Zephaniah",
    "Haggai" to "Haggai",
    "Zekariah" to "Zechariah",
    "Malaki" to "Malachi",
    "Matthai" to "Matthew",
    "Marka" to "Mark",
    "Luka" to "Luke",
    "Johan" to "John",
    "Nasepte" to "Acts",
    "Romete" to "Romans",
    "1 Korinthte" to "1 Corinthians",
    "2 Korinthte" to "2 Corinthians",
    "Galatiate" to "Galatians",
    "Ephesate" to "Ephesians",
    "Philippite" to "Philippians",
    "Kolosate" to "Colossians",
    "1 Thessalonikate" to "1 Thessalonians",
    "2 Thessalonikate" to "2 Thessalonians",
    "1 Timothi" to "1 Timothy",
    "2 Timothi" to "2 Timothy",
    "Titas" to "Titus",
    "Philemon" to "Philemon",
    "Hebrute" to "Hebrews",
    "Jakob" to "James",
    "1 Peter" to "1 Peter",
    "2 Peter" to "2 Peter",
    "1 Johan" to "1 John",
    "2 Johan" to "2 John",
    "3 Johan" to "3 John",
    "Juda" to "Jude",
    "Kilakna" to "Revelation"
)
