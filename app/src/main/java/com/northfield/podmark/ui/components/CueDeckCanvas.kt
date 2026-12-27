package com.northfield.podmark.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.podmark.R
import com.northfield.podmark.domain.CueCategory
import com.northfield.podmark.domain.CueMarker
import com.northfield.podmark.ui.theme.AmberCautionLight
import com.northfield.podmark.ui.theme.BroadcastEmeraldLight
import com.northfield.podmark.ui.theme.CueIndigoBright
import com.northfield.podmark.ui.theme.TallyRedBright
import kotlinx.coroutines.delay

@Composable
fun TimelineCueStripCanvas(
    markers: List<CueMarker>,
    elapsedMs: Long,
    isRecordingActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val trackBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val playheadColor = TallyRedBright
    val desc = stringResource(R.string.cue_timeline_title)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(trackBg)
            .semantics { contentDescription = desc }
            .testTag("canvas_cue_timeline"),
    ) {
        val w = size.width
        val h = size.height
        val midY = h * 0.5f

        // Console ruler ticks
        val tickCount = 24
        for (i in 0..tickCount) {
            val x = (i.toFloat() / tickCount.toFloat()) * w
            val tickHeight = if (i % 4 == 0) 14f else 7f
            drawLine(
                color = gridColor,
                start = Offset(x, h - tickHeight),
                end = Offset(x, h),
                strokeWidth = 2f,
            )
        }

        // Baseline waveform trace
        drawLine(
            color = gridColor.copy(alpha = 0.7f),
            start = Offset(12f, midY),
            end = Offset(w - 12f, midY),
            strokeWidth = 3f,
            cap = StrokeCap.Round,
        )

        val maxTimeMs = maxOf(elapsedMs, markers.maxOfOrNull { it.elapsedMs } ?: 0L, 60_000L)
        markers.forEach { cue ->
            val x = ((cue.elapsedMs.toFloat() / maxTimeMs.toFloat()).coerceIn(0.03f, 0.96f)) * w
            val color = cueColor(cue.category)
            drawLine(
                color = color,
                start = Offset(x, 10f),
                end = Offset(x, h - 14f),
                strokeWidth = 5f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = color,
                radius = 6f,
                center = Offset(x, 12f),
            )
        }

        // Live playhead needle
        val playX = ((elapsedMs.toFloat() / maxTimeMs.toFloat()).coerceIn(0.02f, 0.98f)) * w
        drawLine(
            color = if (isRecordingActive) playheadColor else CueIndigoBright,
            start = Offset(playX, 4f),
            end = Offset(playX, h - 4f),
            strokeWidth = 4f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun StreamDeckCueMatrix(
    onStampCue: (CueCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = listOf(
        listOf(
            PadSpec(CueCategory.CHAPTER, R.string.cue_cat_chapter, Icons.Rounded.BookmarkAdd, TallyRedBright),
            PadSpec(CueCategory.RETAKE, R.string.cue_cat_retake, Icons.Rounded.Replay, AmberCautionLight),
            PadSpec(CueCategory.BROLL, R.string.cue_cat_broll, Icons.Rounded.Movie, CueIndigoBright),
        ),
        listOf(
            PadSpec(CueCategory.SPONSOR, R.string.cue_cat_sponsor, Icons.Rounded.Paid, BroadcastEmeraldLight),
            PadSpec(CueCategory.HOOK, R.string.cue_cat_hook, Icons.Rounded.Star, CueIndigoBright),
            PadSpec(CueCategory.CUT, R.string.cue_cat_cut, Icons.Rounded.ContentCut, TallyRedBright),
        ),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { spec ->
                    StreamDeckPadButton(
                        spec = spec,
                        onClick = { onStampCue(spec.category) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StreamDeckPadButton(
    spec: PadSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 600f),
        label = "padScale",
    )
    LaunchedEffect(pressed) {
        if (pressed) {
            delay(130L)
            pressed = false
        }
    }

    val labelText = stringResource(spec.labelRes)
    Surface(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = spec.ledColor.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
            )
            .clickable {
                pressed = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .testTag("pad_cue_${spec.category.name.lowercase()}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = labelText,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(spec.ledColor, CircleShape),
                )
            }
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

fun cueColor(category: CueCategory): Color = when (category) {
    CueCategory.CHAPTER -> TallyRedBright
    CueCategory.RETAKE -> AmberCautionLight
    CueCategory.BROLL -> CueIndigoBright
    CueCategory.SPONSOR -> BroadcastEmeraldLight
    CueCategory.HOOK -> Color(0xFF8B5CF6)
    CueCategory.CUT -> Color(0xFF64748B)
}

private data class PadSpec(
    val category: CueCategory,
    val labelRes: Int,
    val icon: ImageVector,
    val ledColor: Color,
)
