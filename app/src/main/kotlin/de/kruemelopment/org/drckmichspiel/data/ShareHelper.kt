package de.kruemelopment.org.drckmichspiel.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import de.kruemelopment.org.drckmichspiel.R
import de.kruemelopment.org.drckmichspiel.model.DrueckMich
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.toColorInt
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withSave

object ShareHelper {
    private const val AUTHORITY = "de.kruemelopment.org.drckmichspiel.provider"
    private const val SHARED_CACHE_DIR = "shared"

    private fun sharedDir(context: Context): File =
        File(context.cacheDir, SHARED_CACHE_DIR).apply { mkdirs() }

    /**
     * Shares a [DrueckMich] as a backwards-compatible `.drmch` file from `cacheDir/shared/`.
     */
    fun shareDrueckMich(context: Context, dm: DrueckMich, senderName: String): Boolean {
        return runCatching {
            val (fileName, content) = DrueckMichCodec.encodeLegacyForShare(dm, senderName)
            val file = File(sharedDir(context), fileName)
            file.writeText(content, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(context, AUTHORITY, file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/drmch"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri(fileName, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(intent, context.getString(R.string.share_via))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        }.getOrDefault(false)
    }

    /**
     * Generates a clean, branded notebook-style result card PNG and opens the Android share sheet.
     */
    fun shareResultCard(
        context: Context,
        drueckMichTitle: String,
        action: String,
        personName: String,
        isDarkTheme: Boolean
    ): Boolean {
        return runCatching {
            val bitmap = renderResultCardBitmap(
                drueckMichTitle = drueckMichTitle,
                action = action,
                personName = personName,
                isDarkTheme = isDarkTheme
            )
            val file = File(sharedDir(context), "drueck_mich_ergebnis.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(context, AUTHORITY, file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Du hast „$action“ mit $personName gewählt!")
                clipData = ClipData.newRawUri("Ergebnis", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(intent, context.getString(R.string.share_result_via))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        }.getOrDefault(false)
    }

    private fun renderResultCardBitmap(
        drueckMichTitle: String,
        action: String,
        personName: String,
        isDarkTheme: Boolean
    ): Bitmap {
        val width = 1080
        val height = 760
        val bitmap = createBitmap(width, height)
        val canvas = Canvas(bitmap)

        val bgColor = if (isDarkTheme) "#12161F".toColorInt() else "#FAF9F5".toColorInt()
        val gridColor = if (isDarkTheme) "#232B3A".toColorInt() else "#D6E2F0".toColorInt()
        val marginLineColor = if (isDarkTheme) "#4D2A36".toColorInt() else "#F2B8C6".toColorInt()
        val cardColor = if (isDarkTheme) "#1B2230".toColorInt() else Color.WHITE
        val accentColor = if (isDarkTheme) "#6EA8FE".toColorInt() else "#2B6CB0".toColorInt()
        val textPrimary = if (isDarkTheme) "#F1F5F9".toColorInt() else "#1A202C".toColorInt()
        val textSecondary = if (isDarkTheme) "#94A3B8".toColorInt() else "#4A5568".toColorInt()

        // Paper background
        canvas.drawColor(bgColor)

        // Grid lines
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gridColor
            strokeWidth = 2f
        }
        val step = 48f
        var x = step
        while (x < width) {
            canvas.drawLine(x, 0f, x, height.toFloat(), gridPaint)
            x += step
        }
        var y = step
        while (y < height) {
            canvas.drawLine(0f, y, width.toFloat(), y, gridPaint)
            y += step
        }

        // Notebook margin line
        val marginPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = marginLineColor
            strokeWidth = 3f
        }
        canvas.drawLine(96f, 0f, 96f, height.toFloat(), marginPaint)

        // Center card
        val cardRect = RectF(120f, 110f, width - 120f, height - 110f)
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(if (isDarkTheme) 90 else 30, 0, 0, 0)
        }
        canvas.drawRoundRect(
            RectF(cardRect.left, cardRect.top + 10f, cardRect.right, cardRect.bottom + 10f),
            44f, 44f, shadowPaint
        )
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardColor
        }
        canvas.drawRoundRect(cardRect, 44f, 44f, cardPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(cardRect, 44f, 44f, borderPaint)

        // Header badge
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("DRÜCK MICH • $drueckMichTitle", width / 2f, 200f, headerPaint)

        // Result text
        val resultText = "Du hast „$action“ mit $personName gewählt!"
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 58f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textWidth = (cardRect.width() - 120f).toInt()
        val staticLayout = StaticLayout.Builder
            .obtain(resultText, 0, resultText.length, bodyPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1f)
            .build()

        canvas.withSave {
            val textTop = (height - staticLayout.height) / 2f + 16f
            translate(cardRect.left + 60f, textTop)
            staticLayout.draw(this)
        }

        // Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 30f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Gespielt mit der Drück mich App", width / 2f, cardRect.bottom - 44f, footerPaint)

        return bitmap
    }
}
