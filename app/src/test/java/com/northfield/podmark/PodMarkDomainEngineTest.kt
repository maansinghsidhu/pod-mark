package com.northfield.podmark

import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.Purchase
import com.northfield.podmark.data.ai.GeminiStudioAssistant
import com.northfield.podmark.data.billing.BillingEntitlementManager
import com.northfield.podmark.domain.AppTier
import com.northfield.podmark.domain.ChapterExportEngine
import com.northfield.podmark.domain.CueCategory
import com.northfield.podmark.domain.CueMarker
import com.northfield.podmark.domain.Episode
import com.northfield.podmark.domain.PaceStatus
import com.northfield.podmark.domain.ProPlanType
import com.northfield.podmark.domain.SponsorPacingEngine
import com.northfield.podmark.domain.ThumbnailSafeZoneEngine
import com.northfield.podmark.domain.TimecodeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PodMarkDomainEngineTest {

    @Test
    fun timecodeEngine_formatsStudioYouTubeAndEdlAccurately() {
        assertEquals("00:00:00.0", TimecodeEngine.formatStudioClock(0L))
        assertEquals("01:02:03.4", TimecodeEngine.formatStudioClock(3_723_450L))
        assertEquals("03:15", TimecodeEngine.formatYouTubeTimestamp(195_000L, 600_000L))
        assertEquals("0:03:15", TimecodeEngine.formatYouTubeTimestamp(195_000L, 4_000_000L))
        assertEquals("00:00:01:15", TimecodeEngine.formatEdlTimecode(1_500L, fps = 30))
    }

    @Test
    fun chapterExportEngine_prependsIntroAndEscapesCsvFormulaInjection() {
        val episode = Episode(
            id = "ep_1",
            showId = "sh_1",
            title = "=CMD('evil')",
            durationMs = 600_000L,
        )
        val markers = listOf(
            CueMarker("1", "ep_1", 45_000L, CueCategory.CHAPTER, "Mic Check"),
            CueMarker("2", "ep_1", 45_400L, CueCategory.SPONSOR, "+Sponsor Read"),
            CueMarker("3", "ep_1", 90_000L, CueCategory.RETAKE, "-Bad Take"),
        )
        val yt = ChapterExportEngine.formatYouTubeChapters(markers, episode.durationMs)
        assertTrue(yt.startsWith("00:00 Intro\n00:45 Mic Check\n00:46 +Sponsor Read"))
        assertFalse(yt.contains("Bad Take"))

        val csv = ChapterExportEngine.formatDaVinciCsv(episode, markers)
        assertTrue(csv.contains("\"'=CMD('evil')\""))
        assertTrue(csv.contains("\"'+Sponsor Read\""))
        assertTrue(csv.contains("\"'-Bad Take\""))

        val json = ChapterExportEngine.formatPodcasting20Json(episode, markers)
        val parsed = ChapterExportEngine.validateImportJson(json, "ep_1")
        assertTrue(parsed.isSuccess)
        assertEquals(3, parsed.getOrThrow().size)
    }

    @Test
    fun chapterExportEngine_rejectsOversizedJsonImport() {
        val huge = "a".repeat(600_000)
        val res = ChapterExportEngine.validateImportJson(huge, "ep_1")
        assertTrue(res.isFailure)
    }

    @Test
    fun sponsorPacingEngine_computesWordCountAndPaceStates() {
        val script = (1..100).joinToString(" ") { "word" }
        val onPace = SponsorPacingEngine.computePaceMetrics(
            script = script,
            targetSeconds = 40,
            elapsedMs = 10_000L,
            targetWpm = 150,
            isRunning = true,
        )
        assertEquals(100, onPace.wordCount)
        assertEquals(40, onPace.estimatedSecondsAtTargetWpm)
        assertEquals(PaceStatus.ON_PACE, onPace.status)

        val overTime = SponsorPacingEngine.computePaceMetrics(
            script = script,
            targetSeconds = 30,
            elapsedMs = 31_000L,
            targetWpm = 150,
            isRunning = true,
        )
        assertEquals(PaceStatus.OVER_TIME, overTime.status)
    }

    @Test
    fun thumbnailSafeZoneEngine_detectsMobileTruncationAndBadgeOverlap() {
        val shortTitle = ThumbnailSafeZoneEngine.analyzeTitle("3 Mic Placement Tricks")
        assertFalse(shortTitle.exceedsMobileLimit)

        val longTitle = ThumbnailSafeZoneEngine.analyzeTitle(
            "Why Every Beginner Podcaster Ruins Their Audio With One Gain Setting",
        )
        assertTrue(longTitle.exceedsMobileLimit)
        assertTrue(longTitle.mobilePreviewText.endsWith("…"))

        val safeZone = ThumbnailSafeZoneEngine.evaluateSafeZones("1:14:20", 0.85f, true)
        assertTrue(safeZone.badgeOverlapRisk)
        assertTrue(safeZone.tvOverscanRisk)
    }

    @Test
    fun billingEntitlementManager_pendingPurchaseNeverUnlocksPro() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val manager = BillingEntitlementManager(context)
        manager.applyPurchaseSnapshots(
            subs = listOf(
                BillingEntitlementManager.PurchaseRecord(
                    productIds = listOf(ProPlanType.YEARLY.productId),
                    purchaseState = Purchase.PurchaseState.PENDING,
                ),
            ),
            inApps = emptyList(),
        )
        assertEquals(AppTier.FREE, manager.state.value.effectiveTier)
        assertTrue(manager.state.value.pendingProductIds.contains(ProPlanType.YEARLY.productId))

        manager.applyPurchaseSnapshots(
            subs = listOf(
                BillingEntitlementManager.PurchaseRecord(
                    productIds = listOf(ProPlanType.YEARLY.productId),
                    purchaseState = Purchase.PurchaseState.PURCHASED,
                ),
            ),
            inApps = emptyList(),
        )
        assertEquals(AppTier.PRO, manager.state.value.effectiveTier)
    }

    @Test
    fun geminiAssistant_providesDeterministicOfflineFallback() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val assistant = GeminiStudioAssistant(context)
        val critique = assistant.buildOfflineThumbnailCritique(
            titleA = "A Very Long Podcast Title That Definitely Truncates Before Fifty Characters",
            titleB = "3 Mic Mistakes You Can Fix",
            imageUriA = null,
            imageUriB = null,
            durationBadgeText = "14:28",
        )
        assertTrue(critique.contains("Option B"))
    }
}
