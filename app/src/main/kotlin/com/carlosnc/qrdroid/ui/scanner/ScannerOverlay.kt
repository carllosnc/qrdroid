package com.carlosnc.qrdroid.ui.scanner

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.carlosnc.qrdroid.R
import com.carlosnc.qrdroid.ui.theme.QrdroidTheme

@Composable
fun ScannerOverlay(
    modifier: Modifier = Modifier,
    isScanningActive: Boolean = true,
    laserColor: Color = QrdroidTheme.extendedColors.scannerAccent,
    cornerColor: Color = Color.White,
    scrimColor: Color = Color(0x99000000)
) {
    val laserAlpha by animateFloatAsState(
        targetValue = if (isScanningActive) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "laser_alpha"
    )

    val laserProgress = if (isScanningActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser")
        val animatedProgress by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "laser_progress"
        )
        animatedProgress
    } else {
        0.5f
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        // Adapt reticle size cleanly for both portrait phones and shorter landscape/split-screen viewports
        val maxReticleFromWidth = (maxWidth * 0.74f).coerceIn(210.dp, 320.dp)
        val maxReticleFromHeight = (maxHeight * 0.48f).coerceAtLeast(160.dp)
        val reticleSize = minOf(maxReticleFromWidth, maxReticleFromHeight)
        val reticleTop = ((maxHeight - reticleSize) / 2.4f).coerceAtLeast(88.dp)
        val reticleBottom = reticleTop + reticleSize

        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            val boxWidth = reticleSize.toPx()
            val boxHeight = boxWidth
            val left = (canvasWidth - boxWidth) / 2f
            val top = reticleTop.toPx()
            val right = left + boxWidth
            val bottom = top + boxHeight
            val cornerRadius = 24.dp.toPx()
            val cornerLength = 38.dp.toPx()
            val strokeWidth = 5.dp.toPx()

            // 1. Hollow scrim cutout
            val fullScreenPath = Path().apply {
                addRect(Rect(0f, 0f, canvasWidth, canvasHeight))
            }
            val cutPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(left, top, right, bottom),
                        cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                    )
                )
            }
            val hollowScrimPath = Path.combine(
                operation = PathOperation.Difference,
                path1 = fullScreenPath,
                path2 = cutPath
            )
            drawPath(path = hollowScrimPath, color = scrimColor)

            val cornerStroke = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            // 2. Continuous rounded corner brackets
            val tlPath = Path().apply {
                moveTo(left, top + cornerLength)
                lineTo(left, top + cornerRadius)
                quadraticTo(left, top, left + cornerRadius, top)
                lineTo(left + cornerLength, top)
            }
            drawPath(path = tlPath, color = cornerColor, style = cornerStroke)

            val trPath = Path().apply {
                moveTo(right - cornerLength, top)
                lineTo(right - cornerRadius, top)
                quadraticTo(right, top, right, top + cornerRadius)
                lineTo(right, top + cornerLength)
            }
            drawPath(path = trPath, color = cornerColor, style = cornerStroke)

            val blPath = Path().apply {
                moveTo(left, bottom - cornerLength)
                lineTo(left, bottom - cornerRadius)
                quadraticTo(left, bottom, left + cornerRadius, bottom)
                lineTo(left + cornerLength, bottom)
            }
            drawPath(path = blPath, color = cornerColor, style = cornerStroke)

            val brPath = Path().apply {
                moveTo(right - cornerLength, bottom)
                lineTo(right - cornerRadius, bottom)
                quadraticTo(right, bottom, right, bottom - cornerRadius)
                lineTo(right, bottom - cornerLength)
            }
            drawPath(path = brPath, color = cornerColor, style = cornerStroke)

            // 3. Animated laser beam inset inside the rounded corners so it never collides with brackets
            if (laserAlpha > 0.01f) {
                val verticalInset = cornerRadius
                val travelSpan = (boxHeight - verticalInset * 2f).coerceAtLeast(1f)
                val laserY = top + verticalInset + (travelSpan * laserProgress)
                val laserMargin = 14.dp.toPx()
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            laserColor.copy(alpha = 0.7f * laserAlpha),
                            laserColor.copy(alpha = laserAlpha),
                            laserColor.copy(alpha = 0.7f * laserAlpha),
                            Color.Transparent
                        ),
                        startX = left + laserMargin,
                        endX = right - laserMargin
                    ),
                    topLeft = Offset(left + laserMargin, laserY - 1.5.dp.toPx()),
                    size = Size(boxWidth - (laserMargin * 2), 3.dp.toPx())
                )
            }
        }

        // Instructional text dynamically positioned below the reticle
        val showInstruction = (maxHeight - reticleBottom) > 120.dp
        if (showInstruction) {
            Text(
                text = stringResource(R.string.scanner_instruction),
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = reticleBottom + 20.dp)
                    .padding(horizontal = 32.dp)
            )
        }
    }
}
