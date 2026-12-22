package com.johnsamte.laisiangthou.ui.home

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.johnsamte.laisiangthou.R
import com.johnsamte.laisiangthou.data.model.Book
import com.johnsamte.laisiangthou.data.model.SearchTarget
import com.johnsamte.laisiangthou.ui.update.GithubUpdateViewModel
import com.johnsamte.laisiangthou.ui.update.UpdateDialog
import com.johnsamte.laisiangthou.ui.update.UpdateState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onBookClick: (Book) -> Unit = {},
    onVerseClick: (Book, Int, Int) -> Unit = { _, _, _ -> },
    onSearchClick: () -> Unit = {},
    searchTarget: SearchTarget? = null,
    onSearchTargetHandled: () -> Unit = {},

) {
    val books by viewModel.books.collectAsState()
    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0 = All, 1 = Old Testament, 2 = New Testament, 3 = Maps
    var expandedBookId by remember { mutableStateOf<Int?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedBookForVerse by remember { mutableStateOf<Book?>(null) }
    var selectedChapterForVerse by remember { mutableIntStateOf(0) }
    var selectedVerseForText by remember { mutableIntStateOf(0) }
    var isReadingTextScreen by remember { mutableStateOf(false) }
    var showBookmarksScreen by remember { mutableStateOf(false) }
    var showNotesScreen by remember { mutableStateOf(false) }
    var showHighlightScreen by remember { mutableStateOf(false) }
    var showSearchVerseScreen by rememberSaveable { mutableStateOf(false) }
    var showAboutScreen by remember { mutableStateOf(false) }
    var dailyVerseData by remember { mutableStateOf<DailyVerseData?>(null) }

    LaunchedEffect(Unit) {
        viewModel.checkDailyVerse { data ->
            dailyVerseData = data
        }
    }


    val filteredBooks = remember(books, selectedTabIndex, searchQuery) {
        books.filter { book ->
            val matchesTab = when (selectedTabIndex) {
                1 -> book.testament == "OLD"
                2 -> book.testament == "NEW"
                3 -> book.testament == ""
                else -> true
            }

            val matchesSearch = book.name.contains(
                searchQuery.trim(),
                ignoreCase = true
            )

            matchesTab && matchesSearch
        }
    }

    val titleText = remember(selectedTabIndex) {
        when (selectedTabIndex) {
            1 -> "Thukhun Lui"
            2 -> "Thukhun Thak"
            3 -> "Mapte"
            else -> "Laisiangthou"
        }
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selectedTabIndex) {
        listState.scrollToItem(0)
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var showMenu by remember { mutableStateOf(false) }

    val currentBook = selectedBookForVerse
    val currentChapter = selectedChapterForVerse

    val updateViewModel: GithubUpdateViewModel = viewModel()

    val updateState by updateViewModel.updateState.collectAsState()

    var showChangelog by remember { mutableStateOf(false) }

    //LaunchedEffect(Unit) {
       // updateViewModel.checkForUpdates()
    //}

    when (val state = updateState) {

        UpdateState.Idle -> Unit

        UpdateState.Checking -> {
            AlertDialog(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onDismissRequest = {},
                title = {
                    Column {
                        Text(
                            text = "Checking for Updates",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Image(
                            painter = painterResource(id = R.drawable.paite),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.89.dp),
                            contentScale = ContentScale.FillBounds
                        )
                    }
                },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )

                        Spacer(Modifier.width(16.dp))

                        Text("Checking latest version...")
                    }
                },
                confirmButton = {}
            )
        }

        is UpdateState.UpToDate -> {
            if (!showChangelog) {
                AlertDialog(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    onDismissRequest = {
                        updateViewModel.resetState()
                    },
                    title = {
                        Column {
                            Text(
                                text = "You're Up to Date!",
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Image(
                                painter = painterResource(id = R.drawable.paite),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.89.dp),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                    },

                    text = {
                        Text("You are using the latest version of Laisiangthou App.")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                updateViewModel.resetState()
                            }
                        ) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showChangelog = true
                            }
                        ) {
                            Text("Changelog")
                        }
                    }
                )
            } else {
                AlertDialog(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    onDismissRequest = {
                        showChangelog = false
                        updateViewModel.resetState()
                    },
                    title = {
                        Column {
                            Text(
                                text = "What's New",
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Image(
                                painter = painterResource(id = R.drawable.paite),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.89.dp),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                    },

                    text = {
                        Text(
                            text = state.release.whatsNew,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showChangelog = false
                                updateViewModel.resetState()
                            }
                        ) {
                            Text("Close")
                        }
                    }
                )
            }
        }

        is UpdateState.Error -> {
            AlertDialog(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onDismissRequest = {
                    updateViewModel.resetState()
                },
                title = {
                    Column {
                        Text(
                            text = "Update Check Failed",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Image(
                            painter = painterResource(id = R.drawable.paite),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.89.dp),
                            contentScale = ContentScale.FillBounds
                        )
                    }
                },
                text = {
                    Text(state.message)
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            updateViewModel.checkForUpdates()
                        }
                    ) {
                        Text("Retry")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            updateViewModel.resetState()
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        is UpdateState.UpdateAvailable -> {
            UpdateDialog(
                version = state.release.version,
                whatsNew = state.release.whatsNew,
                onUpdateClick = {
                    updateViewModel.downloadUpdate(
                        state.release.apkUrl
                    )
                },
                onDismiss = {
                    updateViewModel.resetState()
                }
            )
        }
    }

    LaunchedEffect(searchTarget) {
        searchTarget?.let { target ->

            selectedBookForVerse = target.book
            selectedChapterForVerse = target.chapter
            selectedVerseForText = target.verse

            isReadingTextScreen = true

            onSearchTargetHandled()
        }
    }

    dailyVerseData?.let { data ->
        DailyVerseDialog(
            dailyVerseData = data,
            onDismiss = { dailyVerseData = null },
            onReadChapter = { book, chapter, verse ->
                selectedBookForVerse = book
                selectedChapterForVerse = chapter
                selectedVerseForText = verse
                isReadingTextScreen = true
                dailyVerseData = null
            }
        )
    }

    if (showBookmarksScreen) {
        BookmarkScreen(
            viewModel = viewModel,
            allBooks = books,
            onBackClick = {
                showBookmarksScreen = false
            },
            onBookmarkClick = { book, chapter, verse ->
                showBookmarksScreen = false
                selectedBookForVerse = book
                selectedChapterForVerse = chapter
                selectedVerseForText = verse
                isReadingTextScreen = true
            }
        )
    } else if (showNotesScreen) {
        NotesScreen(
            viewModel = viewModel,
            allBooks = books,
            onBackClick = {
                showNotesScreen = false
            },
            onNoteClick = { book, chapter, verse ->
                showNotesScreen = false
                selectedBookForVerse = book
                selectedChapterForVerse = chapter
                selectedVerseForText = verse
                isReadingTextScreen = true
            }
        )
    } else if (showHighlightScreen) {
        HighlightScreen(
            viewModel = viewModel,
            allBooks = books,
            onBackClick = {
                showHighlightScreen = false
            },
            onHighlightClick = { book, chapter, verse ->
                showHighlightScreen = false
                selectedBookForVerse = book
                selectedChapterForVerse = chapter
                selectedVerseForText = verse
                isReadingTextScreen = true
            }
        )
    } else if (showAboutScreen) {
        AboutScreen(
            onBackClick = {
                showAboutScreen = false
            }
        )
    } else if (currentBook != null && currentChapter > 0) {
        if (showSearchVerseScreen) {
            SearchVerseScreen(
                book = currentBook,
                chapter = currentChapter,
                onBackClick = {
                    showSearchVerseScreen = false
                },
                onVerseClick = { book, chapter, verse ->
                    selectedBookForVerse = book
                    selectedChapterForVerse = chapter
                    selectedVerseForText = verse

                    showSearchVerseScreen = false
                    isReadingTextScreen = true
                }
            )

        } else if (isReadingTextScreen) {
            VerseTextScreen(
                book = currentBook,
                chapter = currentChapter,
                targetVerseNumber = if (selectedVerseForText > 0) selectedVerseForText else null,
                viewModel = viewModel,
                allBooks = books,
                onChapterChange = { newBook, newChapter ->
                    selectedBookForVerse = newBook
                    selectedChapterForVerse = newChapter
                    selectedVerseForText = 0
                },
                onBookmarkIconClick = {
                    showBookmarksScreen = true
                    isReadingTextScreen = false
                },
                onNoteIconClick = {
                    showNotesScreen = true
                    isReadingTextScreen = false
                },
                onHighlightIconClick = {
                    showHighlightScreen = true
                    isReadingTextScreen = false
                },
                onSearchVerseClick = {
                    showSearchVerseScreen = true
                    //isReadingTextScreen = false
                },
                onBackClick = {
                    isReadingTextScreen = false
                    selectedVerseForText = 0
                }

            )
        } else {
            VerseNumberScreen(
                book = currentBook,
                chapter = currentChapter,
                viewModel = viewModel,
                onBackClick = {
                    selectedBookForVerse = null
                    selectedChapterForVerse = 0
                },
                onVerseClick = { b, c, v ->
                    selectedVerseForText = v
                    isReadingTextScreen = true
                    onVerseClick(b, c, v)
                }
            )
        }
    } else {
        Scaffold(
            modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },

                actions = {
                    Box {
                        Row {
                            IconButton(
                                onClick = onSearchClick
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search"
                                )
                            }

                            IconButton(
                                onClick = {
                                    showMenu = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options"
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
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
                                text = { Text("Bookmarks") },
                                onClick = {
                                    showMenu = false
                                    showBookmarksScreen = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.BookmarkBorder, null)
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Notes") },
                                onClick = {
                                    showMenu = false
                                    showNotesScreen = true
                                },
                                leadingIcon = {
                                    Icon(Icons.AutoMirrored.Filled.Notes, null)
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Highlight") },
                                onClick = {
                                    showMenu = false
                                    showHighlightScreen = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Highlight, null)
                                }
                            )

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text("About") },
                                onClick = {
                                    showMenu = false
                                    showAboutScreen = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Info, null)
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Update") },
                                onClick = {
                                    showMenu = false
                                    updateViewModel.checkForUpdates()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.SystemUpdate, null)
                                }
                            )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Testament Tabs
            val tabs = listOf(
                "Avek In" to 0,
                "Thukhun Lui" to 1,
                "Thukhun Thak" to 2,
                "Mapte" to 3
            )

            val lato = FontFamily(
                Font(R.font.latoregular, FontWeight.Normal),
                Font(R.font.latobold, FontWeight.Bold),
                Font(R.font.latoitalic, FontWeight.Normal, FontStyle.Italic),
                Font(R.font.latobolditalic, FontWeight.Bold, FontStyle.Italic)
            )

            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth(),
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                indicator = {},
                divider = {}
            ) {
                tabs.forEach { (title, index) ->
                    val isSelected = selectedTabIndex == index
                    Tab(
                        selected = isSelected,
                        onClick = { selectedTabIndex = index },
                        modifier = Modifier
                            .padding(vertical = 2.dp, horizontal = 2.dp)
                            .height(36.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            ),
                        selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = {
                            Text(
                                text = title,
                                fontFamily = lato,
                               // fontSize = 18.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontStyle = FontStyle.Italic,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            if (selectedTabIndex == 3) {
                MapteGrid()
            } else if (books.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }  else {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 70.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(
                    filteredBooks,
                    key = { _, book -> book.id }
                ) { index, book ->

                    val isExpanded = expandedBookId == book.id

                    BookItemCard(
                        book = book,
                        isExpanded = isExpanded,
                        selectedTabIndex = selectedTabIndex,
                        onClick = {
                            val willExpand = expandedBookId != book.id
                            expandedBookId = if (willExpand) book.id else null

                            onBookClick(book)

                            if (willExpand) {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(index)
                                }
                            }
                        },
                        onChapterClick = { chapter ->
                            selectedBookForVerse = book
                            selectedChapterForVerse = chapter
                            //onChapterClick(book, chapter)
                        }
                    )
                }
            }

            FloatingBookSearchBar(
                query = searchQuery,
                onQueryChange = {
                    searchQuery = it
                    expandedBookId = null
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.90f)
                    .padding(vertical = 12.dp)
                    .imePadding()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookItemCard(
    book: Book,
    isExpanded: Boolean,
    selectedTabIndex: Int = 0,
    onClick: () -> Unit,
    onChapterClick: (Int) -> Unit
) {
    val cardShape = RoundedCornerShape(16.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onClick),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Book Details
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 3.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(3.dp))
                    val subtitleText = if (isExpanded) {
                        "Bung omzah!"
                    } else if (selectedTabIndex == 0) {
                        val testamentText = when (book.testament) {
                            "OLD" -> "Thukhun Lui"
                            "NEW" -> "Thukhun Thak"
                            else -> ""
                        }
                        if (testamentText.isNotEmpty()) {
                            "$testamentText • Bung ${book.totalChapters}"
                        } else {
                            "Bung ${book.totalChapters}"
                        }
                    } else {
                        val categoryText = book.subtitle.ifBlank {
                            when (book.testament) {
                                "OLD" -> "Thukhun Lui"
                                "NEW" -> "Thukhun Thak"
                                else -> ""
                            }
                        }
                        if (categoryText.isNotEmpty()) {
                            "$categoryText • Bung ${book.totalChapters}"
                        } else {
                            "Bung ${book.totalChapters}"
                        }
                    }
                    Text(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Abbreviation Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = book.abbreviation,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // Expandable Chapter Grid
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    if (book.totalChapters > 0) {
                        val chapters = (1..book.totalChapters).toList()
                        val columns = 7
                        val rows = remember(book.totalChapters) { chapters.chunked(columns) }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rows.forEach { rowChapters ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowChapters.forEach { chapter ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                                .clickable { onChapterClick(chapter) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = chapter.toString(),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 17.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                    repeat(columns - rowChapters.size) {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MapteGrid(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val mapFiles = remember(context) {
        try {
            context.assets.list("mapte")?.sorted() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    var selectedImageFile by remember {
        mutableStateOf<String?>(null)
    }

    if (mapFiles.isEmpty()) {

        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Mapte om lou",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

    } else {

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(mapFiles, key = { it }) { fileName ->

                MapThumbnailCard(
                    assetPath = "mapte/$fileName",
                    title = fileName
                        .substringBeforeLast(".")
                        .replaceFirstChar { it.uppercase() },
                    onClick = {
                        selectedImageFile = fileName
                    }
                )
            }
        }
    }

    selectedImageFile?.let { fileName ->

        val bitmap = rememberAssetBitmap("mapte/$fileName")

        var scale by remember(fileName) {
            mutableFloatStateOf(1f)
        }

        var offsetX by remember(fileName) {
            mutableFloatStateOf(0f)
        }

        var offsetY by remember(fileName) {
            mutableFloatStateOf(0f)
        }

        val transformState = rememberTransformableState {
                zoomChange, panChange, _ ->

            scale = (scale * zoomChange).coerceIn(1f, 5f)

            if (scale > 1f) {
                offsetX += panChange.x
                offsetY += panChange.y
            } else {
                offsetX = 0f
                offsetY = 0f
            }
        }

        // System Back button or gesture closes the map
        BackHandler {
            selectedImageFile = null
        }

        Dialog(
            onDismissRequest = {
                selectedImageFile = null
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {

                    if (bitmap != null) {

                        Image(
                            bitmap = bitmap,
                            contentDescription = fileName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offsetX
                                    translationY = offsetY
                                }
                                .transformable(
                                    state = transformState
                                )
                                .pointerInput(fileName) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            if (scale > 1f) {
                                                scale = 1f
                                                offsetX = 0f
                                                offsetY = 0f
                                            } else {
                                                scale = 2.5f
                                            }
                                        }
                                    )
                                }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MapThumbnailCard(
    assetPath: String,
    title: String,
    onClick: () -> Unit
) {
    val bitmap = rememberAssetBitmap(assetPath)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2
            )
        }
    }
}

@Composable
fun rememberAssetBitmap(assetPath: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(assetPath) {
        try {
            context.assets.open(assetPath).use { inputStream ->
                BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}


@Composable
fun FloatingBookSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 1.dp,
                shape = RoundedCornerShape(30.dp)
            ),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.7f),
        tonalElevation = 0.dp,
        border = BorderStroke(
            0.5.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search books",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.width(12.dp))

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(
                    MaterialTheme.colorScheme.primary
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (query.isEmpty()) {
                            Text(
                                text = "Laibu min zonbaihlamna",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        innerTextField()
                    }
                }
            )

            AnimatedVisibility(
                visible = query.isNotEmpty()
            ) {
                IconButton(
                    onClick = {
                        onQueryChange("")
                        focusManager.clearFocus()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyVerseDialog(
    dailyVerseData: DailyVerseData,
    onDismiss: () -> Unit,
    onReadChapter: (Book, Int, Int) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
               // Box(
                  //  modifier = Modifier
                      //  .size(56.dp)
                       // .clip(CircleShape)
                       // .background(MaterialTheme.colorScheme.primaryContainer),
                   // contentAlignment = Alignment.Center
               // ) //{
                   // Icon(
                      //  imageVector = Icons.AutoMirrored.Filled.MenuBook,
                       // contentDescription = null,
                       // tint = MaterialTheme.colorScheme.primary,
                       // modifier = Modifier.size(28.dp)
                    //)
                //}

               // Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Nisim Taangtel",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Image(
                    painter = painterResource(id = R.drawable.paite),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.89.dp),
                    contentScale = ContentScale.FillBounds
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "${dailyVerseData.book.name} ${dailyVerseData.verse.chapter}:${dailyVerseData.verse.verse}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "“${cleanVerseText(dailyVerseData.verse.text)}”",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontStyle = FontStyle.Italic,
                        lineHeight = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {

                    TextButton( onClick = {
                        onReadChapter(
                            dailyVerseData.book,
                            dailyVerseData.verse.chapter,
                            dailyVerseData.verse.verse
                        )
                    }
                    ) {
                        Text("Sim in")
                    }

                     Button(
                        onClick = onDismiss
                        //shape = RoundedCornerShape(20.dp)
                     ) {
                        Text("Close")
                     }
                }
            }
        }
    }
}

private fun cleanVerseText(text: String): String {
    return text
        .replace("\\n", " ")       // Remove literal \n
        .replace("\n", " ")        // Remove actual line breaks
        .replace("\r", " ")        // Remove carriage returns
        .replace(Regex("\\s+"), " ") // Remove repeated spaces
        .trim()
}

