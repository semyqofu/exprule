package com.semyqofu.exprule.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * In-app Exprule mascot: Material 3 Expressive Cookie9Sided green badge
 * with a smaller, optically centered sky-blue UwU face.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpruleMascotLogo(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    animateCookie: Boolean = false,
    cookieColorTop: Color = Color(0xFFBEFF96),
    cookieColorBottom: Color = Color(0xFF8AE558),
    faceColor: Color = Color(0xFF2E9BFF)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cookieSpin")
    val cookieAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cookieRotation"
    )

    val cookieShape = MaterialShapes.Cookie9Sided.toShape()

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(if (animateCookie) cookieAngle else 0f)
                .clip(cookieShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(cookieColorTop, cookieColorBottom)
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = this.size.minDimension
            val strokePx = s * 0.068f
            val haloPx = s * 0.108f

            rotate(degrees = -14f) {
                val leftU = Path().apply {
                    moveTo(s * 0.24f, s * 0.39f)
                    cubicTo(s * 0.24f, s * 0.55f, s * 0.38f, s * 0.55f, s * 0.38f, s * 0.39f)
                }
                val midW = Path().apply {
                    moveTo(s * 0.40f, s * 0.60f)
                    cubicTo(s * 0.41f, s * 0.71f, s * 0.47f, s * 0.72f, s * 0.50f, s * 0.65f)
                    cubicTo(s * 0.53f, s * 0.72f, s * 0.59f, s * 0.71f, s * 0.60f, s * 0.60f)
                }
                val rightU = Path().apply {
                    moveTo(s * 0.62f, s * 0.39f)
                    cubicTo(s * 0.62f, s * 0.55f, s * 0.76f, s * 0.55f, s * 0.76f, s * 0.39f)
                }

                val haloStroke = Stroke(width = haloPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val faceStroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)

                listOf(leftU, midW, rightU).forEach { p ->
                    drawPath(path = p, color = Color(0x8CF6FFF0), style = haloStroke)
                }
                listOf(leftU, midW, rightU).forEach { p ->
                    drawPath(path = p, color = faceColor, style = faceStroke)
                }
            }
        }
    }
}
