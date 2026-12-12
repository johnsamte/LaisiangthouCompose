package com.johnsamte.laisiangthou.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.johnsamte.laisiangthou.R
import java.io.File
import java.io.FileOutputStream

data class ShareColorOption(
    val name: String,
    val hex: String,
    val color: Color
)

val shareColorOptions = listOf(
    ShareColorOption("Yellow", "#FFF59D", Color(0xFFFFF59D)),
    ShareColorOption("Sunset Gold", "#FFE082", Color(0xFFFFE082)),
    ShareColorOption("Light Green", "#A5D6A7", Color(0xFFA5D6A7)),
    ShareColorOption("Mint Teal", "#B2DFDB", Color(0xFFB2DFDB)),
    ShareColorOption("Soft Blue", "#90CAF9", Color(0xFF90CAF9)),
    ShareColorOption("Deep Navy", "#1A237E", Color(0xFF1A237E)),
    ShareColorOption("Soft Pink", "#F48FB1", Color(0xFFF48FB1)),
    ShareColorOption("Rose Gold", "#F8BBD0", Color(0xFFF8BBD0)),
    ShareColorOption("Soft Orange", "#FFE0B2", Color(0xFFFFE0B2)),
    ShareColorOption("Coral Peach", "#FFAB91", Color(0xFFFFAB91)),
    ShareColorOption("Lavender", "#E1BEE7", Color(0xFFE1BEE7)),
    ShareColorOption("Cream", "#FFFDE7", Color(0xFFFFFDE7)),
    ShareColorOption("Slate Grey", "#455A64", Color(0xFF455A64)),
    ShareColorOption("Forest Green", "#1B5E20", Color(0xFF1B5E20)),
    ShareColorOption("Dark Charcoal", "#212121", Color(0xFF212121)),
    ShareColorOption("Pure White", "#FFFFFF", Color(0xFFFFFFFF))
)

fun isColorDark(colorInt: Int): Boolean {
    val red = android.graphics.Color.red(colorInt)
    val green = android.graphics.Color.green(colorInt)
    val blue = android.graphics.Color.blue(colorInt)
    val luminance = (0.299 * red + 0.587 * green + 0.114 * blue) / 255.0
    return luminance < 0.5
}

fun normalizeHexColor(hex: String): String? {
    val trimmed = hex.trim()
    val withHash = if (!trimmed.startsWith("#")) "#$trimmed" else trimmed
    return try {
        android.graphics.Color.parseColor(withHash)
        withHash
    } catch (_: Exception) {
        null
    }
}

fun scaleAndCropBitmap(source: Bitmap, targetWidth: Int, targetHeight: Int): Bitmap {
    val sourceWidth = source.width
    val sourceHeight = source.height

    val widthScale = targetWidth.toFloat() / sourceWidth
    val heightScale = targetHeight.toFloat() / sourceHeight
    val scale = maxOf(widthScale, heightScale)

    val scaledWidth = scale * sourceWidth
    val scaledHeight = scale * sourceHeight

    val left = (targetWidth - scaledWidth) / 2f
    val top = (targetHeight - scaledHeight) / 2f

    val targetBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(targetBitmap)
    val matrix = android.graphics.Matrix().apply {
        postScale(scale, scale)
        postTranslate(left, top)
    }
    val paint = Paint().apply {
        isAntiAlias = true
        isFilterBitmap = true
    }
    canvas.drawBitmap(source, matrix, paint)
    return targetBitmap
}

fun generateVerseImageBitmap(
    context: Context,
    referenceText: String,
    verseText: String,
    bgColorHex: String = "#FFF59D",
    customImageUri: Uri? = null
): Bitmap {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)

    var isDarkBg = false

    if (customImageUri != null) {
        try {
            val inputStream = context.contentResolver.openInputStream(customImageUri)
            val rawBg = android.graphics.BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (rawBg != null) {
                val croppedBg = scaleAndCropBitmap(rawBg, width, height)
                canvas.drawBitmap(croppedBg, 0f, 0f, null)

                // Semi-transparent dark card overlay over background image for text readability
                val cardMargin = 50f
                val cardRect = RectF(cardMargin, cardMargin, width - cardMargin, height - cardMargin)
                val overlayPaint = Paint().apply {
                    isAntiAlias = true
                    color = android.graphics.Color.parseColor("#B3000000") // 70% dark overlay
                }
                canvas.drawRoundRect(cardRect, 40f, 40f, overlayPaint)
                isDarkBg = true
            } else {
                isDarkBg = drawSolidBackground(canvas, width, height, bgColorHex)
            }
        } catch (_: Exception) {
            isDarkBg = drawSolidBackground(canvas, width, height, bgColorHex)
        }
    } else {
        isDarkBg = drawSolidBackground(canvas, width, height, bgColorHex)
    }

    val cardMargin = 60f

    // Accent line
    val accentPaint = Paint().apply {
        isAntiAlias = true
        color = if (isDarkBg) android.graphics.Color.parseColor("#FFB74D") else android.graphics.Color.parseColor("#1565C0")
    }
    canvas.drawRoundRect(
        RectF(cardMargin + 50f, cardMargin + 40f, width - cardMargin - 50f, cardMargin + 48f),
        8f,
        8f,
        accentPaint
    )

    // App Icon Image
    try {
        val appIconDrawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
        if (appIconDrawable != null) {
            val iconSize = 90
            val iconLeft = (width / 2) - (iconSize / 2)
            val iconTop = (cardMargin + 70f).toInt()
            appIconDrawable.setBounds(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize)
            appIconDrawable.draw(canvas)
        }
    } catch (_: Exception) {}

    // Reference Title
    val refPaint = TextPaint().apply {
        isAntiAlias = true
        color = if (isDarkBg) android.graphics.Color.parseColor("#FFB74D") else android.graphics.Color.parseColor("#1565C0")
        textSize = 44f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val refY = cardMargin + 220f
    canvas.drawText(referenceText, width / 2f, refY, refPaint)

    // Verse Content
    val bodyPaint = TextPaint().apply {
        isAntiAlias = true
        color = if (isDarkBg) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#212121")
        textSize = 36f
        typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
    }

    val availableWidth = (width - (cardMargin * 2) - 120).toInt()
    val cleanVerseText = verseText
        .replace("\\n", "\n")
        .lines()
        .joinToString("\n") { line -> line.replace(Regex("^\\d+[:.]?\\s*"), "").trim() }
        .trim()

    val staticLayout =
        StaticLayout.Builder.obtain(cleanVerseText, 0, cleanVerseText.length, bodyPaint, availableWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(10f, 1.25f)
            .build()

    canvas.save()
    val bodyY = refY + 90f
    canvas.translate(width / 2f - (availableWidth / 2f), bodyY)
    staticLayout.draw(canvas)
    canvas.restore()

    // Footer Watermark
    val footerPaint = TextPaint().apply {
        isAntiAlias = true
        color = if (isDarkBg) android.graphics.Color.parseColor("#E0E0E0") else android.graphics.Color.parseColor("#757575")
        textSize = 28f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val footerY = height - cardMargin - 60f
    canvas.drawText("— Laisiangthou App —", width / 2f, footerY, footerPaint)

    return bitmap
}

private fun drawSolidBackground(canvas: android.graphics.Canvas, width: Int, height: Int, bgColorHex: String): Boolean {
    val parsedColor = try {
        android.graphics.Color.parseColor(bgColorHex)
    } catch (_: Exception) {
        android.graphics.Color.parseColor("#FFF59D")
    }

    val isDark = isColorDark(parsedColor)

    // Outer Canvas Background
    val bgPaint = Paint().apply {
        isAntiAlias = true
        color = parsedColor
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // Inner Card in Selected Color
    val cardMargin = 50f
    val cardRect = RectF(cardMargin, cardMargin, width - cardMargin, height - cardMargin)
    val cardPaint = Paint().apply {
        isAntiAlias = true
        color = parsedColor
    }
    canvas.drawRoundRect(cardRect, 36f, 36f, cardPaint)

    // Subtle inner border
    val borderPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = if (isDark) {
            android.graphics.Color.parseColor("#33FFFFFF")
        } else {
            android.graphics.Color.parseColor("#22000000")
        }
    }
    canvas.drawRoundRect(cardRect, 36f, 36f, borderPaint)

    return isDark
}

fun shareBitmapImage(context: Context, bitmap: Bitmap, title: String = "Share Verse Image") {
    try {
        val imagesFolder = File(context.cacheDir, "images")
        imagesFolder.mkdirs()
        val file = File(imagesFolder, "shared_verse_${System.currentTimeMillis()}.png")

        val stream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.flush()
        stream.close()

        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, title))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
fun ImageShareDialog(
    referenceText: String,
    verseText: String,
    initialColorHex: String = "#FFF59D",
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    var selectedColorHex by remember { mutableStateOf(initialColorHex) }
    var customImageUri by remember { mutableStateOf<Uri?>(null) }
    var showHexDialog by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            customImageUri = uri
        }
    }

    val previewBitmap = remember(referenceText, verseText, selectedColorHex, customImageUri) {
        generateVerseImageBitmap(context, referenceText, verseText, selectedColorHex, customImageUri)
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = "Lim a Share-na",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Background Lim telna:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                // Scrollable Horizontal Selection Row: 1. Image Picker FIRST, 2. HEX Color Input SECOND, 3. Preset Colors
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Item 1 (1st position): Custom Gallery Image Picker
                    item {
                        val isImageSelected = customImageUri != null
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isImageSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (isImageSelected) 3.dp else 1.dp,
                                    color = if (isImageSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    imagePickerLauncher.launch("image/*")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Pick Custom Background Image",
                                tint = if (isImageSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Item 2 (2nd position - RIGHT NEXT TO IMAGE PICKER): Custom HEX Color Input
                    item {
                        val isCustomHex = customImageUri == null && shareColorOptions.none { it.hex.equals(selectedColorHex, ignoreCase = true) }
                        val currentParsedColor = try {
                            Color(android.graphics.Color.parseColor(selectedColorHex))
                        } catch (_: Exception) {
                            MaterialTheme.colorScheme.primary
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCustomHex) currentParsedColor else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (isCustomHex) 3.dp else 1.dp,
                                    color = if (isCustomHex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    showHexDialog = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "HEX Color Input",
                                tint = if (isCustomHex) {
                                    val isDark = isColorDark(try { android.graphics.Color.parseColor(selectedColorHex) } catch (_: Exception) { 0 })
                                    if (isDark) Color.White else Color.Black
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Items 3..N: Preset Colors
                    items(shareColorOptions) { colorOption ->
                        val isSelected = customImageUri == null && selectedColorHex.equals(colorOption.hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colorOption.color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    customImageUri = null
                                    selectedColorHex = colorOption.hex
                                }
                        )
                    }
                }

                if (customImageUri != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Background Lim kitel zo",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = { customImageUri = null }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Custom Image",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lim lakmang in", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Image Preview Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Verse Preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    shareBitmapImage(context, previewBitmap, referenceText)
                    onDismissRequest()
                }
            ) {
                Text("Lim Share in")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Nawlkhin")
            }
        }
    )

    // HEX Color Input Dialog
    if (showHexDialog) {
        var hexInput by remember { mutableStateOf(selectedColorHex) }
        var isValidHex by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showHexDialog = false },
            title = {
                Text(
                    text = "HEX Color Code Tel in",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    Text(
                        text = "Color code gelh in (e.g. #FF5722, #009688, #8E24AA):",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = hexInput,
                            onValueChange = { input ->
                                hexInput = input
                                isValidHex = normalizeHexColor(input) != null
                            },
                            label = { Text("HEX Code") },
                            isError = !isValidHex,
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        val previewColor = normalizeHexColor(hexInput)?.let {
                            try { Color(android.graphics.Color.parseColor(it)) } catch (_: Exception) { null }
                        } ?: Color.Transparent

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(previewColor)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        )
                    }

                    if (!isValidHex) {
                        Text(
                            text = "HEX code diklou (e.g. #FF5722)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val validHex = normalizeHexColor(hexInput)
                        if (validHex != null) {
                            customImageUri = null
                            selectedColorHex = validHex
                            showHexDialog = false
                        }
                    },
                    enabled = isValidHex && hexInput.isNotBlank()
                ) {
                    Text("Tel in")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHexDialog = false }) {
                    Text("Nawlkhin")
                }
            }
        )
    }
}
