package com.johnsamte.laisiangthou.ui.home


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.johnsamte.laisiangthou.data.model.Book

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchVerseScreen(
    book: Book,
    chapter: Int,
    onBackClick: () -> Unit,
    onVerseClick: (Book, Int, Int) -> Unit,
    viewModel: SearchVerseViewModel = viewModel()
) {
    var query by remember {
        mutableStateOf<String>("")
    }

    var selectedScope by remember {
        mutableStateOf<VerseSearchScope>(VerseSearchScope.WHOLE_CHAPTER)
    }

    val searchResults by viewModel.searchResults.collectAsState()
    //val showSearchResults by viewModel.showSearchResults.collectAsState()

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

   // val scope = rememberCoroutineScope()

    // Set the current book and chapter when opening the screen
    LaunchedEffect(book.id, chapter) {
        viewModel.setSearchLocation(
            bookId = book.id,
            chapter = chapter
        )
    }
    var hasSearched by remember { mutableStateOf(false) }

    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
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
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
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
                            .height(52.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = query,
                            onValueChange = { newQuery ->
                                query = newQuery

                                if (newQuery.isBlank()) {
                                    hasSearched = false
                                    viewModel.clearSearch()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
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



                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    query = ""
                                    hasSearched = false
                                    viewModel.clearSearch()

                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cancel,
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Circular Search button
                Surface(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(2.dp, CircleShape),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = {
                        if (query.isNotBlank() && !isSearching) {
                            hasSearched = true
                            viewModel.setSearchScope(selectedScope)
                            viewModel.updateSearchQuery(query.trim())
                            viewModel.performSearch()
                        }
                    },
                    enabled = query.isNotBlank() && !isSearching
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSearching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            //Text(
              //  text = "Zonna mun telna",
               // style = MaterialTheme.typography.titleSmall
           // )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedScope == VerseSearchScope.WHOLE_BOOK,
                        onClick = {
                            selectedScope = VerseSearchScope.WHOLE_BOOK
                            viewModel.setSearchScope(VerseSearchScope.WHOLE_BOOK)
                            hasSearched = false
                        }
                    )

                    Text(
                        text = "A Bung teng",
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedScope == VerseSearchScope.WHOLE_CHAPTER,
                        onClick = {
                            selectedScope = VerseSearchScope.WHOLE_CHAPTER
                            viewModel.setSearchScope(VerseSearchScope.WHOLE_CHAPTER)
                            hasSearched = false
                        }
                    )

                    Text(
                        text = "A Taang teng",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val locationLabel = if (selectedScope == VerseSearchScope.WHOLE_BOOK) {
                book.name
            } else {
                "${book.name} $chapter"
            }

// Always-visible location and search status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = locationLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "|",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.width(8.dp))

                if (hasSearched) {
                    Text(
                        text = buildAnnotatedString {
                            if (searchResults.isEmpty()) {
                                append("A kituahpih om lou mawk.!")
                            } else {
                                append("A kituahpih #")

                                withStyle(
                                    SpanStyle(
                                        color = Color.Red,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(searchResults.size.toString())
                                }

                                append(" ngut kimukhia.!")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search results or initial message
            if (searchResults.isEmpty()) {

                if (!hasSearched || query.isBlank()) {

                    // Initial message centered on screen
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Thumal leh thuvual a zonna",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }

            } else {

                // Display search results here
                // Keep your existing search result LazyColumn or other result UI.

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(searchResults) { result ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onVerseClick(
                                        result.book,
                                        result.verse.chapter,
                                        result.verse.verse
                                    )
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {

                                Text(
                                    text = "${result.book.name} " +
                                            "${result.verse.chapter}:" +
                                            "${result.verse.verse}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(
                                    modifier = Modifier.height(4.dp)
                                )

                                Text(
                                    text = highlightSearchText(
                                        result.verse.text
                                            .replace("\\n", " ")
                                            .replace("\r", "")
                                            .replace(Regex("\\s+"), " ")
                                            .trim(),
                                        query
                                    ),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun highlightSearchText(
    text: String,
    query: String
): androidx.compose.ui.text.AnnotatedString {

    return androidx.compose.ui.text.buildAnnotatedString {

        if (query.isBlank()) {
            append(text)
            return@buildAnnotatedString
        }

        val pattern = Regex(
            """(?<![\p{L}\p{N}_])${Regex.escape(query.trim())}(?![\p{L}\p{N}_])""",
            RegexOption.IGNORE_CASE
        )

        val matches = pattern.findAll(text)

        var lastIndex = 0

        matches.forEach { match ->

            append(text.substring(lastIndex, match.range.first))

            pushStyle(
                androidx.compose.ui.text.SpanStyle(
                    background = MaterialTheme.colorScheme.primaryContainer,
                    color = Color.Red,
                    fontWeight = FontWeight.Bold
                )
            )

            append(match.value)
            pop()

            lastIndex = match.range.last + 1
        }

        append(text.substring(lastIndex))
    }
}