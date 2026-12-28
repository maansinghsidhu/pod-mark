package com.northfield.podmark.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.podmark.R
import com.northfield.podmark.domain.CueCategory
import com.northfield.podmark.domain.CueMarker
import com.northfield.podmark.domain.TimecodeEngine
import com.northfield.podmark.ui.PodMarkUiState
import com.northfield.podmark.ui.components.StreamDeckCueMatrix
import com.northfield.podmark.ui.components.TimelineCueStripCanvas
import com.northfield.podmark.ui.components.cueColor
import com.northfield.podmark.ui.theme.TimecodeChipStyle

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun CueDeckScreen(
    uiState: PodMarkUiState,
    onToggleRec: () -> Unit,
    onResetClock: () -> Unit,
    onCueDraftChange: (String) -> Unit,
    onStampCue: (CueCategory) -> Unit,
    onUpdateCue: (CueMarker) -> Unit,
    onDeleteCue: (CueMarker) -> Unit,
    onUndoDelete: () -> Unit,
    onCopyYouTube: () -> Unit,
    onShareMarkdown: () -> Unit,
    onOpenExportSheet: () -> Unit,
    onCloseExportSheet: () -> Unit,
    onTriggerProExport: (String) -> Unit,
    onAiPolishChapters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingCue by remember { mutableStateOf<CueMarker?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_cue_deck"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SessionTransportRow(
                isRecordingActive = uiState.isRecordingActive,
                elapsedMs = uiState.elapsedMs,
                onToggleRec = onToggleRec,
                onResetClock = onResetClock,
            )
        }

        item {
            TimelineCueStripCanvas(
                markers = uiState.cuesForActiveEpisode,
                elapsedMs = uiState.elapsedMs,
                isRecordingActive = uiState.isRecordingActive,
            )
        }

        item {
            OutlinedTextField(
                value = uiState.cueLabelDraft,
                onValueChange = onCueDraftChange,
                singleLine = true,
                label = { Text(stringResource(R.string.cue_label_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_cue_label"),
            )
        }

        item {
            Text(
                text = stringResource(R.string.cue_matrix_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            StreamDeckCueMatrix(onStampCue = onStampCue)
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onCopyYouTube,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_copy_youtube"),
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cue_copy_youtube))
                }
                OutlinedButton(
                    onClick = onShareMarkdown,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_share_markdown"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cue_share_markdown))
                }
                OutlinedButton(
                    onClick = onOpenExportSheet,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_pro_exports"),
                ) {
                    Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cue_export_sheet_btn))
                }
                OutlinedButton(
                    onClick = onAiPolishChapters,
                    enabled = !uiState.isAiBusy,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_ai_polish_chapters"),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cue_ai_polish_btn))
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.cue_timeline_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.lastRemovedCue != null) {
                        TextButton(
                            onClick = onUndoDelete,
                            modifier = Modifier.testTag("btn_undo_cue"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.cue_undo))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = stringResource(R.string.cue_count_badge, uiState.cuesForActiveEpisode.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("badge_cue_count"),
                        )
                    }
                }
            }
        }

        if (uiState.cuesForActiveEpisode.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_cue_timeline"),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.cue_empty_title),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = stringResource(R.string.cue_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(uiState.cuesForActiveEpisode, key = { it.id }) { cue ->
                CueTimelineItemCard(
                    cue = cue,
                    totalDurationMs = uiState.activeEpisode?.durationMs ?: 0L,
                    onEdit = { editingCue = cue },
                    onDelete = { onDeleteCue(cue) },
                )
            }
        }
    }

    editingCue?.let { cue ->
        EditCueDialog(
            cue = cue,
            onDismiss = { editingCue = null },
            onSave = { updated ->
                onUpdateCue(updated)
                editingCue = null
            },
        )
    }

    if (uiState.showExportSheet) {
        ModalBottomSheet(onDismissRequest = onCloseExportSheet) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .semantics { testTagsAsResourceId = true }
                    .testTag("sheet_pro_exports"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.export_sheet_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                ExportOptionRow(
                    title = stringResource(R.string.export_pod2_title),
                    desc = stringResource(R.string.export_pod2_desc),
                    tag = "btn_export_json",
                    onClick = { onTriggerProExport("json") },
                )
                ExportOptionRow(
                    title = stringResource(R.string.export_davinci_title),
                    desc = stringResource(R.string.export_davinci_desc),
                    tag = "btn_export_csv",
                    onClick = { onTriggerProExport("csv") },
                )
                ExportOptionRow(
                    title = stringResource(R.string.export_pdf_title),
                    desc = stringResource(R.string.export_pdf_desc),
                    tag = "btn_export_pdf",
                    onClick = { onTriggerProExport("pdf") },
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SessionTransportRow(
    isRecordingActive: Boolean,
    elapsedMs: Long,
    onToggleRec: () -> Unit,
    onResetClock: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = onToggleRec,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRecordingActive) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                },
            ),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_toggle_recording"),
        ) {
            Icon(
                imageVector = if (isRecordingActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = when {
                    isRecordingActive -> stringResource(R.string.action_pause)
                    elapsedMs > 0L -> stringResource(R.string.action_resume)
                    else -> stringResource(R.string.action_start_rec)
                },
            )
        }
        OutlinedButton(
            onClick = onResetClock,
            enabled = elapsedMs > 0L || isRecordingActive,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_reset_clock"),
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_reset_clock))
        }
    }
}

@Composable
private fun CueTimelineItemCard(
    cue: CueMarker,
    totalDurationMs: Long,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val catColor = cueColor(cue.category)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("cue_row_${cue.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(catColor, CircleShape),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = TimecodeEngine.formatYouTubeTimestamp(cue.elapsedMs, totalDurationMs),
                style = TimecodeChipStyle,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cue.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = cue.category.shortCode + if (cue.note.isNotBlank()) " • ${cue.note}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_delete_cue_${cue.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun EditCueDialog(
    cue: CueMarker,
    onDismiss: () -> Unit,
    onSave: (CueMarker) -> Unit,
) {
    var label by remember(cue.id) { mutableStateOf(cue.label) }
    var note by remember(cue.id) { mutableStateOf(cue.note) }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.cue_edit_dialog_title)) },
        text = {
            Column(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it.take(80) },
                    label = { Text(stringResource(R.string.cue_label_field)) },
                    singleLine = true,
                    modifier = Modifier.testTag("dialog_input_cue_label"),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(160) },
                    label = { Text(stringResource(R.string.cue_note_field)) },
                    modifier = Modifier.testTag("dialog_input_cue_note"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(cue.copy(label = label.trim().ifBlank { cue.label }, note = note.trim())) },
                modifier = Modifier.testTag("dialog_btn_save_cue"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun ExportOptionRow(
    title: String,
    desc: String,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

fun launchIntentSafely(
    context: android.content.Context,
    intent: Intent?,
) {
    if (intent != null) {
        runCatching { context.startActivity(intent) }
    }
}
