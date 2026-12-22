package com.johnsamte.laisiangthou.ui.home

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.FormatColorReset
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.johnsamte.laisiangthou.R
import com.johnsamte.laisiangthou.data.model.Book
import com.johnsamte.laisiangthou.data.repository.parseVerseNumbers
import com.johnsamte.laisiangthou.ui.share.ImageShareDialog
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseTextScreen(
    book: Book,
    chapter: Int,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
    targetVerseNumber: Int? = null,
    allBooks: List<Book> = emptyList(),
    onChapterChange: (Book, Int) -> Unit = { _, _ -> },
    onBookmarkIconClick: () -> Unit = {},
    onNoteIconClick: () -> Unit = {},
    onHighlightIconClick: () -> Unit = {},
    onBackClick: () -> Unit,
    onSearchVerseClick: () -> Unit = {}

) {
    val verses by viewModel.getVersesForChapter(book.id, chapter)
        .collectAsState(initial = emptyList())

    val bookmarkedVerses by viewModel.getBookmarksForChapter(book.id, chapter)
        .collectAsState(initial = emptyList())

    val bookmarkedVerseNumbers = remember(bookmarkedVerses) {
        bookmarkedVerses.map { it.verse }.toSet()
    }

    val notesForChapter by viewModel.getNotesForChapter(book.id, chapter)
        .collectAsState(initial = emptyList())

    val notedVerseNumbers = remember(notesForChapter) {
        notesForChapter.flatMap { note ->
            if (note.verseNumbers.isNotBlank()) {
                parseVerseNumbers(note.verseNumbers)
            } else {
                listOf(note.verse)
            }
        }.toSet()
    }

    val highlightsForChapter by viewModel.getHighlightsForChapter(book.id, chapter)
        .collectAsState(initial = emptyList())

    val highlightedVerseMap = remember(highlightsForChapter) {
        highlightsForChapter.associateBy { it.verse }
    }

    val context = LocalContext.current

    var selectedVerseNumber by remember(targetVerseNumber, book.id, chapter) {
        mutableStateOf(targetVerseNumber)
    }

    var selectedVerseNumbers by remember(book.id, chapter) {
        mutableStateOf(setOf<Int>())
    }

    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showColorPickerDialog by remember { mutableStateOf(false) }
    var showImageShareDialog by remember { mutableStateOf(false) }
    var showCompareScreen by rememberSaveable { mutableStateOf(false) }


    var hasAutoScrolled by remember(targetVerseNumber, book.id, chapter) {
        mutableStateOf(false)
    }

    val scrollState = rememberScrollState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var highlightAlpha by remember { mutableFloatStateOf(1f) }

    var showActionsMenu by remember { mutableStateOf(false) }

    var fontSize by remember { mutableFloatStateOf(18f) }


    // Calculate previous and next chapter targets
    val previousTarget = remember(book, chapter, allBooks) {
        if (chapter > 1) {
            Pair(book, chapter - 1)
        } else {
            val prevBook = allBooks.find { it.id == book.id - 1 }
            if (prevBook != null) {
                Pair(prevBook, prevBook.totalChapters)
            } else {
                null
            }
        }
    }

    val nextTarget = remember(book, chapter, allBooks) {
        if (chapter < book.totalChapters) {
            Pair(book, chapter + 1)
        } else {
            val nextBook = allBooks.find { it.id == book.id + 1 }
            if (nextBook != null) {
                Pair(nextBook, 1)
            } else {
                null
            }
        }
    }

    // Horizontal swipe gesture detection
    var totalDragX by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 90.dp.toPx() }

    val swipeModifier = Modifier.pointerInput(book.id, chapter, allBooks) {
        detectHorizontalDragGestures(
            onDragStart = { totalDragX = 0f },
            onDragEnd = {
                if (totalDragX < -swipeThresholdPx) {
                    // Swiped LEFT -> Go to Next Chapter
                    nextTarget?.let { (nb, nc) ->
                        onChapterChange(nb, nc)
                    }
                } else if (totalDragX > swipeThresholdPx) {
                    // Swiped RIGHT -> Go to Previous Chapter
                    previousTarget?.let { (pb, pc) ->
                        onChapterChange(pb, pc)
                    }
                }
                totalDragX = 0f
            },
            onDragCancel = { totalDragX = 0f },
            onHorizontalDrag = { change, dragAmount ->
                change.consume()
                totalDragX += dragAmount
            }
        )
    }

    // Fade out initial highlight after 2.5 seconds
    LaunchedEffect(selectedVerseNumber) {
        if (selectedVerseNumber != null) {
            highlightAlpha = 1f

            delay(2000.milliseconds)

            animate(
                initialValue = 1f,
                targetValue = 0f,
                animationSpec = tween(durationMillis = 2000)
            ) { value, _ ->
                highlightAlpha = value
            }

            selectedVerseNumber = null
            highlightAlpha = 1f
        }
    }

    if (showCompareScreen) {
        CompareScreen(
            modifier = modifier,
            book = book,
            chapter = chapter,
            verses = verses.filter {
                selectedVerseNumbers.contains(it.verse)
            }.sortedBy { it.verse },
            onBackClick = {
                showCompareScreen = false
            }
        )
    }
    else {

        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .then(swipeModifier)
                .nestedScroll(scrollBehavior.nestedScrollConnection),

            topBar = {
                LargeTopAppBar(
                    title = {
                        Text(
                            text = "${book.name} $chapter",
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
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    actions = {

                        Box {
                            Row {
                                IconButton(
                                    onClick = onSearchVerseClick
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search"
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        showActionsMenu = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "More actions",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showActionsMenu,
                                onDismissRequest = {
                                    showActionsMenu = false
                                },
                                offset = DpOffset(x = (-8).dp, y = 4.dp),
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 12.dp)
                                    .width(210.dp),
                                shape = RoundedCornerShape(16.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                tonalElevation = 4.dp

                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text("Goto Bookmarks")
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.BookmarkBorder,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showActionsMenu = false
                                        onBookmarkIconClick()
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text("Goto Notes")
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Notes,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showActionsMenu = false
                                        onNoteIconClick()
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text("Goto Highlights")
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Highlight,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showActionsMenu = false
                                        onHighlightIconClick()
                                    }
                                )

                                HorizontalDivider()

                                Column(
                                    modifier = Modifier
                                        .width(230.dp)
                                        .padding(top = 12.dp)
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Column(
                                                modifier = Modifier.width(230.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("Text size")

                                                    Text(
                                                        text = "${fontSize.toInt()} sp",
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }

                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = "A−",
                                                        fontSize = 12.sp
                                                    )

                                                    Slider(
                                                        value = fontSize,
                                                        onValueChange = {
                                                            fontSize = it
                                                        },
                                                        valueRange = 12f..32f,
                                                        modifier = Modifier.weight(1f)
                                                    )

                                                    Text(
                                                        text = "A+",
                                                        fontSize = 20.sp
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            // No action needed
                                        }
                                    )
                                }
                            }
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

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = Pair(book.id, chapter),
                    transitionSpec = {
                        val (oldBookId, oldChapter) = initialState
                        val (newBookId, newChapter) = targetState
                        val isGoingForward =
                            newBookId > oldBookId || (newBookId == oldBookId && newChapter > oldChapter)
                        if (isGoingForward) {
                            (slideInHorizontally { width -> width } + fadeIn(tween(300))).togetherWith(
                                slideOutHorizontally { width -> -width } + fadeOut(tween(300))
                            )
                        } else {
                            (slideInHorizontally { width -> -width } + fadeIn(tween(300))).togetherWith(
                                slideOutHorizontally { width -> width } + fadeOut(tween(300))
                            )
                        }
                    },
                    label = "ChapterSwipeTransition",
                    modifier = Modifier.fillMaxSize()
                ) { (_, _) ->

                    if (verses.isEmpty()) {

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                    } else {

                        // Process database text and collect all five title fields
                        val formattedVerses = remember(verses) {
                            verses.map { verse ->

                                val titles = listOf(
                                    verse.title,
                                    verse.title0,
                                    verse.title1,
                                    verse.title2,
                                    verse.title3
                                ).mapIndexedNotNull { index, title ->
                                    title?.trim()
                                        ?.takeIf { it.isNotEmpty() }
                                        ?.let { index to it }
                                }

                                val rawText = verse.text
                                    .replace("\\n", "\n")
                                    .replace("\r", "")

                                val content = rawText.trimEnd()

                                val suffix = if (rawText.endsWith("\n\n")) {
                                    "\n\n"
                                } else if (rawText.endsWith("\n")) {
                                    "\n"
                                } else {
                                    " "
                                }

                                Triple(
                                    verse.verse,
                                    titles,
                                    content to suffix
                                )
                            }
                        }

                        // Calculate accurate verse offsets, including titles, bookmark icon, and note icon prefix
                        val verseOffsetRanges =
                            remember(formattedVerses, bookmarkedVerseNumbers, notedVerseNumbers) {
                                val ranges = mutableListOf<Triple<Int, Int, Int>>()
                                var currentOffset = 0

                                formattedVerses.forEachIndexed { index, (verseNum, titles, textParts) ->

                                    val (content, suffix) = textParts
                                    val isBookmarked = bookmarkedVerseNumbers.contains(verseNum)
                                    val isNoted = notedVerseNumbers.contains(verseNum)

                                    // One newline before a title if it is not the first verse
                                    if (titles.isNotEmpty() && index > 0) {
                                        currentOffset += 2
                                    }

                                    // Account for all title lines and their newlines
                                    titles.forEach { (_, title) ->
                                        currentOffset += title.length + 1
                                    }

                                    // Verse starts immediately after its title block
                                    val bmPrefix = if (isBookmarked) "\uFFFC " else ""
                                    val notePrefix = if (isNoted) "\uFFFC " else ""
                                    val numStr = "$bmPrefix$notePrefix$verseNum "
                                    val start = currentOffset

                                    currentOffset += numStr.length + content.length

                                    // Skip the previous verse's suffix when a title follows
                                    val nextHasTitles =
                                        formattedVerses.getOrNull(index + 1)?.second?.isNotEmpty() == true

                                    if (!nextHasTitles) {
                                        currentOffset += suffix.length
                                    }

                                    ranges.add(Triple(verseNum, start, currentOffset))
                                }

                                ranges
                            }

                        val isDark = isSystemInDarkTheme()

                        val primaryColor = MaterialTheme.colorScheme.primary
                        val onSurfaceColor = MaterialTheme.colorScheme.onSurface

                        val highlightBgColor = if (isDark) {
                            Color(0xFFFFD54F).copy(alpha = 0.35f)
                        } else {
                            Color(0xFFFFE082).copy(alpha = 0.6f)
                        }

                        val italicWords = listOf(
                            "Selah",
                            "Higgaion",
                            "Pasal'",
                            "Numei'",
                            "Elihu in adawng hi:"
                        )

                        val boldWords = listOf(
                            "Tunung Kumpipa Ding"
                        )

                        val bookmarkColor = if (isDark) Color(0xFFFF6B6B) else Color(0xFFD32F2F)
                        val noteColor = if (isDark) Color(0xFF4FC3F7) else Color(0xFF0288D1)

                        // Build continuous text with titles and verses
                        val annotatedText = remember(
                            formattedVerses,
                            selectedVerseNumber,
                            selectedVerseNumbers,
                            bookmarkedVerseNumbers,
                            notedVerseNumbers,
                            highlightedVerseMap,
                            primaryColor,
                            onSurfaceColor,
                            highlightBgColor,
                            bookmarkColor,
                            noteColor,
                            isDark
                        ) {
                            buildAnnotatedString {

                                formattedVerses.forEachIndexed { index, (verseNum, titles, textParts) ->

                                    val (content, suffix) = textParts

                                    // Display titles immediately before their verse
                                    if (titles.isNotEmpty()) {

                                        // Double newline before middle titles
                                        if (index > 0) {
                                            append("\n\n")
                                        }

                                        val titleStyles = listOf(
                                            SpanStyle(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = onSurfaceColor
                                            ),
                                            SpanStyle(
                                                fontStyle = FontStyle.Italic,
                                                fontSize = 18.sp,
                                                color = onSurfaceColor
                                            ),
                                            SpanStyle(
                                                fontStyle = FontStyle.Italic,
                                                fontSize = 15.sp,
                                                color = onSurfaceColor
                                            ),
                                            SpanStyle(
                                                fontStyle = FontStyle.Italic,
                                                fontSize = 18.sp,
                                                color = onSurfaceColor
                                            ),
                                            SpanStyle(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = onSurfaceColor
                                            )
                                        )

                                        titles.forEach { (titleIndex, title) ->

                                            pushStyle(titleStyles[titleIndex])
                                            append(title)
                                            pop()

                                            append("\n")
                                        }

                                    }

                                    val isBookmarked = bookmarkedVerseNumbers.contains(verseNum)
                                    val isNoted = notedVerseNumbers.contains(verseNum)
                                    val savedHighlight = highlightedVerseMap[verseNum]
                                    val savedHighlightColor = savedHighlight?.colorHex?.let {
                                        parseHighlightColor(
                                            it,
                                            isDark
                                        )
                                    }
                                    val isTargetVerse = verseNum == selectedVerseNumber
                                    val isSelectedByTap = selectedVerseNumbers.contains(verseNum)

                                    // System bookmark icon prefix if bookmarked
                                    if (isBookmarked) {
                                        pushStringAnnotation(
                                            tag = "BOOKMARK_ICON",
                                            annotation = verseNum.toString()
                                        )
                                        appendInlineContent(
                                            id = "BOOKMARK_ICON",
                                            alternateText = "[Bookmark]"
                                        )
                                        append(" ")
                                        pop()
                                    }

                                    // System note icon prefix if noted
                                    if (isNoted) {
                                        pushStringAnnotation(
                                            tag = "NOTE_ICON",
                                            annotation = verseNum.toString()
                                        )
                                        appendInlineContent(
                                            id = "NOTE_ICON",
                                            alternateText = "[Note]"
                                        )
                                        append(" ")
                                        pop()
                                    }

                                    // Verse number
                                    pushStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = if (isTargetVerse || (savedHighlightColor != null && !isSelectedByTap)) FontStyle.Italic else FontStyle.Normal,
                                            color = if (isTargetVerse) {
                                                Color.Red
                                            } else if (isSelectedByTap) {
                                                primaryColor
                                            } else savedHighlightColor
                                                ?: if (isBookmarked) {
                                                    bookmarkColor
                                                } else if (isNoted) {
                                                    noteColor
                                                } else {
                                                    primaryColor.copy(alpha = 0.85f)
                                                },
                                            fontSize = 15.sp
                                        )
                                    )

                                    append("$verseNum ")
                                    pop()

                                    // Verse text
                                    if (isSelectedByTap) {
                                        pushStyle(
                                            SpanStyle(
                                                background = highlightBgColor,
                                                color = onSurfaceColor
                                            )
                                        )
                                    } else if (isTargetVerse) {
                                        pushStyle(
                                            SpanStyle(
                                                color = Color.Red,
                                                fontWeight = FontWeight.Bold,
                                                fontStyle = FontStyle.Italic
                                            )
                                        )
                                    } else if (savedHighlightColor != null) {
                                        pushStyle(
                                            SpanStyle(
                                                color = savedHighlightColor,
                                                fontWeight = FontWeight.Bold,
                                                fontStyle = FontStyle.Italic
                                            )
                                        )
                                    } else {
                                        pushStyle(
                                            SpanStyle(color = onSurfaceColor)
                                        )
                                    }

                                    val specialWords = (italicWords + boldWords)
                                        .sortedByDescending { it.length }

                                    val regex = Regex(
                                        specialWords.joinToString("|") { Regex.escape(it) },
                                        RegexOption.IGNORE_CASE
                                    )

                                    var lastIndex = 0

                                    regex.findAll(content).forEach { match ->
                                        append(content.substring(lastIndex, match.range.first))

                                        val matchedText = match.value

                                        if (boldWords.any {
                                                it.equals(
                                                    matchedText,
                                                    ignoreCase = true
                                                )
                                            }) {
                                            withStyle(
                                                SpanStyle(fontWeight = FontWeight.Bold)
                                            ) {
                                                append(matchedText)
                                            }
                                        } else {
                                            withStyle(
                                                SpanStyle(fontStyle = FontStyle.Italic)
                                            ) {
                                                append(matchedText)
                                            }
                                        }

                                        lastIndex = match.range.last + 1
                                    }

                                    append(content.substring(lastIndex))

                                    pop()

                                    // Do not preserve extra blank lines before a title
                                    val nextHasTitles =
                                        formattedVerses.getOrNull(index + 1)?.second?.isNotEmpty() == true

                                    if (!nextHasTitles) {
                                        append(suffix)
                                    }
                                }
                            }
                        }

                        // Initial automatic scrolling to target verse only
                        LaunchedEffect(
                            targetVerseNumber,
                            textLayoutResult,
                            hasAutoScrolled
                        ) {

                            val layout = textLayoutResult

                            if (!hasAutoScrolled &&
                                layout != null &&
                                targetVerseNumber != null
                            ) {

                                val range = verseOffsetRanges.find {
                                    it.first == targetVerseNumber
                                }

                                if (range != null) {

                                    val line = layout.getLineForOffset(range.second)
                                    val lineTop = layout.getLineTop(line).toInt()

                                    scrollState.animateScrollTo(lineTop)

                                    hasAutoScrolled = true
                                }
                            }
                        }

                        val inlineContentMap = remember(fontSize, bookmarkColor, noteColor) {
                            mapOf(
                                "BOOKMARK_ICON" to InlineTextContent(
                                    Placeholder(
                                        width = (fontSize * 0.80f).sp,
                                        height = (fontSize * 0.80f).sp,
                                        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = "Bookmark",
                                        tint = bookmarkColor
                                    )
                                },
                                "NOTE_ICON" to InlineTextContent(
                                    Placeholder(
                                        width = (fontSize * 0.80f).sp,
                                        height = (fontSize * 0.80f).sp,
                                        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Notes,
                                        contentDescription = "Note",
                                        tint = noteColor
                                    )
                                }
                            )
                        }

                        SelectionContainer(
                            modifier = Modifier.fillMaxSize()
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                                    .padding(
                                        horizontal = 20.dp,
                                        vertical = 16.dp
                                    )
                            ) {

                                Text(
                                    text = annotatedText,
                                    inlineContent = inlineContentMap,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = fontSize.sp,
                                        lineHeight = (fontSize * 1.55f).sp
                                    ),
                                    onTextLayout = { layout ->
                                        textLayoutResult = layout
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .pointerInput(formattedVerses) {
                                            detectTapGestures { pos ->
                                                textLayoutResult?.let { layout ->
                                                    val offset = layout.getOffsetForPosition(pos)

                                                    val clickedBookmark = layout.layoutInput.text
                                                        .getStringAnnotations(
                                                            tag = "BOOKMARK_ICON",
                                                            start = offset,
                                                            end = offset
                                                        )
                                                        .firstOrNull()

                                                    val clickedNote = layout.layoutInput.text
                                                        .getStringAnnotations(
                                                            tag = "NOTE_ICON",
                                                            start = offset,
                                                            end = offset
                                                        )
                                                        .firstOrNull()

                                                    if (clickedBookmark != null) {
                                                        onBookmarkIconClick()
                                                    } else if (clickedNote != null) {
                                                        onNoteIconClick()
                                                    } else {
                                                        val clickedVerse = verseOffsetRanges.find {
                                                            offset >= it.second && offset < it.third
                                                        }
                                                        if (clickedVerse != null) {
                                                            val clickedNum = clickedVerse.first
                                                            selectedVerseNumbers =
                                                                if (selectedVerseNumbers.contains(
                                                                        clickedNum
                                                                    )
                                                                ) {
                                                                    selectedVerseNumbers - clickedNum
                                                                } else {
                                                                    selectedVerseNumbers + clickedNum
                                                                }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                )

                                //HorizontalDivider(
                                   // modifier = Modifier.padding(vertical = 20.dp),
                                   // color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                               // )
                                Image(
                                    painter = painterResource(id = R.drawable.paite),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.89.dp),
                                    contentScale = ContentScale.FillBounds
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (previousTarget != null) {
                                        val (pb, pc) = previousTarget
                                        TextButton(
                                            onClick = { onChapterChange(pb, pc) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Previous Chapter",
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${pb.abbreviation} $pc",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }

                                    if (nextTarget != null) {
                                        val (nb, nc) = nextTarget
                                        TextButton(
                                            onClick = { onChapterChange(nb, nc) }
                                        ) {
                                            Text(
                                                text = "${nb.abbreviation} $nc",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Next Chapter",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }
                                }

                                Spacer(
                                    modifier = Modifier.height(80.dp)
                                )
                            }
                        }
                    }
                }

                // Floating Selection Bottom Sheet for Multi-Selected Verses
                val selectedVersesStr = remember(selectedVerseNumbers) {
                    formatVerseRanges(selectedVerseNumbers)
                }

                AnimatedVisibility(
                    visible = selectedVerseNumbers.isNotEmpty(),
                    enter = slideInVertically { height -> height } + fadeIn(),
                    exit = slideOutVertically { height -> height } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(24.dp)
                            ),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 6.dp,
                        border = BorderStroke(
                            0.5.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Selection text on the left
                            Column(
                                modifier = Modifier.weight(0.40f)
                            ) {
                                Text(
                                    text = "${book.name} $chapter:$selectedVersesStr",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = "Taang ${selectedVerseNumbers.size} ${
                                        if (selectedVerseNumbers.size == 1) {
                                            "kia tel"
                                        } else {
                                            "telkhia!"
                                        }
                                    }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            VerticalDivider(
                                modifier = Modifier
                                    .height(36.dp)
                                    .width(2.dp),
                                thickness = 2.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            )

                            val actionScrollState = rememberScrollState()

                            // Horizontally scrollable action icons
                            Row(
                                modifier = Modifier
                                    .weight(0.60f)
                                    .horizontalScroll(actionScrollState),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        viewModel.addBookmarks(
                                            book.id,
                                            chapter,
                                            selectedVerseNumbers
                                        )
                                        selectedVerseNumbers = emptySet()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.BookmarkAdd,
                                        contentDescription = "Add Bookmark",
                                        //tint = MaterialTheme.colorScheme.primary
                                        tint = Color.Red
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        showAddNoteDialog = true
                                    }
                                ) {
                                    //Icon(
                                       // imageVector = Icons.AutoMirrored.Filled.Notes,
                                       // contentDescription = "Add Note",
                                       // tint = MaterialTheme.colorScheme.primary
                                   // )
                                    Icon(
                                        painter = painterResource(id = R.drawable.notes),
                                        contentDescription = "Add Note",
                                        tint = Color.Unspecified
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        showColorPickerDialog = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Highlight,
                                        contentDescription = "Highlight",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val selectedList = verses
                                            .filter { verse ->
                                                selectedVerseNumbers.contains(verse.verse)
                                            }
                                            .sortedBy { it.verse }

                                        val versesText = selectedList.joinToString("\n") { verse ->
                                            verse.text
                                                .replace("\\\n", " ")
                                                .replace("\\n", " ")
                                                .replace("\r", "")
                                                .trim()
                                        }

                                        val shareText =
                                            "${book.name} $chapter:$selectedVersesStr\n\n$versesText"

                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                            type = "text/plain"
                                        }

                                        val shareIntent =
                                            Intent.createChooser(sendIntent, "Share Verse")

                                        context.startActivity(shareIntent)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share Verses",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        showCompareScreen = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Compare,
                                        contentDescription = "Compare",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        showImageShareDialog = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Image,
                                        contentDescription = "Image Share",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = actionScrollState.canScrollForward,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "More actions",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (showAddNoteDialog) {
                    var noteInputText by remember { mutableStateOf("") }
                    AlertDialog(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        onDismissRequest = { showAddNoteDialog = false },
                        title = {
                            Text(
                                text = "Note Gelhna",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = "${book.name} $chapter:$selectedVersesStr",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                OutlinedTextField(
                                    value = noteInputText,
                                    onValueChange = { noteInputText = it },
                                    placeholder = { Text("Note text ding thuvual gelh masa in...") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (noteInputText.isNotBlank()) {
                                        viewModel.addNotes(
                                            book.id,
                                            chapter,
                                            selectedVerseNumbers,
                                            noteInputText
                                                .replace("\\n", " ")
                                                //.replace("\\\n", " ")
                                               // .replace("\r", "")
                                                .trim()
                                        )
                                        //Toast.makeText(context, "Note kikem ta", Toast.LENGTH_SHORT).show()
                                        selectedVerseNumbers = emptySet()
                                        showAddNoteDialog = false
                                    }
                                }
                            ) {
                                Text("Kemsak")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { showAddNoteDialog = false }
                            ) {
                                Text("Nawlkhin")
                            }
                        }
                    )
                }

                if (showColorPickerDialog) {
                    var pickedColorHex by remember {
                        mutableStateOf(availableHighlightColors.firstOrNull()?.hex ?: "#FACC03")
                    }
                    var isClearSelected by remember { mutableStateOf(false) }

                    AlertDialog(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        onDismissRequest = { showColorPickerDialog = false },
                        title = {
                            Text(
                                text = "Highlight Telna",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = "${book.name} $chapter:$selectedVersesStr",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    contentPadding = PaddingValues(horizontal = 4.dp)
                                ) {
                                    // Item 1: Clear/Remove Highlight option
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isClearSelected) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .border(
                                                    width = if (isClearSelected) 3.dp else 1.dp,
                                                    color = if (isClearSelected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    isClearSelected = true
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.FormatColorReset,
                                                contentDescription = "Clear Highlight",
                                                tint = if (isClearSelected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    // Palette colors
                                    items(availableHighlightColors) { colorItem ->
                                        val isSelected = !isClearSelected && pickedColorHex.equals(colorItem.hex, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(colorItem.color)
                                                .border(
                                                    width = if (isSelected) 3.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    isClearSelected = false
                                                    pickedColorHex = colorItem.hex
                                                }
                                        )
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (isClearSelected) {
                                        viewModel.removeHighlights(
                                            book.id,
                                            chapter,
                                            selectedVerseNumbers
                                        )
                                    } else {
                                        viewModel.addHighlights(
                                            book.id,
                                            chapter,
                                            selectedVerseNumbers,
                                            pickedColorHex
                                        )
                                    }
                                    selectedVerseNumbers = emptySet()
                                    showColorPickerDialog = false
                                }
                            ) {
                                Text("Kemsak")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { showColorPickerDialog = false }
                            ) {
                                Text("Nawlkhin")
                            }
                        }
                    )
                }

                if (showImageShareDialog) {
                    val selectedList = verses
                        .filter { verse -> selectedVerseNumbers.contains(verse.verse) }
                        .sortedBy { it.verse }

                    val versesText = selectedList.joinToString("\n") { verse ->
                        verse.text
                            .replace("\\n", " ")
                            .replace("\\\n", " ")
                            .replace("\r", "")
                            .trim()
                    }

                    ImageShareDialog(
                        referenceText = "${book.name} $chapter:$selectedVersesStr",
                        verseText = versesText,
                        initialColorHex = "#FFF59D",
                        onDismissRequest = { showImageShareDialog = false }
                    )
                }
            }
        }
    }
}

private fun formatVerseRanges(verses: Set<Int>): String {
    if (verses.isEmpty()) return ""
    val sorted = verses.sorted()
    val ranges = mutableListOf<String>()
    var start = sorted[0]
    var prev = start

    for (i in 1 until sorted.size) {
        val curr = sorted[i]
        if (curr == prev + 1) {
            prev = curr
        } else {
            ranges.add(if (start == prev) "$start" else "$start-$prev")
            start = curr
            prev = curr
        }
    }
    ranges.add(if (start == prev) "$start" else "$start-$prev")
    return ranges.joinToString(", ")
}
