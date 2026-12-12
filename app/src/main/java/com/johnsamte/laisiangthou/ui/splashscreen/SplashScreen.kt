package com.johnsamte.laisiangthou.ui.splashscreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import android.content.res.Configuration
import androidx.compose.ui.graphics.graphicsLayer
import com.johnsamte.laisiangthou.ui.theme.LaisiangthouTheme

@Composable
fun SplashScreen() {

    val isDark = isSystemInDarkTheme()

    val background = if (isDark) {
        Color(0xFF06132D)
    } else {
        Color(0xFFF5F8FF)
    }

    val textColor = if (isDark) {
        Color(0xFFFFFFFF)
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
        delay(150)
        visible = true
    }

    Box(
        modifier = Modifier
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
                            Color(0xFFFFFFFF),
                            Color(0xFFEAF2FF)
                        )
                    }
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        SplashBackgroundArtwork(
            isDark = isDark
        )

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(
                animationSpec = tween(1000)
            ) + scaleIn(
                initialScale = 0.85f,
                animationSpec = tween(1000)
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 28.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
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
                        center = androidx.compose.ui.geometry.Offset(
                            cx,
                            h * 0.40f
                        )
                    )

                    // Golden cross shadow
                    drawLine(
                        color = Color(0xFFB47718).copy(alpha = 0.35f),
                        start = androidx.compose.ui.geometry.Offset(
                            cx + 2.dp.toPx(),
                            h * 0.10f + 2.dp.toPx()
                        ),
                        end = androidx.compose.ui.geometry.Offset(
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

                        val phase = (particleProgress + index * 0.13f) % 1f

                        val x = w * point.first
                        val y = h * (point.second - phase * 0.12f)

                        val alpha = kotlin.math.sin(
                            phase * kotlin.math.PI.toFloat()
                        ).coerceIn(0f, 1f)

                        drawCircle(
                            color = gold.copy(alpha = alpha * 0.85f),
                            radius = (2f + (index % 3)) * density,
                            center = androidx.compose.ui.geometry.Offset(x, y)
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
                        start = androidx.compose.ui.geometry.Offset(
                            cx,
                            h * 0.10f
                        ),
                        end = androidx.compose.ui.geometry.Offset(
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
                        start = androidx.compose.ui.geometry.Offset(
                            cx - w * 0.22f,
                            h * 0.30f
                        ),
                        end = androidx.compose.ui.geometry.Offset(
                            cx + w * 0.22f,
                            h * 0.30f
                        ),
                        strokeWidth = 11.dp.toPx(),
                        cap = StrokeCap.Round
                    )



                // Animated golden light rays
                    val rayPath = Path()

                    val rayCenterX = cx
                    val rayCenterY = h * 0.40f

                    for (i in 0 until 16) {
                        val angle = Math.toRadians(i * 22.5 - 90.0)

                        val innerRadius = w * 0.20f
                        val outerRadius = w * 0.43f

                        val startX = rayCenterX +
                                kotlin.math.cos(angle).toFloat() * innerRadius

                        val startY = rayCenterY +
                                kotlin.math.sin(angle).toFloat() * innerRadius

                        val endX = rayCenterX +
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

                    val pageColor = if (isDark) {
                        Color(0xFFFFF4D6)
                    } else {
                        Color.White
                    }

                    // Softly shaded Bible pages
                    val pageBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF),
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
                        start = androidx.compose.ui.geometry.Offset(
                            cx,
                            h * 0.75f
                        ),
                        end = androidx.compose.ui.geometry.Offset(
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
                            start = androidx.compose.ui.geometry.Offset(
                                w * 0.18f,
                                y
                            ),
                            end = androidx.compose.ui.geometry.Offset(
                                cx - w * 0.04f,
                                y + h * 0.025f
                            ),
                            strokeWidth = 1.dp.toPx()
                        )

                        drawLine(
                            color = Color(0xFFB8A98A),
                            start = androidx.compose.ui.geometry.Offset(
                                cx + w * 0.04f,
                                y + h * 0.025f
                            ),
                            end = androidx.compose.ui.geometry.Offset(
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
                    text = "Laisiangthou",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Subtitle
                Text(
                    text = "Paite Holy Bible",
                    fontSize = 19.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    color = gold
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Scripture
                Text(
                    text = "Laisiangthou peuhmah " +
                            "Pathian hatkhum a piak ahi a; " +
                            "huaiziak in thuhilhna ding, " +
                            "taihilhna ding, bawlhoihna ding, " +
                            "diktatna lam a kichilna ding " +
                            "in aphatuam hi.",
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    fontStyle = FontStyle.Italic,
                    color = secondaryColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Bible reference
                Text(
                    text = "2 Timothi 3:16",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = gold
                )

                Spacer(modifier = Modifier.height(35.dp))

                // Loading animation
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    color = gold,
                    strokeWidth = 3.dp
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "READ  •  REFLECT  •  GROW",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp,
                    color = secondaryColor
                )
            }
        }

        // Copyright at bottom center
        Text(
            text = "©Johnsamte",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
            color = secondaryColor.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )
    }
}


@Composable
private fun SplashBackgroundArtwork(
    isDark: Boolean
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
            style = Stroke(
                width = 3.dp.toPx()
            )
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
            style = Stroke(
                width = 2.dp.toPx()
            )
        )
    }
}

@Preview(
    name = "Laisiangthou - Light Theme",
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun SplashScreenLightPreview() {
    LaisiangthouTheme {
        SplashScreen()
    }
}

@Preview(
    name = "Laisiangthou - Dark Theme",
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun SplashScreenDarkPreview() {
    LaisiangthouTheme {
        SplashScreen()
    }
}
