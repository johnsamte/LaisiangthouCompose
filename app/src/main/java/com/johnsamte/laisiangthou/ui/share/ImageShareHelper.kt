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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Cancel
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
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withTranslation
import com.johnsamte.laisiangthou.R
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ShareColorOption(
    val name: String,
    val hex: String,
    val color: Color,
)

val shareColorOptions = listOf(
    ShareColorOption("Dark Burgundy", "#3B2323", Color(0xFF3B2323)),
    ShareColorOption("Deep Navy", "#1A237E", Color(0xFF1A237E)),
    ShareColorOption("Dark Charcoal", "#212121", Color(0xFF212121)),
    ShareColorOption("Emerald Green", "#1B5E20", Color(0xFF1B5E20)),
    ShareColorOption("Sunset Gold", "#FFE082", Color(0xFFFFE082)),
    ShareColorOption("Rose Gold", "#F8BBD0", Color(0xFFF8BBD0)),
    ShareColorOption("Soft Blue", "#90CAF9", Color(0xFF90CAF9)),
    ShareColorOption("Pure White", "#FFFFFF", Color(0xFFFFFFFF)),
    ShareColorOption("Soft Yellow", "#FFF59D", Color(0xFFFFF59D))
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
        withHash.toColorInt()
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

    val targetBitmap = createBitmap(targetWidth, targetHeight)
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

fun formatVerseTextForShare(rawText: String): String {
    val clean = rawText
        .replace("\\n", " ")
        .replace("\r", "")
        .replace(Regex("[ \t]+"), " ")
        .trim()

    val formattedLines = clean.lines().map { line ->
        line.replace(Regex("(^|\\s)(\\d+)([:.]?\\s+)")) { match ->
            val prefix = match.groupValues[1]
            val num = match.groupValues[2]
            "$prefix[$num] "
        }.trim()
    }.filter { it.isNotBlank() }

    val result = formattedLines.joinToString("\n")
    return "“$result”"
}

fun generateVerseImageBitmap(
    context: Context,
    referenceText: String,
    verseText: String,
    bgColorHex: String = "#3B2323",
    customImageUri: Uri? = null,
    tagline: String = "TOUPA TOH TUNI HUN ZATNUAM!",
): Bitmap {
    val width = 1080
    val height = 1350
    val bitmap = createBitmap(width, height)
    val canvas = android.graphics.Canvas(bitmap)

    val isDarkBg = if (customImageUri != null) {
        try {
            val inputStream = context.contentResolver.openInputStream(customImageUri)
            val rawBg = android.graphics.BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (rawBg != null) {
                val croppedBg = scaleAndCropBitmap(rawBg, width, height)
                canvas.drawBitmap(croppedBg, 0f, 0f, null)
                true
            } else {
                drawSolidCanvasBackground(canvas, bgColorHex)
            }
        } catch (_: Exception) {
            drawSolidCanvasBackground(canvas, bgColorHex)
        }
    } else {
        drawSolidCanvasBackground(canvas, bgColorHex)
    }

    // --- CARD CONTAINER ---
    val cardMarginHoriz = 70f
    val cardMarginTop = 175f
    val cardMarginBottom = 110f

    val cardRect = RectF(
        cardMarginHoriz,
        cardMarginTop,
        width - cardMarginHoriz,
        height - cardMarginBottom
    )

    val parsedBgColor = try {
        bgColorHex.toColorInt()
    } catch (_: Exception) {
        "#3B2323".toColorInt()
    }

    val cardPaint = Paint().apply {
        isAntiAlias = true
        color = if (customImageUri != null) {
            "#DA332020".toColorInt()
        } else {
            parsedBgColor
        }
    }
    canvas.drawRoundRect(cardRect, 50f, 50f, cardPaint)

    // Subtle Card Border
    val borderPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        color = if (isDarkBg || customImageUri != null) {
            "#33FFFFFF".toColorInt()
        } else {
            "#22000000".toColorInt()
        }
    }
    canvas.drawRoundRect(cardRect, 50f, 50f, borderPaint)

    val textColorPrimary = if (isDarkBg || customImageUri != null) android.graphics.Color.WHITE else "#1E1E1E".toColorInt()
    val textColorSecondary = if (isDarkBg || customImageUri != null) "#D0FFFFFF".toColorInt() else "#555555".toColorInt()

    // --- TOP LOGO BADGE ---
    val logoCenterX = width / 2f
    val logoSize = 180f

    // Logo Badge Icon
    try {
        val appIconDrawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
        if (appIconDrawable != null) {
            val iconLeft = (logoCenterX - logoSize / 2f).toInt()
            val iconTop = (cardMarginTop - logoSize / 2f).toInt()
            val iconSizeInt = logoSize.toInt()
            appIconDrawable.setBounds(iconLeft, iconTop, iconLeft + iconSizeInt, iconTop + iconSizeInt)
            appIconDrawable.draw(canvas)
        }
    } catch (_: Exception) {}

    // --- REFERENCE BADGE (PILL SHAPE) ---
    val refPaint = TextPaint().apply {
        isAntiAlias = true
        color = "#1E1E1E".toColorInt()
        textSize = 36f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.05f
    }

    val refTextFormatted = referenceText.trim().uppercase(Locale.getDefault())
    val refTextWidth = refPaint.measureText(refTextFormatted)
    val pillPaddingHoriz = 40f
    val pillHeight = 60f
    val pillWidth = refTextWidth + (pillPaddingHoriz * 2)

    val pillLeft = (width / 2f) - (pillWidth / 2f)
    val pillTop = cardMarginTop + (logoSize / 2f) + 35f
    val pillRect = RectF(pillLeft, pillTop, pillLeft + pillWidth, pillTop + pillHeight)

    val pillBgPaint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.WHITE
    }
    canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, pillBgPaint)

    // Text inside Reference Pill
    val refTextY = pillTop + (pillHeight / 2f) - ((refPaint.descent() + refPaint.ascent()) / 2f)
    canvas.drawText(refTextFormatted, width / 2f, refTextY, refPaint)

    // Accent line under reference pill
    val accentY = pillTop + pillHeight + 24f
    val accentPaint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.WHITE
        strokeWidth = 5f
        strokeCap = Paint.Cap.ROUND
    }
    canvas.drawLine((width / 2f) - 60f, accentY, (width / 2f) + 60f, accentY, accentPaint)

    // --- VERSE CONTENT TEXT ---
    val formattedVerseText = formatVerseTextForShare(verseText)

    val availableWidth = (width - (cardMarginHoriz * 2) - 100).toInt()

    val bodyAreaTop = accentY + 40f
    val footerAreaTop = height - cardMarginBottom - 150f
    val maxAvailableHeight = footerAreaTop - bodyAreaTop

    // Dynamic auto-sizing font size calculation to fill container
    var finalLayout: StaticLayout? = null

    for (size in 64 downTo 26 step 2) {
        val testSize = size.toFloat()
        val testPaint = TextPaint().apply {
            isAntiAlias = true
            color = textColorPrimary
            textSize = testSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val layout = StaticLayout.Builder
            .obtain(formattedVerseText, 0, formattedVerseText.length, testPaint, availableWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(testSize * 0.35f, 1.25f)
            .build()

        finalLayout = layout

        if (layout.height <= maxAvailableHeight * 0.82f) {
            break
        }
    }

    val textHeight = finalLayout?.height ?: 0
    val bodyY = bodyAreaTop + ((maxAvailableHeight - textHeight) / 2f)

    if (finalLayout != null) {
        canvas.withTranslation(width / 2f - (availableWidth / 2f), bodyY) {
            finalLayout.draw(this)
        }
    }

    // --- FOOTER TAGLINE ("TOUPA TOH HUN ZATNUAM!") ---
    if (tagline.isNotBlank()) {
        val taglinePaint = TextPaint().apply {
            isAntiAlias = true
            color = textColorPrimary
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.06f
        }
        val taglineY = height - cardMarginBottom - 95f
        canvas.drawText(tagline.uppercase(Locale.getDefault()), width / 2f, taglineY, taglinePaint)
    }

    // --- FOOTER DATE ("14/12/26") ---
    val dateStr = try {
        SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date())
    } catch (_: Exception) { "" }

    if (dateStr.isNotBlank()) {
        val datePaint = TextPaint().apply {
            isAntiAlias = true
            color = textColorSecondary
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val dateY = height - cardMarginBottom - 40f
        canvas.drawText(dateStr, width / 2f, dateY, datePaint)
    }

    return bitmap
}

private fun drawSolidCanvasBackground(
    canvas: android.graphics.Canvas,
    bgColorHex: String,
    width: Int = 1080,
    height: Int = 1350
): Boolean {
    val parsedColor = try {
        bgColorHex.toColorInt()
    } catch (_: Exception) {
        "#3B2323".toColorInt()
    }

    val isDark = isColorDark(parsedColor)

    val bgPaint = Paint().apply {
        isAntiAlias = true
        color = parsedColor
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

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
    initialColorHex: String = "#3B2323",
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
        generateVerseImageBitmap(
            context = context,
            referenceText = referenceText,
            verseText = verseText,
            bgColorHex = selectedColorHex,
            customImageUri = customImageUri
        )
    }

    AlertDialog(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = "Limlak a Share-na",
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
                    text = "Background Lim / Color telna:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                // Horizontal Selection Row: Custom Gallery Image, Custom HEX, Preset Colors
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Item 1: Custom Gallery Image Picker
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

                    // Item 2: Custom HEX Color Input
                    item {
                        val isCustomHex = customImageUri == null && shareColorOptions.none { it.hex.equals(selectedColorHex, ignoreCase = true) }
                        val currentParsedColor = try {
                            Color(selectedColorHex.toColorInt())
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
                                    val isDark = isColorDark(try { selectedColorHex.toColorInt() } catch (_: Exception) { 0 })
                                    if (isDark) Color.White else Color.Black
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Items 3...N: Preset Colors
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
                            text = "Background Limlak tel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = { customImageUri = null }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Clear Custom Image",
                                modifier = Modifier.size(16.dp)
                            )
                            //Spacer(modifier = Modifier.width(4.dp))
                            //Text("Lim lakmang in", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Image Preview Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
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
            containerColor = MaterialTheme.colorScheme.primaryContainer,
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
                        text = "Color code gelh in (e.g. #3B2323, #1A237E, #1B5E20):",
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
                            try { Color(it.toColorInt()) } catch (_: Exception) { null }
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
                            text = "HEX code diklou (e.g. #3B2323)",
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
