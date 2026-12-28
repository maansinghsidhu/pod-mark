package com.northfield.podmark.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.podmark.domain.CueMarker
import com.northfield.podmark.domain.ThumbnailSafeZoneEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

data class AiCritiqueResult(
    val text: String,
    val usedLiveGemini: Boolean,
)

class GeminiStudioAssistant(private val context: Context) {

    private val appContext = context.applicationContext

    suspend fun critiqueThumbnailPair(
        titleA: String,
        titleB: String,
        imageUriA: String?,
        imageUriB: String?,
        durationBadgeText: String,
    ): AiCritiqueResult = withContext(Dispatchers.IO) {
        val firebaseReady = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (firebaseReady) {
            val liveResult = runCatching {
                val model = Firebase.ai.generativeModel(MODEL_NAME)
                val bmpA = imageUriA?.let { decodeSampledBitmap(it) }
                val bmpB = imageUriB?.let { decodeSampledBitmap(it) }
                val prompt = buildString {
                    appendLine("You are a YouTube & podcast packaging expert. Compare Option A vs Option B.")
                    appendLine("Title A (${titleA.length} chars): $titleA")
                    appendLine("Title B (${titleB.length} chars): $titleB")
                    appendLine("Mobile duration badge overlay: $durationBadgeText in bottom-right.")
                    appendLine(
                        "Give a concise 3-bullet verdict: 1) Mobile legibility & focal contrast, " +
                            "2) Timestamp badge & 50-char truncation safety, 3) Recommended winner + 1 hook edit.",
                    )
                }
                val response = withTimeoutOrNull(8_000L) {
                    model.generateContent(
                        content {
                            if (bmpA != null) image(bmpA)
                            if (bmpB != null) image(bmpB)
                            text(prompt)
                        },
                    )
                }
                response?.text?.trim().orEmpty()
            }.getOrNull()

            if (!liveResult.isNullOrBlank()) {
                return@withContext AiCritiqueResult(text = liveResult, usedLiveGemini = true)
            }
        }

        AiCritiqueResult(
            text = buildOfflineThumbnailCritique(titleA, titleB, imageUriA, imageUriB, durationBadgeText),
            usedLiveGemini = false,
        )
    }

    suspend fun polishChapterTitles(
        episodeTitle: String,
        markers: List<CueMarker>,
    ): Result<Map<String, String>> = withContext(Dispatchers.IO) {
        if (markers.isEmpty()) return@withContext Result.success(emptyMap())
        val firebaseReady = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (firebaseReady) {
            val liveMap = runCatching {
                val model = Firebase.ai.generativeModel(MODEL_NAME)
                val lines = markers.joinToString("\n") { m -> "${m.id} | ${m.category.name} | ${m.label}" }
                val prompt = """
                    Refine these podcast/YouTube cue labels for episode "$episodeTitle" into concise,
                    high-retention SEO chapter titles (max 48 chars each). Return ONLY lines formatted as:
                    <id> => <refined title>
                    Input:
                    $lines
                """.trimIndent()
                val raw = model.generateContent(prompt).text.orEmpty()
                parseRefinedLines(raw)
            }.getOrNull()

            if (!liveMap.isNullOrEmpty()) {
                return@withContext Result.success(liveMap)
            }
        }

        val fallback = markers.associate { marker ->
            marker.id to polishOfflineLabel(marker.label, marker.category.name)
        }
        Result.success(fallback)
    }

    private fun decodeSampledBitmap(uriString: String): Bitmap? {
        return runCatching {
            val uri = Uri.parse(uriString)
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
            val sample = (maxDim / 1024).coerceAtLeast(1)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull()
    }

    internal fun buildOfflineThumbnailCritique(
        titleA: String,
        titleB: String,
        imageUriA: String?,
        imageUriB: String?,
        durationBadgeText: String,
    ): String {
        val analysisA = ThumbnailSafeZoneEngine.analyzeTitle(titleA)
        val analysisB = ThumbnailSafeZoneEngine.analyzeTitle(titleB)
        val winner = pickWinnerLabel(analysisA.exceedsMobileLimit, analysisB.exceedsMobileLimit, titleA, titleB)
        val imageNote = buildImageNote(imageUriA, imageUriB)
        return buildString {
            appendLine("Studio Heuristic Verdict: $winner leads for mobile feed scannability.")
            val fitA = formatFitNote(analysisA.exceedsMobileLimit)
            val fitB = formatFitNote(analysisB.exceedsMobileLimit)
            appendLine("- Title A (${analysisA.charCount}/50 mobile chars): $fitA")
            appendLine("- Title B (${analysisB.charCount}/50 mobile chars): $fitB")
            appendLine("- Badge Guard ($durationBadgeText): Keep bottom-right 22% clear. $imageNote")
        }.trimEnd()
    }

    private fun pickWinnerLabel(
        exceedsA: Boolean,
        exceedsB: Boolean,
        titleA: String,
        titleB: String,
    ): String = when {
        !exceedsB && exceedsA -> "Option B"
        !exceedsA && exceedsB -> "Option A"
        titleB.length in 24..50 && titleB.length < titleA.length -> "Option B"
        else -> "Option A"
    }

    private fun buildImageNote(
        imageUriA: String?,
        imageUriB: String?,
    ): String = when {
        imageUriA != null && imageUriB != null -> "Both custom frames staged; keep focal text left of bottom-right."
        imageUriA != null || imageUriB != null -> "Attach a second frame for full visual contrast pairing."
        else -> "Add photos in Slot A & Slot B for multimodal Gemini visual contrast scoring."
    }

    private fun formatFitNote(exceedsLimit: Boolean): String =
        if (exceedsLimit) "truncates on mobile feed." else "fits mobile feed cleanly."

    internal fun parseRefinedLines(raw: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        raw.lines().forEach { line ->
            val parts = line.split("=>", limit = 2)
            if (parts.size == 2) {
                val id = parts[0].trim()
                val title = parts[1].trim().take(60)
                if (id.isNotEmpty() && title.isNotEmpty()) {
                    map[id] = title
                }
            }
        }
        return map
    }

    internal fun polishOfflineLabel(
        raw: String,
        categoryName: String,
    ): String {
        val clean = raw.trim().replace(Regex("\\s+"), " ")
        if (clean.isBlank()) return "$categoryName Highlight"
        return clean.replaceFirstChar { it.uppercase() }.take(48)
    }

    companion object {
        const val MODEL_NAME = "gemini-2.5-flash"
    }
}
