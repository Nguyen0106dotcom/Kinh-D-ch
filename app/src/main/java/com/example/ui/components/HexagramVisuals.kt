package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LineType
import com.example.model.Trigram
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders 6 Yin/Yang lines of a hexagram from top (Hào 6) down to bottom (Hào 1).
 * [linesFromBottom] has 6 elements where index 0 = Hào 1 (Sơ) and index 5 = Hào 6 (Thượng).
 * [movingIndices] contains 1-based indices (1..6) of moving lines (Hào Động).
 */
@Composable
fun HexagramLinesDiagram(
    linesFromBottom: List<Boolean>,
    modifier: Modifier = Modifier,
    movingIndices: Set<Int> = emptySet(),
    lineWidth: Dp = 88.dp,
    lineHeight: Dp = 8.dp,
    lineSpacing: Dp = 6.dp,
    showLabels: Boolean = false,
    yangColor: Color = MaterialTheme.colorScheme.onSurface,
    yinColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
    movingColor: Color = MaterialTheme.colorScheme.primary
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(lineSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Render top (index 5 = Hào 6) to bottom (index 0 = Hào 1)
        for (idx in (linesFromBottom.size - 1) downTo 0) {
            val isYang = linesFromBottom[idx]
            val lineNum = idx + 1
            val isMoving = lineNum in movingIndices
            val barColor = if (isMoving) movingColor else if (isYang) yangColor else yinColor

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (showLabels) {
                    Text(
                        text = "H$lineNum",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isMoving) movingColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(24.dp),
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Canvas(modifier = Modifier.size(width = lineWidth, height = lineHeight)) {
                    val corner = CornerRadius(size.height / 2f, size.height / 2f)
                    if (isYang) {
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = corner
                        )
                    } else {
                        val gap = size.width * 0.16f
                        val segmentWidth = (size.width - gap) / 2f
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset.Zero,
                            size = Size(segmentWidth, size.height),
                            cornerRadius = corner
                        )
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(segmentWidth + gap, 0f),
                            size = Size(segmentWidth, size.height),
                            cornerRadius = corner
                        )
                    }
                }

                if (showLabels) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isMoving) "●" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = movingColor,
                        modifier = Modifier.width(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * Renders 6 tossed [LineType] slots from top (6) to bottom (1), leaving uncast slots as dotted outlines.
 */
@Composable
fun InteractiveCastingHexagramBoard(
    tossedLines: List<LineType>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val inkColor = MaterialTheme.colorScheme.onSurface
    val emptyTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (slot in 5 downTo 0) {
            val line = tossedLines.getOrNull(slot)
            val haoName = when (slot) {
                0 -> "Sơ (1)"
                1 -> "Nhị (2)"
                2 -> "Tam (3)"
                3 -> "Tứ (4)"
                4 -> "Ngũ (5)"
                else -> "Thượng (6)"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = haoName,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (line?.isMoving == true) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(76.dp)
                )

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                ) {
                    val corner = CornerRadius(size.height / 2f, size.height / 2f)
                    if (line == null) {
                        drawRoundRect(
                            color = emptyTrackColor,
                            topLeft = Offset(0f, size.height * 0.25f),
                            size = Size(size.width, size.height * 0.5f),
                            cornerRadius = corner,
                            style = Stroke(width = 2.5f)
                        )
                    } else {
                        val color = if (line.isMoving) primaryColor else inkColor
                        if (line.isYang) {
                            drawRoundRect(
                                color = color,
                                topLeft = Offset.Zero,
                                size = size,
                                cornerRadius = corner
                            )
                        } else {
                            val gap = size.width * 0.14f
                            val seg = (size.width - gap) / 2f
                            drawRoundRect(
                                color = color,
                                topLeft = Offset.Zero,
                                size = Size(seg, size.height),
                                cornerRadius = corner
                            )
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(seg + gap, 0f),
                                size = Size(seg, size.height),
                                cornerRadius = corner
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = line?.shortLabel ?: "Chờ gieo",
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        line == null -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        line.isMoving -> primaryColor
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.width(86.dp),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

/**
 * Renders 3 antique bronze I Ching coins with square center hole.
 */
@Composable
fun AntiqueCoinsRow(
    coins: List<Boolean>,
    isTossing: Boolean,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isTossing) 540f else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 220f),
        label = "coin_flip"
    )
    val bronzeOuter = MaterialTheme.colorScheme.tertiary
    val bronzeInner = MaterialTheme.colorScheme.tertiaryContainer
    val holeBg = MaterialTheme.colorScheme.surface
    val yangAccent = MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        coins.forEachIndexed { index, isYang ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .graphicsLayer {
                            rotationX = rotation + index * 30f
                            cameraDistance = 12f * density
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        drawCircle(
                            color = if (isYang) bronzeOuter else bronzeOuter.copy(alpha = 0.72f),
                            radius = radius
                        )
                        drawCircle(
                            color = bronzeInner,
                            radius = radius * 0.80f
                        )
                        drawCircle(
                            color = if (isYang) yangAccent else bronzeOuter,
                            radius = radius * 0.80f,
                            style = Stroke(width = 3f)
                        )
                        // Traditional square hole
                        val holeSize = size.minDimension * 0.28f
                        drawRect(
                            color = holeBg,
                            topLeft = Offset(
                                (size.width - holeSize) / 2f,
                                (size.height - holeSize) / 2f
                            ),
                            size = Size(holeSize, holeSize)
                        )
                        drawRect(
                            color = bronzeOuter,
                            topLeft = Offset(
                                (size.width - holeSize) / 2f,
                                (size.height - holeSize) / 2f
                            ),
                            size = Size(holeSize, holeSize),
                            style = Stroke(width = 2.5f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isYang) "Dương (3)" else "Âm (2)",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isYang) yangAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Interactive Bagua (Bát Quái) Compass with Taiji Yin-Yang core and 8 clickable Trigram nodes.
 */
@Composable
fun BaguaInteractiveWheel(
    trigramsInOrder: List<Trigram>,
    selectedTrigram: Trigram,
    onSelectTrigram: (Trigram) -> Unit,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.outline
    val darkHalf = MaterialTheme.colorScheme.onSurface
    val lightHalf = MaterialTheme.colorScheme.surface
    val goldRing = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension * 0.44f
            val innerR = size.minDimension * 0.16f

            // Subtle concentric Bagua rings
            drawCircle(
                color = goldRing.copy(alpha = 0.35f),
                radius = outerR,
                center = center,
                style = Stroke(width = 2.5f)
            )
            drawCircle(
                color = lineColor.copy(alpha = 0.4f),
                radius = outerR * 0.62f,
                center = center,
                style = Stroke(width = 1.5f)
            )

            // Radial guide lines
            for (i in 0 until 8) {
                val angleRad = (i * 45.0 - 90.0) * PI / 180.0
                val start = Offset(
                    center.x + (innerR * 1.15f) * cos(angleRad).toFloat(),
                    center.y + (innerR * 1.15f) * sin(angleRad).toFloat()
                )
                val end = Offset(
                    center.x + (outerR * 0.85f) * cos(angleRad).toFloat(),
                    center.y + (outerR * 0.85f) * sin(angleRad).toFloat()
                )
                drawLine(
                    color = lineColor.copy(alpha = 0.25f),
                    start = start,
                    end = end,
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
            }

            // Center Taiji Yin-Yang
            drawCircle(color = lightHalf, radius = innerR, center = center)
            drawArc(
                color = darkHalf,
                startAngle = -90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - innerR, center.y - innerR),
                size = Size(innerR * 2, innerR * 2)
            )
            drawCircle(
                color = darkHalf,
                radius = innerR / 2f,
                center = Offset(center.x, center.y - innerR / 2f)
            )
            drawCircle(
                color = lightHalf,
                radius = innerR / 2f,
                center = Offset(center.x, center.y + innerR / 2f)
            )
            drawCircle(
                color = lightHalf,
                radius = innerR * 0.16f,
                center = Offset(center.x, center.y - innerR / 2f)
            )
            drawCircle(
                color = darkHalf,
                radius = innerR * 0.16f,
                center = Offset(center.x, center.y + innerR / 2f)
            )
            drawCircle(
                color = goldRing,
                radius = innerR,
                center = center,
                style = Stroke(width = 3f)
            )
        }

        // Place 8 interactive trigram badges around the circle
        // Index 0 = Top (North/South depending on XianTian/HouTian)
        trigramsInOrder.forEachIndexed { idx, trigram ->
            val angleRad = (idx * 45.0 - 90.0) * PI / 180.0
            val biasX = cos(angleRad).toFloat() * 0.40f
            val biasY = sin(angleRad).toFloat() * 0.40f
            val isSelected = trigram == selectedTrigram

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = size.width * biasX
                        translationY = size.height * biasY
                    },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    tonalElevation = if (isSelected) 6.dp else 2.dp,
                    shadowElevation = if (isSelected) 4.dp else 1.dp,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                        .clickable { onSelectTrigram(trigram) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(2.dp)
                    ) {
                        Text(
                            text = trigram.symbol,
                            fontSize = 16.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = trigram.vietnameseName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SealBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Box(
        modifier = modifier
            .background(containerColor, RoundedCornerShape(6.dp))
            .border(1.dp, contentColor.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}
