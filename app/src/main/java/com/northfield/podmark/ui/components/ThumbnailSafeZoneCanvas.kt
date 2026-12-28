package com.northfield.podmark.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.podmark.R
import com.northfield.podmark.domain.SafeZoneAnalysis
import com.northfield.podmark.ui.theme.CueIndigoBright
import com.northfield.podmark.ui.theme.JetBrainsMonoFamily
import com.northfield.podmark.ui.theme.TallyRedBright

@Composable
fun ThumbnailSafeZoneCanvas(
    durationBadgeText: String,
    scrubFraction: Float,
    showTvOverscan: Boolean,
    safeZone: SafeZoneAnalysis,
    onScrubChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val desc = stringResource(R.string.thumb_header)
    val frameBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(186.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(frameBg)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = dragAmount / size.width.toFloat().coerceAtLeast(1f)
                    onScrubChange((scrubFraction + delta).coerceIn(0f, 1f))
                }
            }
            .testTag("canvas_thumbnail_safe_zone"),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(186.dp)
                .semantics { contentDescription = desc },
        ) {
            val w = size.width
            val h = size.height

            // Simulated 16:9 studio thumbnail graphic bands
            drawRoundRect(
                color = Color(0xFF181B22),
                topLeft = Offset(8f, 8f),
                size = Size(w - 16f, h - 16f),
                cornerRadius = CornerRadius(18f, 18f),
            )

            // Focal subject ellipse (left third rule)
            drawCircle(
                color = CueIndigoBright.copy(alpha = 0.25f),
                radius = h * 0.30f,
                center = Offset(w * 0.26f, h * 0.48f),
            )
            drawCircle(
                color = CueIndigoBright,
                radius = 12f,
                center = Offset(w * 0.26f, h * 0.48f),
            )

            // Simulated headline block (center-right)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.14f),
                topLeft = Offset(w * 0.44f, h * 0.24f),
                size = Size(w * 0.44f, h * 0.24f),
                cornerRadius = CornerRadius(12f, 12f),
            )

            // 4:3 Mobile feed safe crop dashed guides
            val cropInsetX = w * 0.11f
            drawRect(
                color = outlineColor.copy(alpha = 0.55f),
                topLeft = Offset(cropInsetX, 12f),
                size = Size(w - (cropInsetX * 2f), h - 24f),
                style = Stroke(
                    width = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                ),
            )

            // TV 5% Overscan guard
            if (showTvOverscan) {
                val tvMarginX = w * 0.05f
                val tvMarginY = h * 0.05f
                drawRect(
                    color = TallyRedBright.copy(alpha = 0.7f),
                    topLeft = Offset(tvMarginX, tvMarginY),
                    size = Size(w - (tvMarginX * 2f), h - (tvMarginY * 2f)),
                    style = Stroke(width = 2.5f),
                )
            }

            // Bottom-right YouTube timestamp pill collision box
            val measured = textMeasurer.measure(
                text = durationBadgeText,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color.White,
                ),
            )
            val badgeHPad = 10.dp.toPx()
            val badgeVPad = 5.dp.toPx()
            val badgeW = maxOf(w * safeZone.badgeWidthFraction, measured.size.width + badgeHPad * 2f)
            val badgeH = measured.size.height + badgeVPad * 2f
            val badgeX = (w * safeZone.badgeStartX).coerceIn(12f, (w - badgeW - 14f).coerceAtLeast(12f))
            val badgeY = (h * safeZone.badgeStartY - badgeH * 0.3f)
                .coerceIn(12f, (h - badgeH - 22f).coerceAtLeast(12f))
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.88f),
                topLeft = Offset(badgeX, badgeY),
                size = Size(badgeW, badgeH),
                cornerRadius = CornerRadius(10f, 10f),
            )
            if (safeZone.badgeOverlapRisk) {
                drawRoundRect(
                    color = TallyRedBright,
                    topLeft = Offset(badgeX - 4f, badgeY - 4f),
                    size = Size(badgeW + 8f, badgeH + 8f),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = Stroke(width = 3f),
                )
            }

            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = badgeX + ((badgeW - measured.size.width) / 2f).coerceAtLeast(4f),
                    y = badgeY + ((badgeH - measured.size.height) / 2f).coerceAtLeast(2f),
                ),
            )

            // Bottom interactive scrub bar
            val trackY = h - 10f
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(24f, trackY),
                end = Offset(w - 24f, trackY),
                strokeWidth = 4f,
            )
            val thumbX = 24f + ((w - 48f) * scrubFraction.coerceIn(0f, 1f))
            drawCircle(
                color = TallyRedBright,
                radius = 9f,
                center = Offset(thumbX, trackY),
            )
        }
    }
}
