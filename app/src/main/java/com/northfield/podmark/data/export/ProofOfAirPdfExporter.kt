package com.northfield.podmark.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.northfield.podmark.domain.Episode
import com.northfield.podmark.domain.SponsorScript
import com.northfield.podmark.domain.TimecodeEngine
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProofOfAirPdfExporter(private val context: Context) {

    fun writeTextArtifactAndShareIntent(
        fileName: String,
        mimeType: String,
        content: String,
        chooserTitle: String,
    ): Intent {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val share = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(share, chooserTitle)
    }

    fun exportSponsorProofPdf(
        episode: Episode,
        scripts: List<SponsorScript>,
        chooserTitle: String,
    ): Intent {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "podmark_sponsor_proof.pdf")
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            textSize = 11f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }

        var y = 60f
        canvas.drawText("PodMark — Sponsor Proof-of-Air Report", 42f, y, titlePaint)
        y += 28f
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("Episode: ${episode.title}", 42f, y, bodyPaint)
        y += 18f
        canvas.drawText("Generated: $dateStr", 42f, y, bodyPaint)
        y += 28f

        scripts.take(12).forEachIndexed { index, script ->
            val targetStr = TimecodeEngine.formatYouTubeTimestamp(script.targetSeconds * 1000L)
            val actualStr = script.actualSeconds?.let {
                TimecodeEngine.formatYouTubeTimestamp(it * 1000L)
            } ?: "Pending"
            canvas.drawText(
                "${index + 1}. ${script.sponsorName} | ${script.title}",
                42f,
                y,
                bodyPaint,
            )
            y += 16f
            canvas.drawText(
                "   Target: $targetStr @ ${script.targetWpm} WPM | Actual: $actualStr",
                42f,
                y,
                bodyPaint,
            )
            y += 24f
        }

        doc.finishPage(page)
        FileOutputStream(file).use { out ->
            doc.writeTo(out)
        }
        doc.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(share, chooserTitle)
    }
}
