package com.kangyewon.keyconverter.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import com.kangyewon.keyconverter.model.KeyTransposer
import com.kangyewon.keyconverter.model.NotationMode
import com.kangyewon.keyconverter.ui.theme.BgDark
import com.kangyewon.keyconverter.ui.theme.SourceBlue
import com.kangyewon.keyconverter.ui.theme.TargetCyan
import com.kangyewon.keyconverter.ui.theme.TextPrimary
import com.kangyewon.keyconverter.ui.theme.TextSecondary
import com.kangyewon.keyconverter.ui.theme.WheelDivider
import com.kangyewon.keyconverter.ui.theme.WheelInnerFill
import com.kangyewon.keyconverter.ui.theme.WheelInnerHighlight
import com.kangyewon.keyconverter.ui.theme.WheelOuterFill
import com.kangyewon.keyconverter.ui.theme.WheelRingBorder
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val OUTER_RADIUS_RATIO = 0.96f
private const val INNER_RADIUS_RATIO = 0.62f
private const val HUB_RADIUS_RATIO = 0.22f

@Composable
fun KeyWheel(
    sourceIndex: Int,
    targetIndex: Int,
    innerRotationDegrees: Float,
    notationMode: NotationMode,
    onOuterKeySelected: (Int) -> Unit,
    onInnerWheelRotateBy: (Float) -> Unit,
    onInnerWheelDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outerTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    val innerTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    val currentOnOuterKeySelected by rememberUpdatedState(onOuterKeySelected)
    val currentOnInnerWheelRotateBy by rememberUpdatedState(onInnerWheelRotateBy)
    val currentOnInnerWheelDragEnd by rememberUpdatedState(onInnerWheelDragEnd)

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val cx = size.width / 2f
                val cy = size.height / 2f
                val maxRadius = minOf(size.width, size.height) / 2f
                val outerRadius = maxRadius * OUTER_RADIUS_RATIO
                val innerRadius = maxRadius * INNER_RADIUS_RATIO

                val downDx = down.position.x - cx
                val downDy = down.position.y - cy
                val downDist = hypot(downDx, downDy)

                if (downDist in innerRadius..outerRadius) {
                    val up = waitForUpOrCancellation()
                    if (up != null) {
                        val upDx = up.position.x - cx
                        val upDy = up.position.y - cy
                        val upDist = hypot(upDx, upDy)
                        if (upDist in innerRadius..outerRadius) {
                            currentOnOuterKeySelected(KeyTransposer.noteIndexFromTouch(upDx, upDy))
                        }
                    }
                } else if (downDist < innerRadius) {
                    down.consume()
                    var lastAngle = Math.toDegrees(
                        atan2(downDy.toDouble(), downDx.toDouble())
                    ).toFloat()
                    var moved = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            if (moved) {
                                currentOnInnerWheelDragEnd()
                            }
                            break
                        }

                        val dx = change.position.x - cx
                        val dy = change.position.y - cy
                        if (hypot(dx, dy) > 8f) {
                            val currentAngle = Math.toDegrees(
                                atan2(dy.toDouble(), dx.toDouble())
                            ).toFloat()
                            val delta = KeyTransposer.normalizeAngleDelta(currentAngle - lastAngle)
                            if (delta != 0f) {
                                moved = true
                                currentOnInnerWheelRotateBy(delta)
                            }
                            lastAngle = currentAngle
                        }
                        change.consume()
                    }
                }
            }
        }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val center = Offset(cx, cy)
        val maxRadius = minOf(size.width, size.height) / 2f

        val outerRadius = maxRadius * OUTER_RADIUS_RATIO
        val innerRadius = maxRadius * INNER_RADIUS_RATIO
        val hubRadius = maxRadius * HUB_RADIUS_RATIO

        val outerLabelRadius = (outerRadius + innerRadius) / 2f
        val innerLabelRadius = (innerRadius + hubRadius) / 2f

        val outerTopLeft = Offset(cx - outerRadius, cy - outerRadius)
        val outerArcSize = Size(outerRadius * 2f, outerRadius * 2f)

        val innerTopLeft = Offset(cx - innerRadius, cy - innerRadius)
        val innerArcSize = Size(innerRadius * 2f, innerRadius * 2f)

        val strokeThin = (maxRadius * 0.008f).coerceAtLeast(1.5f)
        val strokeRing = (maxRadius * 0.014f).coerceAtLeast(2.5f)

        // 1. Outer Wheel (fixed, never rotates)
        for (i in 0 until KeyTransposer.NOTE_COUNT) {
            val startAngle = KeyTransposer.sectorStartDegrees(i, 0f)
            val sectorColor = when {
                i == sourceIndex && i == targetIndex -> SourceBlue
                i == sourceIndex -> SourceBlue
                i == targetIndex -> TargetCyan
                else -> WheelOuterFill
            }

            drawArc(
                color = sectorColor,
                startAngle = startAngle,
                sweepAngle = KeyTransposer.SECTOR_DEGREES,
                useCenter = true,
                topLeft = outerTopLeft,
                size = outerArcSize
            )
        }

        // Outer wheel radial dividers
        for (i in 0 until KeyTransposer.NOTE_COUNT) {
            val angleRad = Math.toRadians(KeyTransposer.sectorStartDegrees(i, 0f).toDouble())
            val start = Offset(
                cx + (innerRadius * cos(angleRad)).toFloat(),
                cy + (innerRadius * sin(angleRad)).toFloat()
            )
            val end = Offset(
                cx + (outerRadius * cos(angleRad)).toFloat(),
                cy + (outerRadius * sin(angleRad)).toFloat()
            )
            drawLine(
                color = WheelDivider,
                start = start,
                end = end,
                strokeWidth = strokeThin
            )
        }

        // Outer wheel border
        drawCircle(
            color = WheelRingBorder,
            radius = outerRadius,
            center = center,
            style = Stroke(width = strokeRing)
        )

        // Outer wheel labels (always upright)
        outerTextPaint.textSize = (maxRadius * 0.115f).coerceAtLeast(24f)
        val outerMetrics = outerTextPaint.fontMetrics
        val outerBaselineOffset = (outerMetrics.ascent + outerMetrics.descent) / 2f

        for (i in 0 until KeyTransposer.NOTE_COUNT) {
            val centerRad = Math.toRadians(KeyTransposer.sectorCenterDegrees(i, 0f))
            val labelX = cx + (outerLabelRadius * cos(centerRad)).toFloat()
            val labelY = cy + (outerLabelRadius * sin(centerRad)).toFloat()

            val isSelected = (i == sourceIndex || i == targetIndex)
            outerTextPaint.color = if (isSelected) Color.White.toArgb() else TextPrimary.toArgb()

            drawContext.canvas.nativeCanvas.drawText(
                KeyTransposer.labelFor(i, notationMode),
                labelX,
                labelY - outerBaselineOffset,
                outerTextPaint
            )
        }

        // 2. Inner Wheel (rotates instantly by innerRotationDegrees, labels stay strictly upright)
        drawCircle(
            color = WheelInnerFill,
            radius = innerRadius,
            center = center
        )

        for (i in 0 until KeyTransposer.NOTE_COUNT) {
            val startAngle = KeyTransposer.sectorStartDegrees(i, innerRotationDegrees)
            val sectorColor = if (i == sourceIndex) WheelInnerHighlight else WheelInnerFill

            drawArc(
                color = sectorColor,
                startAngle = startAngle,
                sweepAngle = KeyTransposer.SECTOR_DEGREES,
                useCenter = true,
                topLeft = innerTopLeft,
                size = innerArcSize
            )
        }

        // Inner wheel radial dividers (rotated by innerRotationDegrees)
        for (i in 0 until KeyTransposer.NOTE_COUNT) {
            val angleRad = Math.toRadians(
                KeyTransposer.sectorStartDegrees(i, innerRotationDegrees).toDouble()
            )
            val start = Offset(
                cx + (hubRadius * cos(angleRad)).toFloat(),
                cy + (hubRadius * sin(angleRad)).toFloat()
            )
            val end = Offset(
                cx + (innerRadius * cos(angleRad)).toFloat(),
                cy + (innerRadius * sin(angleRad)).toFloat()
            )
            drawLine(
                color = WheelDivider,
                start = start,
                end = end,
                strokeWidth = strokeThin
            )
        }

        // Ring border separating outer and inner wheels
        drawCircle(
            color = WheelRingBorder,
            radius = innerRadius,
            center = center,
            style = Stroke(width = strokeRing)
        )

        // Center hub
        drawCircle(
            color = BgDark,
            radius = hubRadius,
            center = center
        )
        drawCircle(
            color = WheelDivider,
            radius = hubRadius,
            center = center,
            style = Stroke(width = strokeThin)
        )

        // Inner wheel labels: positioned by rotated sector angle, drawn with 0 deg rotation (upright)
        innerTextPaint.textSize = (maxRadius * 0.092f).coerceAtLeast(20f)
        val innerMetrics = innerTextPaint.fontMetrics
        val innerBaselineOffset = (innerMetrics.ascent + innerMetrics.descent) / 2f

        for (i in 0 until KeyTransposer.NOTE_COUNT) {
            val centerRad = Math.toRadians(
                KeyTransposer.sectorCenterDegrees(i, innerRotationDegrees)
            )
            val labelX = cx + (innerLabelRadius * cos(centerRad)).toFloat()
            val labelY = cy + (innerLabelRadius * sin(centerRad)).toFloat()

            innerTextPaint.color = if (i == sourceIndex) {
                TextPrimary.toArgb()
            } else {
                TextSecondary.toArgb()
            }

            drawContext.canvas.nativeCanvas.drawText(
                KeyTransposer.labelFor(i, notationMode),
                labelX,
                labelY - innerBaselineOffset,
                innerTextPaint
            )
        }
    }
}
