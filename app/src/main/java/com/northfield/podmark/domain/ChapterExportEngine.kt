package com.northfield.podmark.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class Podcasting20ChaptersDocument(
    val version: String = "1.2.0",
    val title: String,
    val chapters: List<Podcasting20ChapterItem>,
)

@Serializable
data class Podcasting20ChapterItem(
    val startTime: Long,
    val title: String,
    val toc: Boolean = true,
)

object ChapterExportEngine {

    private const val MAX_IMPORT_BYTES = 512 * 1024
    private const val MAX_IMPORT_ITEMS = 500
    private val jsonFormat = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun formatYouTubeChapters(
        markers: List<CueMarker>,
        totalDurationMs: Long = 0L,
        includeAllCategories: Boolean = false,
    ): String {
        val filtered = if (includeAllCategories) {
            markers
        } else {
            markers.filter {
                it.category == CueCategory.CHAPTER ||
                    it.category == CueCategory.SPONSOR ||
                    it.category == CueCategory.HOOK
            }
        }
        val sorted = filtered.sortedBy { it.elapsedMs }
        if (sorted.isEmpty()) return "00:00 Intro"

        val maxDur = maxOf(totalDurationMs, sorted.maxOf { it.elapsedMs })
        val lines = mutableListOf<String>()
        if (sorted.first().elapsedMs >= 1000L) {
            val zeroStamp = TimecodeEngine.formatYouTubeTimestamp(0L, maxDur)
            lines += "$zeroStamp Intro"
        }

        var lastSecond = -1L
        sorted.forEach { marker ->
            val sec = (marker.elapsedMs.coerceAtLeast(0L) / 1000L).let { candidate ->
                if (candidate <= lastSecond) lastSecond + 1L else candidate
            }
            lastSecond = sec
            val stamp = TimecodeEngine.formatYouTubeTimestamp(sec * 1000L, maxDur)
            val cleanLabel = marker.label.trim().ifBlank { marker.category.name }
            lines += "$stamp $cleanLabel"
        }
        return lines.joinToString("\n")
    }

    fun formatMarkdownShowNotes(
        episode: Episode,
        markers: List<CueMarker>,
    ): String {
        val sorted = markers.sortedBy { it.elapsedMs }
        val maxDur = maxOf(episode.durationMs, sorted.maxOfOrNull { it.elapsedMs } ?: 0L)
        val sb = StringBuilder()
        sb.appendLine("# ${episode.title.ifBlank { "Untitled Episode" }}")
        sb.appendLine()
        sb.appendLine("## Chapters")
        sb.appendLine(formatYouTubeChapters(sorted, maxDur, includeAllCategories = false))
        val retakesAndBroll = sorted.filter {
            it.category == CueCategory.RETAKE ||
                it.category == CueCategory.BROLL ||
                it.category == CueCategory.CUT
        }
        if (retakesAndBroll.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("## Edit Cues")
            retakesAndBroll.forEach { cue ->
                val stamp = TimecodeEngine.formatYouTubeTimestamp(cue.elapsedMs, maxDur)
                sb.appendLine("- **$stamp** [${cue.category.shortCode}] ${cue.label}")
            }
        }
        return sb.toString().trimEnd()
    }

    fun formatPodcasting20Json(
        episode: Episode,
        markers: List<CueMarker>,
    ): String {
        val sorted = markers.sortedBy { it.elapsedMs }
        val chapters = sorted.map { marker ->
            Podcasting20ChapterItem(
                startTime = (marker.elapsedMs.coerceAtLeast(0L) / 1000L),
                title = marker.label.trim().ifBlank { marker.category.name },
                toc = marker.category != CueCategory.RETAKE && marker.category != CueCategory.CUT,
            )
        }
        val doc = Podcasting20ChaptersDocument(
            title = episode.title.ifBlank { "Episode" },
            chapters = chapters,
        )
        return jsonFormat.encodeToString(doc)
    }

    fun formatDaVinciCsv(
        episode: Episode,
        markers: List<CueMarker>,
        fps: Int = 30,
    ): String {
        val sorted = markers.sortedBy { it.elapsedMs }
        val header = "Timecode In,Timecode Out,Category,Label,Notes,Episode"
        val rows = sorted.map { marker ->
            val tc = TimecodeEngine.formatEdlTimecode(marker.elapsedMs, fps)
            listOf(
                sanitizeCsvCell(tc),
                sanitizeCsvCell(tc),
                sanitizeCsvCell(marker.category.name),
                sanitizeCsvCell(marker.label),
                sanitizeCsvCell(marker.note),
                sanitizeCsvCell(episode.title),
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun sanitizeCsvCell(raw: String): String {
        val trimmed = raw.replace("\r", " ").replace("\n", " ")
        val firstNonSpace = trimmed.trimStart().firstOrNull()
        val formulaTriggered = firstNonSpace != null &&
            (
                firstNonSpace == '=' ||
                    firstNonSpace == '+' ||
                    firstNonSpace == '-' ||
                    firstNonSpace == '@'
                )
        val tabOrCrStart = trimmed.startsWith('\t') || raw.startsWith('\r')
        val neutralized = if (formulaTriggered || tabOrCrStart) {
            "'$trimmed"
        } else {
            trimmed
        }
        val escaped = neutralized.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun validateImportJson(
        rawJson: String,
        episodeId: String,
    ): Result<List<CueMarker>> {
        val bytes = rawJson.encodeToByteArray()
        if (bytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import exceeds 512 KB safety cap."))
        }
        return runCatching {
            val doc = jsonFormat.decodeFromString<Podcasting20ChaptersDocument>(rawJson)
            if (doc.chapters.size > MAX_IMPORT_ITEMS) {
                throw IllegalArgumentException("Import exceeds 500 chapter limit.")
            }
            doc.chapters.mapIndexed { idx, item ->
                CueMarker(
                    id = "imp_${idx}_${item.startTime}",
                    episodeId = episodeId,
                    elapsedMs = item.startTime.coerceAtLeast(0L) * 1000L,
                    category = if (item.toc) CueCategory.CHAPTER else CueCategory.CUT,
                    label = item.title.take(120),
                    createdAtEpochMs = System.currentTimeMillis(),
                )
            }
        }
    }
}
