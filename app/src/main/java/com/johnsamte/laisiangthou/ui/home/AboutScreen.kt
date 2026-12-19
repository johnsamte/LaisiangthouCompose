
package com.johnsamte.laisiangthou.ui.home

import android.content.Intent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.johnsamte.laisiangthou.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AboutScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val isDark = isSystemInDarkTheme()

    val textColor = if (isDark) {
        Color.White
    } else {
        Color(0xFF102D69)
    }

    val secondaryColor = if (isDark) {
        Color(0xFFE3E8F5)
    } else {
        Color(0xFF455A80)
    }

    val gold = Color(0xFFFFC857)

    val transition = rememberInfiniteTransition(
        label = "Bible glow"
    )

    val glowAlpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Glow"
    )

    val particleProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000),
            repeatMode = RepeatMode.Restart
        ),
        label = "Golden particles"
    )

    val floatOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Bible floating"
    )

    var visible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        delay(150.milliseconds)
        visible = true
    }

    val appVersion = remember {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName ?: "Unknown"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            Color(0xFF020817),
                            Color(0xFF0A1D42),
                            Color(0xFF06132D)
                        )
                    } else {
                        listOf(
                            Color(0xFFE6F1FF),
                            Color.White,
                            Color(0xFFEAF2FF)
                        )
                    }
                )
            )
    ) {

        // Background artwork
        SplashBackgroundArtwork(
            isDark = isDark
        )

        // Main layout: content above, footer below
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 48.dp,
                    bottom = 12.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Main content container (holds layout space constant so bottom section doesn't flicker/jump)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = visible,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(
                        animationSpec = tween(1000)
                    ) + scaleIn(
                        initialScale = 0.85f,
                        animationSpec = tween(1000)
                    )
                ) {

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // Bible and Cross Logo
                        Canvas(
                            modifier = Modifier
                                .size(190.dp)
                                .graphicsLayer {
                                    translationY = floatOffset.dp.toPx()
                                }
                        ) {

                            val w = size.width
                            val h = size.height
                            val cx = w / 2f

                            // Golden glow
                            drawCircle(
                                color = gold.copy(alpha = glowAlpha),
                                radius = w * 0.27f,
                                center = Offset(
                                    cx,
                                    h * 0.40f
                                )
                            )

                            // Golden cross shadow
                            drawLine(
                                color = Color(0xFFB47718).copy(alpha = 0.35f),
                                start = Offset(
                                    cx + 2.dp.toPx(),
                                    h * 0.10f + 2.dp.toPx()
                                ),
                                end = Offset(
                                    cx + 2.dp.toPx(),
                                    h * 0.69f + 2.dp.toPx()
                                ),
                                strokeWidth = 16.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Floating golden particles
                            val particles = listOf(
                                0.15f to 0.30f,
                                0.82f to 0.25f,
                                0.10f to 0.48f,
                                0.90f to 0.45f,
                                0.25f to 0.55f,
                                0.75f to 0.53f,
                                0.35f to 0.18f,
                                0.68f to 0.16f
                            )

                            particles.forEachIndexed { index, point ->

                                val phase =
                                    (particleProgress + index * 0.13f) % 1f

                                val x = w * point.first
                                val y = h * (point.second - phase * 0.12f)

                                val alpha = kotlin.math.sin(
                                    phase * kotlin.math.PI.toFloat()
                                ).coerceIn(0f, 1f)

                                drawCircle(
                                    color = gold.copy(alpha = alpha * 0.85f),
                                    radius = (2f + (index % 3)) * density,
                                    center = Offset(x, y)
                                )
                            }

                            // Cross vertical beam
                            drawLine(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFF0B0),
                                        Color(0xFFFFC857),
                                        Color(0xFFD99527)
                                    ),
                                    startY = h * 0.10f,
                                    endY = h * 0.69f
                                ),
                                start = Offset(
                                    cx,
                                    h * 0.10f
                                ),
                                end = Offset(
                                    cx,
                                    h * 0.69f
                                ),
                                strokeWidth = 11.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Cross horizontal beam
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFD99527),
                                        Color(0xFFFFE6A0),
                                        Color(0xFFFFC857)
                                    ),
                                    startX = cx - w * 0.22f,
                                    endX = cx + w * 0.22f
                                ),
                                start = Offset(
                                    cx - w * 0.22f,
                                    h * 0.30f
                                ),
                                end = Offset(
                                    cx + w * 0.22f,
                                    h * 0.30f
                                ),
                                strokeWidth = 11.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Animated golden light rays
                            val rayPath = Path()

                            val rayCenterY = h * 0.40f

                            for (i in 0 until 16) {
                                val angle = Math.toRadians(i * 22.5 - 90.0)

                                val innerRadius = w * 0.20f
                                val outerRadius = w * 0.43f

                                val startX = cx +
                                        kotlin.math.cos(angle).toFloat() * innerRadius

                                val startY = rayCenterY +
                                        kotlin.math.sin(angle).toFloat() * innerRadius

                                val endX = cx +
                                        kotlin.math.cos(angle).toFloat() * outerRadius

                                val endY = rayCenterY +
                                        kotlin.math.sin(angle).toFloat() * outerRadius

                                rayPath.moveTo(startX, startY)
                                rayPath.lineTo(endX, endY)
                            }

                            drawPath(
                                path = rayPath,
                                color = gold.copy(alpha = glowAlpha * 0.55f),
                                style = Stroke(
                                    width = 1.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            )

                            // Left Bible page
                            val leftPage = Path().apply {
                                moveTo(cx, h * 0.76f)
                                cubicTo(
                                    cx - w * 0.18f, h * 0.67f,
                                    w * 0.18f, h * 0.61f,
                                    w * 0.08f, h * 0.64f
                                )
                                cubicTo(
                                    w * 0.04f, h * 0.66f,
                                    w * 0.07f, h * 0.81f,
                                    w * 0.12f, h * 0.84f
                                )
                                cubicTo(
                                    w * 0.27f, h * 0.85f,
                                    cx - w * 0.10f, h * 0.79f,
                                    cx, h * 0.86f
                                )
                                close()
                            }

                            // Right Bible page
                            val rightPage = Path().apply {
                                moveTo(cx, h * 0.76f)
                                cubicTo(
                                    cx + w * 0.18f, h * 0.67f,
                                    w * 0.82f, h * 0.61f,
                                    w * 0.92f, h * 0.64f
                                )
                                cubicTo(
                                    w * 0.96f, h * 0.66f,
                                    w * 0.93f, h * 0.81f,
                                    w * 0.88f, h * 0.84f
                                )
                                cubicTo(
                                    w * 0.73f, h * 0.85f,
                                    cx + w * 0.10f, h * 0.79f,
                                    cx, h * 0.86f
                                )
                                close()
                            }

                            // Softly shaded Bible pages
                            val pageBrush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White,
                                    Color(0xFFFFF5D9),
                                    Color(0xFFE9D5A5)
                                ),
                                startY = h * 0.60f,
                                endY = h * 0.88f
                            )

                            drawPath(
                                path = leftPage,
                                brush = pageBrush
                            )

                            drawPath(
                                path = rightPage,
                                brush = pageBrush
                            )

                            drawPath(
                                path = leftPage,
                                color = gold,
                                style = Stroke(width = 2.dp.toPx())
                            )

                            drawPath(
                                path = rightPage,
                                color = gold,
                                style = Stroke(width = 2.dp.toPx())
                            )

                            // Bible center
                            drawLine(
                                color = Color(0xFFB47B20),
                                start = Offset(
                                    cx,
                                    h * 0.75f
                                ),
                                end = Offset(
                                    cx,
                                    h * 0.86f
                                ),
                                strokeWidth = 2.dp.toPx()
                            )

                            // Page details
                            for (i in 0..3) {
                                val y = h * (0.69f + i * 0.035f)

                                drawLine(
                                    color = Color(0xFFB8A98A),
                                    start = Offset(
                                        w * 0.18f,
                                        y
                                    ),
                                    end = Offset(
                                        cx - w * 0.04f,
                                        y + h * 0.025f
                                    ),
                                    strokeWidth = 1.dp.toPx()
                                )

                                drawLine(
                                    color = Color(0xFFB8A98A),
                                    start = Offset(
                                        cx + w * 0.04f,
                                        y + h * 0.025f
                                    ),
                                    end = Offset(
                                        w * 0.82f,
                                        y
                                    ),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // App name
                        Text(
                            text = "Paite Laisiangthou",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Scrollable Scripture section

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "Laisiangthou is a Bible reading app designed to make reading, studying, and exploring God's Word easier and more meaningful in the Paite language.\n\n" +
                                        "As the Scripture says: “Thy word is a lamp unto my feet, and a light unto my path.” — Psalm 119:105\n\n" +
                                        "Our mission is founded on the truth that all Scripture is inspired by God and given to teach us His truth, correct our ways, and train us in righteousness." +
                                        "Through Laisiangthou, we aim to encourage everyone to read, study, understand, and meditate on God's Word, allowing the Scriptures to shape our hearts, " +
                                        "strengthen our faith, correct our lives, and guide us toward righteousness." +
                                        "We believe that God's Word is not merely meant to be read, but to be understood, lived out, and practiced in our daily lives. " +
                                        "May Laisiangthou help every reader grow in the knowledge of God's truth and become equipped for every good work.\n\n" +
                                        "“All scripture is given by inspiration of God, and is profitable for doctrine, for reproof, for correction, for instruction in righteousness.”— 2 Timothy 3:16",
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                fontStyle = FontStyle.Italic,
                                color = secondaryColor,
                                textAlign = TextAlign.Left
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Features Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Feature khenkhat",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    )

                                    FeatureRow(
                                        icon = Icons.Default.Bookmark,
                                        title = "Bookmark & Notes",
                                        description = "Thuvualte mun tuamtuam baihlam tak in Bookmark leh" +
                                                " mahni chiamtehna ding thuvual gelh in Notes a kepsak thei hi."
                                    )

                                    FeatureRow(
                                        icon = Icons.Default.Highlight,
                                        title = "Highlight",
                                        description = "Abung-ataangte rong tuamtuam in highlight bawltheih hi."
                                    )

                                    FeatureRow(
                                        icon = Icons.Default.Share,
                                        title = "Share & Limtoh share",
                                        description = "Abung-ataangte baihlam tak in limak toh le Share khiaktheih ziahziah hi."
                                    )

                                    FeatureRow(
                                        icon = Icons.Default.Image,
                                        title = "Compare",
                                        description = "Abung-ataangte baihlam tak in English atoh etkak theih hi."
                                    )
                                }
                            }

                            Text(
                                text = buildAnnotatedString {
                                    append("Support")

                                    pushLink(
                                        LinkAnnotation.Url(
                                            url = "mailto:johnsamte28@gmail.com?subject=Laisiangthou%20App%20Support"
                                        )
                                    )

                                    withStyle(
                                        SpanStyle(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium,
                                            textDecoration = TextDecoration.Underline
                                        )
                                    ) {
                                        append("@LaisiangthouApp")
                                    }

                                    pop()
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }

            // Bottom section: reserved space, no overlap
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "READ  •  REFLECT  •  GROW",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp,
                    color = secondaryColor
                )

                Text(
                    text = "©Johnsamte | v$appVersion",
                    color = if (isDark) {
                        Color.White.copy(alpha = 0.7f)
                    } else {
                        Color.Black.copy(alpha = 0.6f)
                    },
                    fontSize = 12.sp
                )

               // Spacer(modifier = Modifier.height(6.dp))

                // Paite image
                Image(
                    painter = painterResource(id = R.drawable.paite),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.89.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.FillBounds
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Feedback button
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = "mailto:johnsamte28@gmail.com".toUri()
                            putExtra(
                                Intent.EXTRA_EMAIL,
                                arrayOf("johnsamte28@gmail.com")
                            )
                            putExtra(
                                Intent.EXTRA_SUBJECT,
                                "Laisiangthou App Feedback"
                            )
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "App Version: $appVersion\n\nFeedback / Thute:\n"
                            )
                        }

                        try {
                            context.startActivity(
                                Intent.createChooser(
                                    intent,
                                    "Feedback Thon in"
                                )
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(text = "Feedback thon in")
                }
            }
        }

        // Back navigation
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 12.dp, top = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = if (isDark) Color.White else Color.Black
            )
        }
    }
}


@Composable
private fun SplashBackgroundArtwork(
    isDark: Boolean,
) {
    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {

        val w = size.width
        val h = size.height

        val mountainColor1 = if (isDark) {
            Color(0xFF102B55)
        } else {
            Color(0xFFB7D2F2)
        }

        val mountainColor2 = if (isDark) {
            Color(0xFF081D3D)
        } else {
            Color(0xFF8DB4E3)
        }

        val mountainColor3 = if (isDark) {
            Color(0xFF06152E)
        } else {
            Color(0xFFD6E6FA)
        }

        val gold = Color(0xFFFFC857)

        val blue = if (isDark) {
            Color(0xFF123C79)
        } else {
            Color(0xFF367FCB)
        }

        // Soft mountain range
        val mountain1 = Path().apply {
            moveTo(0f, h * 0.37f)
            lineTo(w * 0.20f, h * 0.29f)
            lineTo(w * 0.38f, h * 0.36f)
            lineTo(w * 0.61f, h * 0.27f)
            lineTo(w * 0.82f, h * 0.35f)
            lineTo(w, h * 0.28f)
            lineTo(w, h * 0.55f)
            lineTo(0f, h * 0.55f)
            close()
        }

        drawPath(
            path = mountain1,
            color = mountainColor1.copy(alpha = 0.32f)
        )

        // Second mountain range
        val mountain2 = Path().apply {
            moveTo(0f, h * 0.43f)
            lineTo(w * 0.17f, h * 0.36f)
            lineTo(w * 0.34f, h * 0.43f)
            lineTo(w * 0.56f, h * 0.34f)
            lineTo(w * 0.78f, h * 0.43f)
            lineTo(w, h * 0.35f)
            lineTo(w, h * 0.59f)
            lineTo(0f, h * 0.59f)
            close()
        }

        drawPath(
            path = mountain2,
            color = mountainColor2.copy(alpha = 0.25f)
        )

        // Foreground mountain silhouettes
        val mountain3 = Path().apply {
            moveTo(0f, h * 0.48f)
            lineTo(w * 0.24f, h * 0.42f)
            lineTo(w * 0.44f, h * 0.49f)
            lineTo(w * 0.70f, h * 0.40f)
            lineTo(w, h * 0.47f)
            lineTo(w, h * 0.61f)
            lineTo(0f, h * 0.61f)
            close()
        }

        drawPath(
            path = mountain3,
            color = mountainColor3.copy(alpha = 0.30f)
        )

        // Bottom flowing blue wave
        val blueWave = Path().apply {
            moveTo(0f, h * 0.925f)
            cubicTo(
                w * 0.25f, h * 0.88f,
                w * 0.60f, h * 0.98f,
                w, h * 0.90f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        drawPath(
            path = blueWave,
            brush = Brush.verticalGradient(
                colors = listOf(
                    blue.copy(alpha = 0.75f),
                    blue
                ),
                startY = h * 0.90f,
                endY = h
            )
        )

        // Golden flowing wave
        val goldWave = Path().apply {
            moveTo(0f, h * 0.945f)
            cubicTo(
                w * 0.30f, h * 0.91f,
                w * 0.65f, h * 0.98f,
                w, h * 0.925f
            )
        }

        drawPath(
            path = goldWave,
            brush = Brush.linearGradient(
                colors = listOf(
                    gold.copy(alpha = 0.65f),
                    Color(0xFFFFE4A0),
                    gold
                )
            ),
            style = Stroke(width = 3.dp.toPx())
        )

        // Second blue decorative wave
        val secondWave = Path().apply {
            moveTo(0f, h * 0.965f)
            cubicTo(
                w * 0.35f, h * 0.93f,
                w * 0.65f, h * 1.01f,
                w, h * 0.955f
            )
        }

        drawPath(
            path = secondWave,
            color = Color(0xFF4B96E8).copy(
                alpha = if (isDark) 0.35f else 0.65f
            ),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
private fun FeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(22.dp)
                .padding(top = 2.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
