package com.northfield.podmark.ui

import android.app.Activity
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.podmark.R
import com.northfield.podmark.data.PodMarkRepository
import com.northfield.podmark.data.ai.GeminiStudioAssistant
import com.northfield.podmark.data.billing.BillingEntitlementManager
import com.northfield.podmark.data.billing.BillingUiState
import com.northfield.podmark.data.export.ProofOfAirPdfExporter
import com.northfield.podmark.data.local.PodMarkDatabase
import com.northfield.podmark.data.preferences.PodMarkPreferences
import com.northfield.podmark.data.preferences.StudioPreferencesSnapshot
import com.northfield.podmark.data.sync.CloudSyncState
import com.northfield.podmark.data.sync.StudioCloudSyncRepository
import com.northfield.podmark.domain.AppTier
import com.northfield.podmark.domain.ChapterExportEngine
import com.northfield.podmark.domain.CueCategory
import com.northfield.podmark.domain.CueMarker
import com.northfield.podmark.domain.Episode
import com.northfield.podmark.domain.PodcastShow
import com.northfield.podmark.domain.ProPlanType
import com.northfield.podmark.domain.SponsorPaceMetrics
import com.northfield.podmark.domain.SponsorPacingEngine
import com.northfield.podmark.domain.SponsorScript
import com.northfield.podmark.domain.StudioTab
import com.northfield.podmark.domain.ThemeMode
import com.northfield.podmark.domain.ThumbnailExperiment
import com.northfield.podmark.domain.TimecodeEngine
import com.northfield.podmark.service.RecordingCueCoordinator
import com.northfield.podmark.widget.PodMarkWidgetReceiver
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class PodMarkUiState(
    val activeTab: StudioTab = StudioTab.CUE_DECK,
    val shows: List<PodcastShow> = emptyList(),
    val episodes: List<Episode> = emptyList(),
    val activeEpisode: Episode? = null,
    val cuesForActiveEpisode: List<CueMarker> = emptyList(),
    val totalCueCount: Int = 0,
    val isRecordingActive: Boolean = false,
    val elapsedMs: Long = 0L,
    val cueLabelDraft: String = "",
    val lastRemovedCue: CueMarker? = null,
    val sponsorScripts: List<SponsorScript> = emptyList(),
    val sponsorNameDraft: String = "WaveDesk Audio",
    val sponsorTitleDraft: String = "60s Acoustic Desk Integration",
    val sponsorBodyDraft: String = "",
    val sponsorTargetSeconds: Int = 45,
    val sponsorTargetWpm: Int = 145,
    val sponsorTimerRunning: Boolean = false,
    val sponsorElapsedMs: Long = 0L,
    val sponsorMetrics: SponsorPaceMetrics = SponsorPacingEngine.computePaceMetrics("", 45, 0L, 145, false),
    val thumbnailExperiment: ThumbnailExperiment = ThumbnailExperiment(
        id = "thumb_default",
        titleA = "Why Your Podcast Audio Sounds Thin (Fix in 3 Mins)",
        titleB = "3 Mic Placement Mistakes Ruining Your Podcast Audio",
    ),
    val isAiBusy: Boolean = false,
    val billingState: BillingUiState = BillingUiState(),
    val syncState: CloudSyncState = CloudSyncState(),
    val preferences: StudioPreferencesSnapshot = StudioPreferencesSnapshot(),
    val showPaywallSheet: Boolean = false,
    val showExportSheet: Boolean = false,
    val snackbarMessage: String? = null,
)

// Root multi-tab ViewModel coordinates 4 studio tabs, billing, and cloud sync actions.
@Suppress("TooManyFunctions")
class PodMarkViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: PodMarkRepository = PodMarkRepository(
        PodMarkDatabase.getInstance(application).podMarkDao(),
    ),
    private val prefs: PodMarkPreferences = PodMarkPreferences(application),
    private val billingManager: BillingEntitlementManager = BillingEntitlementManager(application),
    private val aiAssistant: GeminiStudioAssistant = GeminiStudioAssistant(application),
    private val syncRepository: StudioCloudSyncRepository = StudioCloudSyncRepository(application),
    private val pdfExporter: ProofOfAirPdfExporter = ProofOfAirPdfExporter(application),
) : AndroidViewModel(application) {

    private data class VolatileUiState(
        val activeTab: StudioTab = StudioTab.CUE_DECK,
        val cueLabelDraft: String = "",
        val lastRemovedCue: CueMarker? = null,
        val clockTickNowMs: Long = System.currentTimeMillis(),
        val sponsorNameDraft: String = "WaveDesk Audio",
        val sponsorTitleDraft: String = "60s Acoustic Desk Integration",
        val sponsorBodyDraft: String = "",
        val sponsorTargetSeconds: Int = 45,
        val sponsorTargetWpm: Int = 145,
        val sponsorTimerRunning: Boolean = false,
        val sponsorElapsedMs: Long = 0L,
        val sponsorLastTickMs: Long = 0L,
        val isAiBusy: Boolean = false,
        val showPaywallSheet: Boolean = false,
        val showExportSheet: Boolean = false,
        val snackbarMessage: String? = null,
        val sponsorDraftInitialized: Boolean = false,
    )

    private val volatileState = MutableStateFlow(VolatileUiState())

    private val coreDataFlow = combine(
        repository.showsFlow,
        repository.episodesFlow,
        repository.allCueMarkersFlow,
        repository.sponsorScriptsFlow,
        repository.thumbnailExperimentsFlow,
    ) { shows, episodes, allCues, scripts, thumbs ->
        CoreBundle(shows, episodes, allCues, scripts, thumbs)
    }

    private val platformFlow = combine(
        prefs.snapshotFlow,
        billingManager.state,
        syncRepository.state,
    ) { prefSnap, billing, sync ->
        Triple(prefSnap, billing, sync)
    }

    val uiState: StateFlow<PodMarkUiState> = combine(
        coreDataFlow,
        platformFlow,
        volatileState,
    ) { core, platform, ui ->
        val (prefSnap, billingRaw, sync) = platform
        val billing = billingRaw.copy(isProPreviewEnabled = prefSnap.proPreviewEnabled)
        val activeEp = core.episodes.firstOrNull { it.id == prefSnap.activeEpisodeId }
            ?: core.episodes.firstOrNull()
        val epCues = if (activeEp != null) {
            core.allCues.filter { it.episodeId == activeEp.id }
                .sortedWith(compareBy<CueMarker> { it.elapsedMs }.thenBy { it.createdAtEpochMs })
        } else {
            emptyList()
        }
        val elapsedMs = TimecodeEngine.computeElapsedMs(
            accumulatedMs = prefSnap.accumulatedRecordingMs,
            activeStartEpochMs = prefSnap.recordingStartEpochMs,
            nowEpochMs = ui.clockTickNowMs,
        )
        val firstScript = core.scripts.firstOrNull()
        val bodyDraft = if (!ui.sponsorDraftInitialized && firstScript != null) {
            firstScript.bodyText
        } else {
            ui.sponsorBodyDraft
        }
        val sponsorMetrics = SponsorPacingEngine.computePaceMetrics(
            script = bodyDraft,
            targetSeconds = ui.sponsorTargetSeconds,
            elapsedMs = ui.sponsorElapsedMs,
            targetWpm = ui.sponsorTargetWpm,
            isRunning = ui.sponsorTimerRunning,
        )
        PodMarkUiState(
            activeTab = ui.activeTab,
            shows = core.shows,
            episodes = core.episodes,
            activeEpisode = activeEp,
            cuesForActiveEpisode = epCues,
            totalCueCount = core.allCues.size,
            isRecordingActive = prefSnap.recordingActive,
            elapsedMs = elapsedMs,
            cueLabelDraft = ui.cueLabelDraft,
            lastRemovedCue = ui.lastRemovedCue,
            sponsorScripts = core.scripts,
            sponsorNameDraft = ui.sponsorNameDraft,
            sponsorTitleDraft = ui.sponsorTitleDraft,
            sponsorBodyDraft = bodyDraft,
            sponsorTargetSeconds = ui.sponsorTargetSeconds,
            sponsorTargetWpm = ui.sponsorTargetWpm,
            sponsorTimerRunning = ui.sponsorTimerRunning,
            sponsorElapsedMs = ui.sponsorElapsedMs,
            sponsorMetrics = sponsorMetrics,
            thumbnailExperiment = core.thumbs.firstOrNull() ?: ThumbnailExperiment(
                id = "thumb_default",
                titleA = "Why Your Podcast Audio Sounds Thin (Fix in 3 Mins)",
                titleB = "3 Mic Placement Mistakes Ruining Your Podcast Audio",
            ),
            isAiBusy = ui.isAiBusy,
            billingState = billing,
            syncState = sync,
            preferences = prefSnap,
            showPaywallSheet = ui.showPaywallSheet,
            showExportSheet = ui.showExportSheet,
            snackbarMessage = ui.snackbarMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PodMarkUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            billingManager.startAndRefresh()
            syncRepository.refreshAuthSnapshot()
            val firstScript = prefs.getSnapshot()
            volatileState.update { it.copy(sponsorTargetWpm = firstScript.defaultWpm) }
        }
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val snap = uiState.value
                if (snap.isRecordingActive || snap.sponsorTimerRunning) {
                    volatileState.update { cur ->
                        val nextSponsorElapsed = if (cur.sponsorTimerRunning && cur.sponsorLastTickMs > 0L) {
                            cur.sponsorElapsedMs + (now - cur.sponsorLastTickMs).coerceAtLeast(0L)
                        } else {
                            cur.sponsorElapsedMs
                        }
                        cur.copy(
                            clockTickNowMs = now,
                            sponsorElapsedMs = nextSponsorElapsed,
                            sponsorLastTickMs = if (cur.sponsorTimerRunning) now else 0L,
                        )
                    }
                    delay(100L)
                } else {
                    delay(400L)
                }
            }
        }
    }

    fun selectTab(tab: StudioTab) {
        volatileState.update { it.copy(activeTab = tab) }
    }

    fun onResume() {
        billingManager.refreshOnResume()
        syncRepository.refreshAuthSnapshot()
    }

    fun updateCueLabelDraft(text: String) {
        volatileState.update { it.copy(cueLabelDraft = text.take(80)) }
    }

    fun toggleRecordingSession() {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            if (uiState.value.isRecordingActive) {
                RecordingCueCoordinator.pauseSession(ctx)
            } else {
                RecordingCueCoordinator.startOrResumeSession(ctx)
            }
            volatileState.update { it.copy(clockTickNowMs = System.currentTimeMillis()) }
        }
    }

    fun resetRecordingClock() {
        viewModelScope.launch {
            RecordingCueCoordinator.stopAndResetSession(getApplication())
            volatileState.update { it.copy(clockTickNowMs = System.currentTimeMillis()) }
        }
    }

    fun stampCue(category: CueCategory) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val draft = volatileState.value.cueLabelDraft.trim()
            val label = draft.ifBlank { defaultLabelForCategory(category) }
            val marker = RecordingCueCoordinator.stampCueFromExternalTrigger(
                context = ctx,
                category = category,
                defaultLabel = label,
            )
            val stamp = TimecodeEngine.formatYouTubeTimestamp(marker.elapsedMs)
            volatileState.update {
                it.copy(
                    cueLabelDraft = "",
                    clockTickNowMs = System.currentTimeMillis(),
                    snackbarMessage = ctx.getString(R.string.msg_cue_stamped, category.shortCode, stamp),
                )
            }
        }
    }

    fun updateCue(marker: CueMarker) {
        viewModelScope.launch {
            repository.upsertCueMarker(marker)
            PodMarkWidgetReceiver.requestUpdate(getApplication())
        }
    }

    fun deleteCue(marker: CueMarker) {
        viewModelScope.launch {
            repository.deleteCueMarker(marker.id)
            volatileState.update { it.copy(lastRemovedCue = marker) }
            PodMarkWidgetReceiver.requestUpdate(getApplication())
        }
    }

    fun undoDeleteCue() {
        val removed = volatileState.value.lastRemovedCue ?: return
        viewModelScope.launch {
            repository.upsertCueMarker(removed)
            volatileState.update { it.copy(lastRemovedCue = null) }
            PodMarkWidgetReceiver.requestUpdate(getApplication())
        }
    }

    fun copyYouTubeChaptersToClipboard() {
        val ctx = getApplication<Application>()
        val state = uiState.value
        val formatted = ChapterExportEngine.formatYouTubeChapters(
            markers = state.cuesForActiveEpisode,
            totalDurationMs = state.activeEpisode?.durationMs ?: 0L,
        )
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("YouTube Chapters", formatted))
        volatileState.update {
            it.copy(snackbarMessage = ctx.getString(R.string.msg_copied_youtube))
        }
    }

    fun buildMarkdownShareIntent(): Intent? {
        val state = uiState.value
        val ep = state.activeEpisode ?: return null
        val md = ChapterExportEngine.formatMarkdownShowNotes(ep, state.cuesForActiveEpisode)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, ep.title)
            putExtra(Intent.EXTRA_TEXT, md)
        }
        return Intent.createChooser(send, getApplication<Application>().getString(R.string.cue_share_markdown))
    }

    fun buildProExportIntent(format: String): Intent? {
        val state = uiState.value
        if (state.billingState.effectiveTier != AppTier.PRO) {
            setShowPaywallSheet(true)
            return null
        }
        val ep = state.activeEpisode ?: return null
        return when (format) {
            "json" -> pdfExporter.writeTextArtifactAndShareIntent(
                fileName = "podmark_chapters.json",
                mimeType = "application/json",
                content = ChapterExportEngine.formatPodcasting20Json(ep, state.cuesForActiveEpisode),
                chooserTitle = getApplication<Application>().getString(R.string.export_pod2_title),
            )
            "csv" -> pdfExporter.writeTextArtifactAndShareIntent(
                fileName = "podmark_davinci_markers.csv",
                mimeType = "text/csv",
                content = ChapterExportEngine.formatDaVinciCsv(ep, state.cuesForActiveEpisode),
                chooserTitle = getApplication<Application>().getString(R.string.export_davinci_title),
            )
            else -> pdfExporter.exportSponsorProofPdf(
                episode = ep,
                scripts = state.sponsorScripts,
                chooserTitle = getApplication<Application>().getString(R.string.export_pdf_title),
            )
        }
    }

    fun polishActiveChapterTitlesWithAi() {
        val state = uiState.value
        if (state.billingState.effectiveTier != AppTier.PRO) {
            setShowPaywallSheet(true)
            return
        }
        val ep = state.activeEpisode ?: return
        val cues = state.cuesForActiveEpisode
        viewModelScope.launch {
            volatileState.update { it.copy(isAiBusy = true) }
            val result = aiAssistant.polishChapterTitles(ep.title, cues)
            result.onSuccess { refinedMap ->
                val updated = cues.mapNotNull { cue ->
                    val nextTitle = refinedMap[cue.id] ?: return@mapNotNull null
                    cue.copy(label = nextTitle)
                }
                if (updated.isNotEmpty()) {
                    repository.upsertCueMarkers(updated)
                }
                val msg = getApplication<Application>().getString(R.string.msg_ai_polished, updated.size)
                volatileState.update { it.copy(isAiBusy = false, snackbarMessage = msg) }
            }.onFailure { err ->
                volatileState.update { it.copy(isAiBusy = false, snackbarMessage = err.message) }
            }
        }
    }

    fun updateSponsorDraft(
        sponsorName: String? = null,
        title: String? = null,
        body: String? = null,
        targetSeconds: Int? = null,
        targetWpm: Int? = null,
    ) {
        val currentVisibleBody = uiState.value.sponsorBodyDraft
        volatileState.update { cur ->
            val baseBody = if (cur.sponsorDraftInitialized) cur.sponsorBodyDraft else currentVisibleBody
            cur.copy(
                sponsorDraftInitialized = true,
                sponsorNameDraft = sponsorName ?: cur.sponsorNameDraft,
                sponsorTitleDraft = title ?: cur.sponsorTitleDraft,
                sponsorBodyDraft = body ?: baseBody,
                sponsorTargetSeconds = targetSeconds ?: cur.sponsorTargetSeconds,
                sponsorTargetWpm = targetWpm ?: cur.sponsorTargetWpm,
            )
        }
        if (targetWpm != null) {
            viewModelScope.launch { prefs.setDefaultWpm(targetWpm) }
        }
    }

    fun toggleSponsorTimer() {
        val now = System.currentTimeMillis()
        volatileState.update { cur ->
            val nextRunning = !cur.sponsorTimerRunning
            cur.copy(
                sponsorTimerRunning = nextRunning,
                sponsorLastTickMs = if (nextRunning) now else 0L,
            )
        }
    }

    fun resetSponsorTimer() {
        volatileState.update {
            it.copy(
                sponsorTimerRunning = false,
                sponsorElapsedMs = 0L,
                sponsorLastTickMs = 0L,
            )
        }
    }

    fun loadSponsorScript(script: SponsorScript) {
        volatileState.update {
            it.copy(
                sponsorDraftInitialized = true,
                sponsorNameDraft = script.sponsorName,
                sponsorTitleDraft = script.title,
                sponsorBodyDraft = script.bodyText,
                sponsorTargetSeconds = script.targetSeconds,
                sponsorTargetWpm = script.targetWpm,
                sponsorTimerRunning = false,
                sponsorElapsedMs = 0L,
            )
        }
    }

    fun saveSponsorScriptToVault(logAirTime: Boolean) {
        val state = uiState.value
        if (!logAirTime && state.billingState.effectiveTier != AppTier.PRO) {
            setShowPaywallSheet(true)
            return
        }
        viewModelScope.launch {
            val actualSec = if (logAirTime) (state.sponsorElapsedMs / 1000L).toInt().coerceAtLeast(1) else null
            val script = SponsorScript(
                id = "sp_${UUID.randomUUID().toString().take(8)}",
                sponsorName = state.sponsorNameDraft.ifBlank { "Sponsor" },
                title = state.sponsorTitleDraft.ifBlank { "${state.sponsorTargetSeconds}s Read" },
                bodyText = state.sponsorBodyDraft,
                targetSeconds = state.sponsorTargetSeconds,
                targetWpm = state.sponsorTargetWpm,
                airDateEpochMs = if (logAirTime) System.currentTimeMillis() else null,
                isCompleted = logAirTime,
                actualSeconds = actualSec,
            )
            repository.upsertSponsorScript(script)
            volatileState.update {
                it.copy(
                    snackbarMessage = if (logAirTime) {
                        "Logged ${actualSec}s air-time for ${script.sponsorName}."
                    } else {
                        "Saved ${script.sponsorName} script to Pro vault."
                    },
                )
            }
        }
    }

    fun updateThumbnailExperiment(transform: (ThumbnailExperiment) -> ThumbnailExperiment) {
        val current = uiState.value.thumbnailExperiment
        val next = transform(current)
        viewModelScope.launch {
            repository.upsertThumbnailExperiment(next)
        }
    }

    fun runAiThumbnailCritique() {
        val state = uiState.value
        if (state.billingState.effectiveTier != AppTier.PRO) {
            setShowPaywallSheet(true)
            return
        }
        val exp = state.thumbnailExperiment
        viewModelScope.launch {
            volatileState.update { it.copy(isAiBusy = true) }
            val result = aiAssistant.critiqueThumbnailPair(
                titleA = exp.titleA,
                titleB = exp.titleB,
                imageUriA = exp.imageUriA,
                imageUriB = exp.imageUriB,
                durationBadgeText = exp.durationBadgeText,
            )
            repository.upsertThumbnailExperiment(exp.copy(aiCritiqueSummary = result.text))
            volatileState.update {
                it.copy(
                    isAiBusy = false,
                    snackbarMessage = if (result.usedLiveGemini) {
                        "Gemini 2.5 Flash critique ready."
                    } else {
                        "Offline studio heuristic critique ready."
                    },
                )
            }
        }
    }

    fun createAndSelectEpisode(title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val showId = uiState.value.shows.firstOrNull()?.id ?: "show_default"
            val ep = Episode(
                id = "ep_${UUID.randomUUID().toString().take(8)}",
                showId = showId,
                title = clean,
                createdAtEpochMs = System.currentTimeMillis(),
            )
            repository.upsertEpisode(ep)
            prefs.setActiveEpisodeId(ep.id)
            PodMarkWidgetReceiver.requestUpdate(getApplication())
        }
    }

    fun selectEpisode(episodeId: String) {
        viewModelScope.launch {
            prefs.setActiveEpisodeId(episodeId)
            PodMarkWidgetReceiver.requestUpdate(getApplication())
        }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setProPreviewEnabled(enabled)
            billingManager.setProPreviewEnabled(enabled)
        }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setDynamicColorEnabled(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setShowPaywallSheet(show: Boolean) {
        volatileState.update { it.copy(showPaywallSheet = show) }
    }

    fun setShowExportSheet(show: Boolean) {
        volatileState.update { it.copy(showExportSheet = show) }
    }

    fun launchPlayBillingPurchase(
        activity: Activity,
        plan: ProPlanType,
    ) {
        billingManager.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            syncRepository.signInWithGoogle(activity)
        }
    }

    fun signOutGoogle() {
        syncRepository.signOut()
    }

    fun syncToCloud() {
        val state = uiState.value
        if (state.billingState.effectiveTier != AppTier.PRO) {
            setShowPaywallSheet(true)
            return
        }
        viewModelScope.launch {
            val allCues = repository.allCueMarkersFlow.stateIn(viewModelScope).value
            val res = syncRepository.syncAllRecords(
                shows = state.shows,
                episodes = state.episodes,
                markers = allCues,
                scripts = state.sponsorScripts,
                experiments = listOf(state.thumbnailExperiment),
            )
            res.onSuccess { ts -> prefs.setLastSyncEpochMs(ts) }
        }
    }

    fun clearSnackbar() {
        volatileState.update { it.copy(snackbarMessage = null) }
        billingManager.clearStatusMessage()
    }

    private fun defaultLabelForCategory(category: CueCategory): String {
        val ctx = getApplication<Application>()
        return when (category) {
            CueCategory.CHAPTER -> ctx.getString(R.string.cue_default_chapter)
            CueCategory.RETAKE -> ctx.getString(R.string.cue_default_retake)
            CueCategory.BROLL -> ctx.getString(R.string.cue_default_broll)
            CueCategory.SPONSOR -> ctx.getString(R.string.cue_default_sponsor)
            CueCategory.HOOK -> ctx.getString(R.string.cue_default_hook)
            CueCategory.CUT -> ctx.getString(R.string.cue_default_cut)
        }
    }

    private data class CoreBundle(
        val shows: List<PodcastShow>,
        val episodes: List<Episode>,
        val allCues: List<CueMarker>,
        val scripts: List<SponsorScript>,
        val thumbs: List<ThumbnailExperiment>,
    )
}
