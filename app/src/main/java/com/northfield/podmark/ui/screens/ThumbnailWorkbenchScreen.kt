package com.northfield.podmark.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.podmark.R
import com.northfield.podmark.domain.ThumbnailExperiment
import com.northfield.podmark.domain.ThumbnailSafeZoneEngine
import com.northfield.podmark.domain.TimecodeEngine
import com.northfield.podmark.ui.PodMarkUiState
import com.northfield.podmark.ui.components.ThumbnailSafeZoneCanvas
import com.northfield.podmark.ui.theme.AmberCautionDark
import com.northfield.podmark.ui.theme.AmberCautionLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThumbnailWorkbenchScreen(
    uiState: PodMarkUiState,
    onUpdateExperiment: ((ThumbnailExperiment) -> ThumbnailExperiment) -> Unit,
    onRunAiCritique: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cautionColor = if (isDark) AmberCautionDark else AmberCautionLight
    val exp = uiState.thumbnailExperiment
    val analysisA = ThumbnailSafeZoneEngine.analyzeTitle(exp.titleA)
    val analysisB = ThumbnailSafeZoneEngine.analyzeTitle(exp.titleB)
    val safeZone = ThumbnailSafeZoneEngine.evaluateSafeZones(
        badgeText = exp.durationBadgeText,
        scrubFraction = exp.badgeScrubFraction,
        showTvOverscan = exp.showTvOverscan,
    )

    val pickImageA = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onUpdateExperiment { it.copy(imageUriA = uri.toString()) }
        }
    }
    val pickImageB = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onUpdateExperiment { it.copy(imageUriB = uri.toString()) }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_thumb_ab"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.thumb_header),
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        item {
            ThumbnailSafeZoneCanvas(
                durationBadgeText = exp.durationBadgeText,
                scrubFraction = exp.badgeScrubFraction,
                showTvOverscan = exp.showTvOverscan,
                safeZone = safeZone,
                onScrubChange = { next ->
                    val nextBadge = TimecodeEngine.formatDurationBadgeFromFraction(next)
                    onUpdateExperiment {
                        it.copy(badgeScrubFraction = next, durationBadgeText = nextBadge)
                    }
                },
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.thumb_scrub_label, exp.durationBadgeText),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.testTag("thumb_badge_label"),
                    )
                    Text(
                        text = if (safeZone.badgeOverlapRisk) {
                            stringResource(R.string.thumb_badge_risk, exp.durationBadgeText)
                        } else {
                            stringResource(R.string.thumb_badge_safe)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (safeZone.badgeOverlapRisk) {
                            cautionColor
                        } else {
                            MaterialTheme.colorScheme.tertiary
                        },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.thumb_tv_overscan_toggle),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = exp.showTvOverscan,
                            onCheckedChange = { checked ->
                                onUpdateExperiment { it.copy(showTvOverscan = checked) }
                            },
                            modifier = Modifier.testTag("switch_tv_overscan"),
                        )
                    }
                }
            }
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        pickImageA.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_pick_thumb_a"),
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.thumb_pick_a))
                }
                OutlinedButton(
                    onClick = {
                        pickImageB.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_pick_thumb_b"),
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.thumb_pick_b))
                }
            }
        }

        item {
            TitleVariantCard(
                label = stringResource(R.string.thumb_title_a_label),
                value = exp.titleA,
                fieldTag = "input_title_a",
                analysis = analysisA,
                cautionColor = cautionColor,
                onValueChange = { txt -> onUpdateExperiment { it.copy(titleA = txt.take(100)) } },
            )
        }

        item {
            TitleVariantCard(
                label = stringResource(R.string.thumb_title_b_label),
                value = exp.titleB,
                fieldTag = "input_title_b",
                analysis = analysisB,
                cautionColor = cautionColor,
                onValueChange = { txt -> onUpdateExperiment { it.copy(titleB = txt.take(100)) } },
            )
        }

        if (exp.aiCritiqueSummary.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_ai_critique_result"),
                ) {
                    Text(
                        text = exp.aiCritiqueSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }

        item {
            Button(
                onClick = onRunAiCritique,
                enabled = !uiState.isAiBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_ai_thumb_critique"),
            ) {
                if (uiState.isAiBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.thumb_ai_running))
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.thumb_ai_critique_btn))
                }
            }
        }
    }
}

@Composable
private fun TitleVariantCard(
    label: String,
    value: String,
    fieldTag: String,
    analysis: com.northfield.podmark.domain.TitleAnalysis,
    cautionColor: androidx.compose.ui.graphics.Color,
    onValueChange: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(label) },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(fieldTag),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.thumb_mobile_limit, analysis.charCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (analysis.exceedsMobileLimit) {
                        cautionColor
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    },
                )
                Text(
                    text = stringResource(R.string.thumb_desktop_limit, analysis.charCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = if (analysis.exceedsMobileLimit) {
                    stringResource(R.string.thumb_mobile_trunc_warn) + ": ${analysis.mobilePreviewText}"
                } else {
                    stringResource(R.string.thumb_mobile_fit_ok)
                },
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
