package org.example.truescore.ui.streak.gauge_chart

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import org.example.truescore.ui.theme.Spacing
import org.example.truescore.ui.theme.SpecificSpacing
import kotlin.math.min

private const val animationDuration = 800

/**
 * A semicircular gauge chart that visually represents a percentage value with a needle and gradient arc.
 *
 * The gauge animates the needle from 0 to the given percentage value if [animated] is true.
 * The chart displays a gradient arc and a needle pointing to the current value, along with the percentage text below.
 *
 * @param modifier Modifier to be applied to the GaugeChart layout.
 * @param percentValue The percentage value to display on the gauge (must be between 0 and 100).
 * @param primaryColor The primary color used for the needle and text.
 * @param animated Whether to animate the needle movement from 0 to the target value. Default is true.
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
internal fun GaugeChart(
    modifier: Modifier = Modifier,
    percentValue: Int,
    primaryColor: Color,
    animated: Boolean = true
) {

    assert(percentValue in 0..100)


    val progress = remember { Animatable(initialValue = 0f) }
    LaunchedEffect(percentValue) {
        progress.animateTo(
            targetValue = percentValue.toFloat(),
            animationSpec = tween(if (animated) animationDuration else 0)
        )
    }

    val density = LocalDensity.current
    val needleBaseSize = with(density) { SpecificSpacing.ultraSmall.toPx() }
    val strokeWidth = with(density) { SpecificSpacing.extraSmallPlus.toPx() }
    val textFontSize = with(density) { Spacing.medium.toPx() }
    val fontPadding = with(density) { 5.dp.toPx() }

    val gaugeDegrees = 180
    val startAngle = 180f

    val needlePaint = remember { Paint().apply { color = primaryColor } }
    val textPaint = remember {
        android.graphics.Paint().apply {
            color = primaryColor.toArgb()
            textSize = textFontSize
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    // brush with color stops, where each color can have custom proportion
    val brush = Brush.horizontalGradient(
        0.1f to MaterialTheme.colorScheme.secondary,
        0.2f to Color.Blue,
        0.5f to MaterialTheme.colorScheme.primary,
    )

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {

        val canvasSize = min(constraints.maxWidth, constraints.maxHeight)
        val size = Size(canvasSize.toFloat(), canvasSize.toFloat())
        val canvasSizeDp = with(density) { canvasSize.toDp() }
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)
        val textY = center.y + textFontSize + fontPadding

        Canvas(
            modifier = Modifier.size(canvasSizeDp),
            onDraw = {


                drawArc(
                    brush = brush,
                    startAngle = startAngle,
                    sweepAngle = gaugeDegrees.toFloat(),
                    useCenter = false,
                    size = size,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                drawIntoCanvas { canvas ->

                    canvas.save()

                    // rotate canvas based on progress, to move the needle
                    canvas.rotate(
                        degrees = progress.value.percentToAngle(max = gaugeDegrees),
                        pivotX = center.x,
                        pivotY = center.y
                    )

                    //draw Needle shape
                    canvas.drawPath(
                        Path().apply {
                            moveTo(center.x, center.x)
                            lineTo(center.x, center.y + needleBaseSize)
                            lineTo(w / 6, center.y)
                            lineTo(center.x, center.y - 5)
                            close()
                        },
                        needlePaint
                    )

                    canvas.restore()


                    // draw percentage text
                    canvas.nativeCanvas.drawText(
                        percentValue.toString(),
                        center.x,
                        textY,
                        textPaint
                    )

                }
            }
        )
    }

}

/**
 * Converts a percentage [Float] value (0-100) into an angle value relative to the maximum gauge sweep.
 *
 * @param max The maximum angle in degrees for the gauge sweep.
 * @return The corresponding angle in degrees for the percentage.
 */
private fun Float.percentToAngle(max: Int): Float {
    return (this * max / 100)
}