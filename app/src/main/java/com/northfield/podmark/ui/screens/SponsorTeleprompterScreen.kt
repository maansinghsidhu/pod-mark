package com.northfield.podmark.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.podmark.R
import com.northfield.podmark.domain.PaceStatus
import com.northfield.podmark.domain.SponsorScript
import com.northfield.podmark.ui.PodMarkUiState
import com.northfield.podmark.ui.theme.AmberCautionLight
import com.northfield.podmark.ui.theme.BroadcastEmeraldLight
import com.northfield.podmark.ui.theme.CueIndigoBright
import com.northfield.podmark.ui.theme.TallyRedBright
import com.northfield.podmark.ui.theme.TimecodeHeroStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SponsorTeleprompterScreen(
    uiState: PodMarkUiState,
    onUpdateDraft: (
        sponsorName: String?,
        title: String?,
        body: String?,
        targetSeconds: Int?,
        targetWpm: Int?,
    ) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSaveToVault: (Boolean) -> Unit,
    onSelectSavedScript: (SponsorScript) -> Unit,
    modifier: Modifier = Modifier,
) {
    val metrics = uiState.sponsorMetrics
    val paceColor = when (metrics.status) {
        PaceStatus.ON_PACE, PaceStatus.READY -> BroadcastEmeraldLight
        PaceStatus.RUSHING -> CueIndigoBright
        PaceStatus.FALLING_BEHIND -> AmberCautionLight
        PaceStatus.OVER_TIME -> TallyRedBright
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_sponsor"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.sponsor_header),
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.sponsor_countdown_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = String.format(Locale.US, "%.1fs", metrics.remainingSeconds),
                                style = TimecodeHeroStyle,
                                color = paceColor,
                                modifier = Modifier.testTag("sponsor_countdown_value"),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = paceColor.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = when (metrics.status) {
                                    PaceStatus.READY -> stringResource(R.string.sponsor_pace_ready)
                                    PaceStatus.ON_PACE -> stringResource(R.string.sponsor_pace_on)
                                    PaceStatus.RUSHING -> stringResource(R.string.sponsor_pace_rushing)
                                    PaceStatus.FALLING_BEHIND -> stringResource(R.string.sponsor_pace_behind)
                                    PaceStatus.OVER_TIME -> stringResource(R.string.sponsor_pace_over)
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = paceColor,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("sponsor_pace_badge"),
                            )
                        }
                    }

                    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .testTag("canvas_sponsor_pace_bar"),
                    ) {
                        drawRoundRect(
                            color = trackColor,
                            cornerRadius = CornerRadius(14f, 14f),
                        )
                        val fillW = (size.width * metrics.progressFraction.coerceIn(0f, 1f))
                        if (fillW > 0f) {
                            drawRoundRect(
                                color = paceColor,
                                topLeft = Offset.Zero,
                                size = Size(fillW, size.height),
                                cornerRadius = CornerRadius(14f, 14f),
                            )
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.sponsor_word_stats,
                            metrics.wordCount,
                            metrics.estimatedSecondsAtTargetWpm,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("sponsor_word_stats"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onToggleTimer,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_sponsor_start_pause"),
                        ) {
                            Icon(
                                imageVector = if (uiState.sponsorTimerRunning) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (uiState.sponsorTimerRunning) {
                                    stringResource(R.string.action_pause)
                                } else {
                                    stringResource(R.string.action_start_rec)
                                },
                            )
                        }
                        OutlinedButton(
                            onClick = onResetTimer,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_sponsor_reset"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_reset_clock))
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.sponsor_target_slot),
                    style = MaterialTheme.typography.titleSmall,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(30, 45, 60, 90).forEach { secs ->
                        FilterChip(
                            selected = uiState.sponsorTargetSeconds == secs,
                            onClick = { onUpdateDraft(null, null, null, secs, null) },
                            label = { Text("${secs}s") },
                            modifier = Modifier.testTag("chip_slot_${secs}s"),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.sponsor_target_wpm, uiState.sponsorTargetWpm),
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = uiState.sponsorTargetWpm.toFloat(),
                    onValueChange = { onUpdateDraft(null, null, null, null, it.toInt()) },
                    valueRange = 110f..190f,
                    modifier = Modifier.testTag("slider_sponsor_wpm"),
                )
            }
        }

        item {
            OutlinedTextField(
                value = uiState.sponsorNameDraft,
                onValueChange = { onUpdateDraft(it.take(60), null, null, null, null) },
                label = { Text(stringResource(R.string.sponsor_name_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_sponsor_name"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = uiState.sponsorBodyDraft,
                onValueChange = { onUpdateDraft(null, null, it.take(2000), null, null) },
                label = { Text(stringResource(R.string.sponsor_script_label)) },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_sponsor_body"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onSaveToVault(true) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_sponsor_log_air"),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.sponsor_log_air))
                }
                OutlinedButton(
                    onClick = { onSaveToVault(false) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_sponsor_save_vault"),
                ) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.sponsor_save_script))
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.sponsor_vault_title),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        items(uiState.sponsorScripts, key = { it.id }) { script ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSavedScript(script) }
                    .testTag("sponsor_script_${script.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${script.sponsorName} — ${script.title}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "${script.targetSeconds}s @ ${script.targetWpm} WPM",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (script.isCompleted && script.actualSeconds != null) {
                        Text(
                            text = "${script.actualSeconds}s",
                            style = MaterialTheme.typography.labelLarge,
                            color = BroadcastEmeraldLight,
                        )
                    }
                }
            }
        }
    }
}
