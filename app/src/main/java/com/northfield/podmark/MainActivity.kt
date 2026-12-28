package com.northfield.podmark

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.podmark.domain.StudioTab
import com.northfield.podmark.ui.PodMarkUiState
import com.northfield.podmark.ui.PodMarkViewModel
import com.northfield.podmark.ui.components.StudioConsoleHeader
import com.northfield.podmark.ui.screens.CueDeckScreen
import com.northfield.podmark.ui.screens.PaywallBottomSheet
import com.northfield.podmark.ui.screens.SponsorTeleprompterScreen
import com.northfield.podmark.ui.screens.StudioHubScreen
import com.northfield.podmark.ui.screens.ThumbnailWorkbenchScreen
import com.northfield.podmark.ui.screens.launchIntentSafely
import com.northfield.podmark.ui.theme.PodMarkTheme
import com.northfield.podmark.widget.PodMarkGlanceWidget

class MainActivity : ComponentActivity() {

    private val viewModel: PodMarkViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleLaunchIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            PodMarkTheme(
                themeMode = uiState.preferences.themeMode,
                dynamicColorEnabled = uiState.preferences.dynamicColorEnabled,
            ) {
                PodMarkRootApp(
                    uiState = uiState,
                    viewModel = viewModel,
                    onRequestNotificationPermission = ::requestNotificationPermissionIfNeeded,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        when (intent?.action) {
            PodMarkGlanceWidget.ACTION_OPEN_SPONSOR -> viewModel.selectTab(StudioTab.SPONSOR)
            PodMarkGlanceWidget.ACTION_OPEN_CUE_DECK -> viewModel.selectTab(StudioTab.CUE_DECK)
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PodMarkRootApp(
    uiState: PodMarkUiState,
    viewModel: PodMarkViewModel,
    onRequestNotificationPermission: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? MainActivity
    val snackbarHostState = remember { SnackbarHostState() }

    val activeMessage = uiState.snackbarMessage ?: uiState.billingState.statusMessage
    LaunchedEffect(activeMessage) {
        if (!activeMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(activeMessage)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            StudioConsoleHeader(
                episodeTitle = uiState.activeEpisode?.title ?: stringResource(R.string.app_name),
                elapsedMs = uiState.elapsedMs,
                isRecordingActive = uiState.isRecordingActive,
                effectiveTier = uiState.billingState.effectiveTier,
                onTierBadgeClick = { viewModel.setShowPaywallSheet(true) },
                onEpisodeBadgeClick = { viewModel.selectTab(StudioTab.STUDIO) },
            )
        },
        bottomBar = {
            PodMarkBottomBar(
                activeTab = uiState.activeTab,
                onSelectTab = viewModel::selectTab,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (uiState.activeTab) {
                StudioTab.CUE_DECK -> CueDeckScreen(
                    uiState = uiState,
                    onToggleRec = {
                        onRequestNotificationPermission()
                        viewModel.toggleRecordingSession()
                    },
                    onResetClock = viewModel::resetRecordingClock,
                    onCueDraftChange = viewModel::updateCueLabelDraft,
                    onStampCue = viewModel::stampCue,
                    onUpdateCue = viewModel::updateCue,
                    onDeleteCue = viewModel::deleteCue,
                    onUndoDelete = viewModel::undoDeleteCue,
                    onCopyYouTube = viewModel::copyYouTubeChaptersToClipboard,
                    onShareMarkdown = { launchIntentSafely(context, viewModel.buildMarkdownShareIntent()) },
                    onOpenExportSheet = { viewModel.setShowExportSheet(true) },
                    onCloseExportSheet = { viewModel.setShowExportSheet(false) },
                    onTriggerProExport = { fmt ->
                        viewModel.setShowExportSheet(false)
                        launchIntentSafely(context, viewModel.buildProExportIntent(fmt))
                    },
                    onAiPolishChapters = viewModel::polishActiveChapterTitlesWithAi,
                )

                StudioTab.SPONSOR -> SponsorTeleprompterScreen(
                    uiState = uiState,
                    onUpdateDraft = viewModel::updateSponsorDraft,
                    onToggleTimer = viewModel::toggleSponsorTimer,
                    onResetTimer = viewModel::resetSponsorTimer,
                    onSaveToVault = viewModel::saveSponsorScriptToVault,
                    onSelectSavedScript = viewModel::loadSponsorScript,
                )

                StudioTab.THUMB_AB -> ThumbnailWorkbenchScreen(
                    uiState = uiState,
                    onUpdateExperiment = viewModel::updateThumbnailExperiment,
                    onRunAiCritique = viewModel::runAiThumbnailCritique,
                )

                StudioTab.STUDIO -> StudioHubScreen(
                    uiState = uiState,
                    onCreateEpisode = viewModel::createAndSelectEpisode,
                    onSelectEpisode = viewModel::selectEpisode,
                    onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
                    onProPreviewChange = viewModel::setProPreviewEnabled,
                    onDynamicColorChange = viewModel::setDynamicColorEnabled,
                    onThemeModeChange = viewModel::setThemeMode,
                    onGoogleSignIn = viewModel::signInWithGoogle,
                    onGoogleSignOut = viewModel::signOutGoogle,
                    onSyncNow = viewModel::syncToCloud,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                )
            }
        }
    }

    if (uiState.showPaywallSheet) {
        PaywallBottomSheet(
            billingState = uiState.billingState,
            onSelectPlan = { plan ->
                if (activity != null) {
                    viewModel.launchPlayBillingPurchase(activity, plan)
                }
            },
            onRestorePurchases = viewModel::restorePurchases,
            onDismiss = { viewModel.setShowPaywallSheet(false) },
        )
    }
}

@Composable
private fun PodMarkBottomBar(
    activeTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = activeTab == StudioTab.CUE_DECK,
            onClick = { onSelectTab(StudioTab.CUE_DECK) },
            icon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_cue_deck), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("nav_cue_deck"),
        )
        NavigationBarItem(
            selected = activeTab == StudioTab.SPONSOR,
            onClick = { onSelectTab(StudioTab.SPONSOR) },
            icon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_sponsor), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("nav_sponsor"),
        )
        NavigationBarItem(
            selected = activeTab == StudioTab.THUMB_AB,
            onClick = { onSelectTab(StudioTab.THUMB_AB) },
            icon = { Icon(Icons.Rounded.ImageSearch, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_thumb_ab), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("nav_thumb_ab"),
        )
        NavigationBarItem(
            selected = activeTab == StudioTab.STUDIO,
            onClick = { onSelectTab(StudioTab.STUDIO) },
            icon = { Icon(Icons.Rounded.SettingsApplications, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_studio), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("nav_studio"),
        )
    }
}
