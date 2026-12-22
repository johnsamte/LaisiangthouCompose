package com.johnsamte.laisiangthou.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.johnsamte.laisiangthou.data.model.Book
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onBackClick: () -> Unit,
    onVerseClick: (Book, Int, Int) -> Unit,
    viewModel: SearchViewModel = viewModel()
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }
    val coroutineScope = rememberCoroutineScope()

    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val highlightCount = remember(searchResults, searchQuery) {
        val searchWord = searchQuery.trim()

        if (searchWord.isBlank()) {
            0
        } else {
            val regex = Regex(
                """(?<![\p{L}\p{N}_])${Regex.escape(searchWord)}(?![\p{L}\p{N}_])""",
                RegexOption.IGNORE_CASE
            )

            searchResults.sumOf { result ->
                regex.findAll(result.verse.text).count()
            }
        }
    }


    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Zon Baihlamna",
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
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            // Search results
            when {
                searchQuery.isBlank() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Thu leh thuvual, Abung-atang a zon baihlamna.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                searchResults.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Na thuvual leh thu zon kimulou",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(
                            top = 8.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = buildAnnotatedString {
                                    append("[Na thu zon #")

                                    withStyle(
                                        SpanStyle(
                                            color = Color.Red,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append(highlightCount.toString())
                                    }

                                    append(" ngut kimukhia.!]")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )
                        }

                        items(
                            items = searchResults,
                            key = {
                                "${it.verse.bookId}_${it.verse.chapter}_${it.verse.verse}"
                            }
                        ) { result ->

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onVerseClick(
                                            result.book,
                                            result.verse.chapter,
                                            result.verse.verse
                                        )
                                    }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${result.book.name} ${result.verse.chapter}:${result.verse.verse}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                HighlightedSearchText(
                                    text = result.verse.text
                                        .replace("\\n", "\n")
                                        .replace("\r", "")
                                        .trim(),
                                    query = searchQuery
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                HorizontalDivider(
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 3.dp
                                    ),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(
                                        alpha = 0.5f
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Floating search bar
            FloatingBibleSearchBar(
                query = searchQuery,
                onQueryChange = {
                    searchQuery = it
                    viewModel.updateSearchQuery(it)
                },
                onSearchClick = {

                    coroutineScope.launch {

                        val reference = viewModel.findBibleReference(searchQuery)

                        if (reference != null) {
                            onVerseClick(
                                reference.book,
                                reference.verse.chapter,
                                reference.verse.verse
                            )
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.90f)
                    .padding(bottom = 12.dp)
                    .imePadding()
            )

        }
    }
}

@Composable
fun FloatingBibleSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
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
        color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.90f),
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
                contentDescription = "Search Bible",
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
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onSearchClick()
                        focusManager.clearFocus()
                    }
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (query.isEmpty()) {
                            Text(
                                text = "Thugelhna...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        innerTextField()
                    }
                }
            )

            val isBibleReference = query.any { it.isLetter() } &&
                    query.any { it.isDigit() }

            AnimatedVisibility(
                visible = query.isNotEmpty()
            ) {
                if (isBibleReference) {
                    // Bible reference: show Search icon
                    IconButton(
                        onClick = {
                            onSearchClick()
                            focusManager.clearFocus()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Go to Bible reference",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    // Text search: show Clear icon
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
}


@Composable
fun HighlightedSearchText(
    text: String,
    query: String
) {
    val annotatedText = buildAnnotatedString {
        val searchWord = query.trim()

        if (searchWord.isBlank()) {
            append(text)
        } else {
            val regex = Regex(
                """(?<![\p{L}\p{N}_])${Regex.escape(searchWord)}(?![\p{L}\p{N}_])""",
                RegexOption.IGNORE_CASE
            )

            var lastIndex = 0

            regex.findAll(text).forEach { match ->
                // Text before the matching word
                append(text.substring(lastIndex, match.range.first))

                // Highlight only the complete matching word
                pushStyle(
                    SpanStyle(
                        //color = MaterialTheme.colorScheme.primary,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                )
                append(match.value)
                pop()

                lastIndex = match.range.last + 1
            }

            // Remaining text
            append(text.substring(lastIndex))
        }
    }

    Text(text = annotatedText)
}

