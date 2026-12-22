package com.johnsamte.laisiangthou.ui.home

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.johnsamte.laisiangthou.data.model.Book
import com.johnsamte.laisiangthou.data.model.Highlight
import com.johnsamte.laisiangthou.ui.share.ImageShareDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HighlightColorItem(
    val name: String,
    val hex: String,
    val color: Color,
)

val availableHighlightColors = listOf(
    HighlightColorItem("Yellow", "#FACC03", Color(0xFFFACC03)),
    HighlightColorItem("Green", "#19D903", Color(0xFF19D903)),
    HighlightColorItem("SkyBlue", "#90CAF9", Color(0xFF90CAF9)),
    HighlightColorItem("Pink", "#F86897", Color(0xFFF86897)),
    HighlightColorItem("Orange", "#FF6BA7D", Color(0xFFF6B57D)),
    HighlightColorItem("Purple", "#FFE570F6", Color(0xFFE570F6)),
    HighlightColorItem("Red", "#FF0000", Color (0xFFFF0000)),
    HighlightColorItem("Gray", "#989696", Color(0xFF989696))
)

fun parseHighlightColor(hex: String, isDark: Boolean): Color {
    val item = availableHighlightColors.find { it.hex.equals(hex, ignoreCase = true) }
    val baseColor = item?.color ?: try {
        Color(hex.toColorInt())
    } catch (_: Exception) {
        Color(0xFFFFF59D)
    }
    return if (isDark) {
        baseColor.copy(alpha = 0.45f)
    } else {
        baseColor.copy(alpha = 0.75f)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighlightScreen(
    viewModel: HomeViewModel,
    allBooks: List<Book>,
    onBackClick: () -> Unit,
    onHighlightClick: (Book, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val highlights by viewModel.highlights.collectAsState()
    var selectedColorFilter by remember { mutableStateOf<String?>(null) }

    val filteredHighlights = remember(highlights, selectedColorFilter) {
        if (selectedColorFilter == null) {
            highlights
        } else {
            highlights.filter { it.colorHex.equals(selectedColorFilter, ignoreCase = true) }
        }
    }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
       // modifier = modifier.fillMaxSize(),
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Highlights",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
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
            if (highlights.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = selectedColorFilter == null,
                            onClick = { selectedColorFilter = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors()
                        )
                    }
                    items(availableHighlightColors) { colorItem ->
                        val isSelected = selectedColorFilter.equals(colorItem.hex, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedColorFilter = if (isSelected) null else colorItem.hex
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(colorItem.color)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(colorItem.name)
                                }
                            }
                        )
                    }
                }
            }

            if (filteredHighlights.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Highlight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(48.dp)
                                .padding(bottom = 12.dp)
                        )
                        Text(
                            text = if (highlights.isEmpty()) "Highlight om nailou" else "Hiai color ah highlight omlou",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredHighlights, key = { it.id }) { highlight ->
                        val book = remember(highlight.bookId, allBooks) {
                            allBooks.find { it.id == highlight.bookId }
                        }
                        HighlightCardItem(
                            highlight = highlight,
                            book = book,
                            viewModel = viewModel,
                            onClick = {
                                if (book != null) {
                                    onHighlightClick(book, highlight.chapter, highlight.verse)
                                }
                            },
                            onDeleteClick = {
                                viewModel.removeHighlight(highlight)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HighlightCardItem(
    highlight: Highlight,
    book: Book?,
    viewModel: HomeViewModel,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    var verseText by remember { mutableStateOf<String?>(null) }
    var showImageShareDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()

    LaunchedEffect(highlight.bookId, highlight.chapter, highlight.verse) {
        verseText = viewModel.getVerseText(highlight.bookId, highlight.chapter, highlight.verse)
    }

    val dateFormatted = remember(highlight.timestamp) {
        try {
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            sdf.format(Date(highlight.timestamp))
        } catch (_: Exception) {
            ""
        }
    }

    val highlightColor = remember(highlight.colorHex, isDark) {
        parseHighlightColor(highlight.colorHex, isDark)
    }

    val cardShape = RoundedCornerShape(16.dp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onClick),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(highlightColor)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), CircleShape)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = "${book?.name ?: "Book"} ${highlight.chapter}:${highlight.verse}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (dateFormatted.isNotEmpty()) {
                            Text(
                                text = dateFormatted,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            showImageShareDialog = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Share Image",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = {
                            val cleanVerse = verseText
                                ?.replace("\\n", " ")
                                ?.replace(Regex("[ \t]+"), " ")
                                ?.trim() ?: ""
                            val textToShare = "${book?.name ?: "Book"} ${highlight.chapter}:${highlight.verse}\n\n$cleanVerse"
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, textToShare)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Share Highlight")
                            context.startActivity(shareIntent)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Highlight",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Highlight",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (showImageShareDialog && verseText != null) {
                ImageShareDialog(
                    referenceText = "${book?.name ?: "Book"} ${highlight.chapter}:${highlight.verse}",
                    verseText = verseText!!,
                    initialColorHex = highlight.colorHex,
                    onDismissRequest = { showImageShareDialog = false }
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )

            if (verseText != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(highlightColor)
                        .padding(10.dp)
                ) {
                    Text(
                        text = verseText!!
                            .replace("\\n", " ")
                            .replace(Regex("[ \t]+"), " ")
                            .trim(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (isDark) Color.White else Color.Black
                    )
                }
            } else {
                Text(
                    text = "Loading verse...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
