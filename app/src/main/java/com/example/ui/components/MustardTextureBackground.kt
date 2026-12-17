package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Rich textured backdrop featuring a light mustard-yellow & soft saffron-orange base,
 * a continuous flowing stream of golden mustard oil ("तेल की एक धार"),
 * and scattered yellow mustard flowers & black mustard seeds.
 */
@Composable
fun MustardOilTexturedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "oil_stream_flow")
    val flowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "oil_flow_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFE585),
                        Color(0xFFFFC966),
                        Color(0xFFFFAE52),
                        Color(0xFFFFBF5E)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft warm radial oil glow patches for organic texture depth
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF5B8).copy(alpha = 0.6f), Color.Transparent),
                    center = Offset(w * 0.22f, h * 0.30f),
                    radius = w * 0.62f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF9248).copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.65f),
                    radius = w * 0.65f
                )
            )

            // Continuous S-curved Golden Mustard Oil Stream ("एक धार में तेल का फ्लो")
            val oilPath = Path().apply {
                moveTo(w * 0.68f, -12.dp.toPx())
                cubicTo(
                    w * 0.42f, h * 0.20f,
                    w * 0.88f, h * 0.38f,
                    w * 0.48f, h * 0.56f
                )
                cubicTo(
                    w * 0.14f, h * 0.72f,
                    w * 0.76f, h * 0.88f,
                    w * 0.52f, h + 16.dp.toPx()
                )
            }

            // Soft warm oil halo
            drawPath(
                path = oilPath,
                color = Color(0xFFFFE066).copy(alpha = 0.42f),
                style = Stroke(width = 38.dp.toPx(), cap = StrokeCap.Round)
            )
            // Main rich golden-amber flowing oil stream
            drawPath(
                path = oilPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF5A600).copy(alpha = 0.58f),
                        Color(0xFFE07A00).copy(alpha = 0.50f),
                        Color(0xFFF5B700).copy(alpha = 0.58f)
                    )
                ),
                style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
            )
            // Bright specular golden core line inside the oil stream
            drawPath(
                path = oilPath,
                color = Color(0xFFFFF8C4).copy(alpha = 0.72f),
                style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Animated shimmering oil droplets moving steadily down the stream
            val measure = PathMeasure().apply { setPath(oilPath, false) }
            val pathLen = measure.length
            for (i in 0 until 6) {
                val frac = (flowPhase + i / 6f) % 1f
                val pos = measure.getPosition(pathLen * frac)
                drawCircle(
                    color = Color(0xFFFFFBE0).copy(alpha = 0.85f),
                    radius = 4.2.dp.toPx(),
                    center = pos
                )
                drawCircle(
                    color = Color(0xFFE08200).copy(alpha = 0.35f),
                    radius = 8.dp.toPx(),
                    center = pos
                )
            }

            // Subtle secondary thin golden oil ribbon on left edge
            val leftStream = Path().apply {
                moveTo(w * 0.08f, h * 0.18f)
                cubicTo(
                    w * 0.18f, h * 0.38f,
                    w * 0.03f, h * 0.62f,
                    w * 0.12f, h * 0.94f
                )
            }
            drawPath(
                path = leftStream,
                color = Color(0xFFE59400).copy(alpha = 0.25f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )

            // Scattered Yellow Sarso Flowers ("जगह-जगह सरसों के फूल")
            val flowerSpecs = listOf(
                Triple(0.08f, 0.24f, 11f),
                Triple(0.92f, 0.22f, 13f),
                Triple(0.06f, 0.44f, 10f),
                Triple(0.94f, 0.48f, 12f),
                Triple(0.10f, 0.68f, 13f),
                Triple(0.91f, 0.74f, 10f),
                Triple(0.07f, 0.88f, 11f),
                Triple(0.93f, 0.91f, 12f),
                Triple(0.50f, 0.41f, 9f),
                Triple(0.49f, 0.69f, 10f)
            )
            flowerSpecs.forEachIndexed { idx, (fx, fy, rDp) ->
                drawSarsoFlower(
                    center = Offset(w * fx, h * fy),
                    radius = rDp.dp.toPx(),
                    rotationDeg = idx * 28f
                )
            }

            // Scattered Glossy Black Mustard Seeds ("जगह-जगह काले सरसों के दाने")
            val seedClusters = listOf(
                Offset(w * 0.12f, h * 0.27f),
                Offset(w * 0.88f, h * 0.26f),
                Offset(w * 0.05f, h * 0.56f),
                Offset(w * 0.94f, 0.61f),
                Offset(w * 0.13f, h * 0.79f),
                Offset(w * 0.87f, 0.82f),
                Offset(w * 0.34f, h * 0.53f),
                Offset(w * 0.66f, 0.53f),
                Offset(w * 0.50f, 0.83f),
                Offset(w * 0.22f, 0.93f),
                Offset(w * 0.78f, 0.94f)
            )
            seedClusters.forEachIndexed { idx, center ->
                drawSarsoSeedCluster(center = center, seedVariant = idx)
            }
        }

        content()
    }
}

private fun DrawScope.drawSarsoFlower(
    center: Offset,
    radius: Float,
    rotationDeg: Float
) {
    rotate(degrees = rotationDeg, pivot = center) {
        val petalOffset = radius * 0.56f
        val petalRadius = radius * 0.44f
        val angles = listOf(0.0, PI / 2.0, PI, 3.0 * PI / 2.0)
        angles.forEach { angle ->
            val px = center.x + (petalOffset * cos(angle)).toFloat()
            val py = center.y + (petalOffset * sin(angle)).toFloat()
            drawCircle(
                color = Color(0xFFFFD83B).copy(alpha = 0.88f),
                radius = petalRadius,
                center = Offset(px, py)
            )
            drawCircle(
                color = Color(0xFFFFF59D).copy(alpha = 0.72f),
                radius = petalRadius * 0.58f,
                center = Offset(px - petalRadius * 0.15f, py - petalRadius * 0.15f)
            )
        }
        // Flower center
        drawCircle(
            color = Color(0xFFC25900).copy(alpha = 0.85f),
            radius = radius * 0.26f,
            center = center
        )
        drawCircle(
            color = Color(0xFFFFB300),
            radius = radius * 0.14f,
            center = center
        )
    }
}

private fun DrawScope.drawSarsoSeedCluster(
    center: Offset,
    seedVariant: Int
) {
    val seedRadius = 2.6.dp.toPx()
    val offsets = listOf(
        Offset(-7f, -4f),
        Offset(0f, -6f),
        Offset(6f, -2f),
        Offset(-4f, 3f),
        Offset(3f, 4f),
        Offset(9f, 5f),
        Offset(-9f, 6f)
    )
    offsets.forEachIndexed { i, rel ->
        val pos = Offset(
            x = center.x + (rel.x * 0.75f).dp.toPx() + ((seedVariant + i) % 3) * 1.1f,
            y = center.y + (rel.y * 0.75f).dp.toPx()
        )
        drawCircle(
            color = Color(0xFF1F1613).copy(alpha = 0.84f),
            radius = seedRadius,
            center = pos
        )
        // Glossy seed highlight
        drawCircle(
            color = Color(0xFF8C7365).copy(alpha = 0.75f),
            radius = seedRadius * 0.36f,
            center = Offset(pos.x - seedRadius * 0.28f, pos.y - seedRadius * 0.28f)
        )
    }
}
