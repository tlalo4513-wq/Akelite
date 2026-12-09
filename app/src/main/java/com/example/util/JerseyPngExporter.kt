package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.CollarType
import com.example.data.model.JerseyDesign
import com.example.data.model.JerseyPattern
import com.example.data.model.JerseyViewSide
import com.example.data.model.SleeveTrimType
import com.example.data.model.SponsorStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object JerseyPngExporter {

    suspend fun renderEditorialSpecBitmap(design: JerseyDesign): Bitmap = withContext(Dispatchers.Default) {
        val width = 1600
        val height = 1040
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Quiet Luxury Matte Charcoal editorial sheet
        canvas.drawColor(Color.parseColor("#0A0A0A"))

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#262626")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRect(36f, 36f, width - 36f, height - 36f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FAFAFA")
            textSize = 42f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E8E93")
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            letterSpacing = 0.12f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E8E93")
            textSize = 20f
            letterSpacing = 0.15f
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("ATELIER KIT  //  BESPOKE SPECIFICATION", 76f, 108f, subtitlePaint)
        canvas.drawText(design.title.uppercase(), 76f, 162f, titlePaint)

        val pricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FAFAFA")
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("$${design.unitPriceUsd} USD", width - 76f, 160f, pricePaint)
        canvas.drawLine(76f, 198f, width - 76f, 198f, borderPaint)

        // Draw Front & Back side by side
        drawNativeJersey(canvas, design, JerseyViewSide.FRONT, RectF(100f, 230f, 760f, 840f))
        drawNativeJersey(canvas, design, JerseyViewSide.BACK, RectF(840f, 230f, 1500f, 840f))

        canvas.drawText("VISTA FRONTAL", 430f, 886f, labelPaint)
        canvas.drawText("VISTA TRASERA", 1170f, 886f, labelPaint)

        // Footer technical summary + color swatches
        canvas.drawLine(76f, 922f, width - 76f, 922f, borderPaint)
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B8B8BD")
            textSize = 20f
        }
        canvas.drawText(
            "${design.category.labelEs.uppercase()}  ·  ${design.cut.labelEs.uppercase()}  ·  TALLA ${design.size.label}  ·  ${design.pattern.labelEs.uppercase()}",
            76f,
            972f,
            footerPaint
        )

        // 4 color dots on right
        val swatchColors = listOf(
            design.baseColorHex.toInt(),
            design.detailColorHex.toInt(),
            design.collarColorHex.toInt(),
            design.cuffColorHex.toInt()
        )
        swatchColors.forEachIndexed { idx, argb ->
            val cx = width - 220f + idx * 42f
            val cy = 965f
            val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = argb }
            canvas.drawCircle(cx, cy, 13f, fillP)
            canvas.drawCircle(cx, cy, 13f, borderPaint)
        }

        bitmap
    }

    private fun drawNativeJersey(
        canvas: Canvas,
        design: JerseyDesign,
        side: JerseyViewSide,
        bounds: RectF
    ) {
        val cx = bounds.centerX()
        val w = bounds.width() * 0.56f
        val h = bounds.height() * 0.90f
        val topY = bounds.top + bounds.height() * 0.05f
        val waistHalf = w * 0.46f
        val shoulderHalf = w * 0.50f
        val sleeveEnd = w * 0.88f
        val sleeveDrop = h * 0.34f
        val collarHalf = w * 0.185f
        val neckDrop = when {
            side == JerseyViewSide.BACK -> h * 0.045f
            design.collar == CollarType.V_NECK -> h * 0.115f
            design.collar == CollarType.F1_TECHNICAL -> h * 0.06f
            else -> h * 0.085f
        }

        val path = Path().apply {
            moveTo(cx - collarHalf, topY)
            if (side == JerseyViewSide.FRONT && design.collar == CollarType.V_NECK) {
                lineTo(cx, topY + neckDrop)
                lineTo(cx + collarHalf, topY)
            } else {
                quadTo(cx, topY + neckDrop, cx + collarHalf, topY)
            }
            lineTo(cx + shoulderHalf, topY + h * 0.065f)
            lineTo(cx + sleeveEnd, topY + h * 0.25f)
            lineTo(cx + sleeveEnd * 0.86f, topY + sleeveDrop)
            lineTo(cx + shoulderHalf * 0.94f, topY + sleeveDrop * 0.88f)
            quadTo(cx + waistHalf * 0.95f, topY + h * 0.62f, cx + waistHalf, topY + h)
            quadTo(cx, topY + h * 1.015f, cx - waistHalf, topY + h)
            quadTo(cx - waistHalf * 0.95f, topY + h * 0.62f, cx - shoulderHalf * 0.94f, topY + sleeveDrop * 0.88f)
            lineTo(cx - sleeveEnd * 0.86f, topY + sleeveDrop)
            lineTo(cx - sleeveEnd, topY + h * 0.25f)
            lineTo(cx - shoulderHalf, topY + h * 0.065f)
            close()
        }

        val baseInt = design.baseColorHex.toInt()
        val detailInt = design.detailColorHex.toInt()
        val collarInt = design.collarColorHex.toInt()
        val cuffInt = design.cuffColorHex.toInt()

        canvas.save()
        canvas.clipPath(path)

        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = baseInt }
        canvas.drawRect(bounds, basePaint)

        val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = detailInt }
        when (design.pattern) {
            JerseyPattern.HALF_AND_HALF -> {
                canvas.drawRect(cx, topY - 20f, bounds.right, topY + h + 20f, detailPaint)
            }
            JerseyPattern.SOFT_GRADIENT -> {
                val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        cx, topY, cx, topY + h,
                        intArrayOf(baseInt, baseInt, detailInt),
                        floatArrayOf(0f, 0.52f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(bounds, gradPaint)
            }
            JerseyPattern.SUBTLE_STRIPES -> {
                val stripeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = detailInt
                    alpha = 40
                }
                val sw = w * 0.065f
                val span = w * 0.88f
                val step = span / 6f
                for (i in 0..6) {
                    val sx = cx - span / 2f + i * step
                    canvas.drawRect(sx - sw / 2f, topY, sx + sw / 2f, topY + h + 10f, stripeP)
                }
            }
            JerseyPattern.CHEVRON -> {
                val cy = topY + h * 0.30f
                val bh = h * 0.11f
                val chev = Path().apply {
                    moveTo(cx - sleeveEnd, cy - h * 0.08f)
                    lineTo(cx, cy + h * 0.09f)
                    lineTo(cx + sleeveEnd, cy - h * 0.08f)
                    lineTo(cx + sleeveEnd, cy - h * 0.08f + bh)
                    lineTo(cx, cy + h * 0.09f + bh)
                    lineTo(cx - sleeveEnd, cy - h * 0.08f + bh)
                    close()
                }
                canvas.drawPath(chev, detailPaint)
            }
            JerseyPattern.F1_AERO_PANELS -> {
                val panelP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = detailInt
                    alpha = 215
                }
                canvas.drawRect(cx - waistHalf - 20f, topY + sleeveDrop * 0.85f, cx - waistHalf * 0.72f, topY + h + 10f, panelP)
                canvas.drawRect(cx + waistHalf * 0.72f, topY + sleeveDrop * 0.85f, cx + waistHalf + 20f, topY + h + 10f, panelP)
            }
            JerseyPattern.SOLID -> Unit
        }

        if (design.sleeveTrim != SleeveTrimType.MINIMAL) {
            val cuffPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = cuffInt
                strokeWidth = if (design.sleeveTrim == SleeveTrimType.CONTRAST_CUFF) 16f else 8f
            }
            canvas.drawLine(cx - sleeveEnd, topY + h * 0.245f, cx - sleeveEnd * 0.86f, topY + sleeveDrop, cuffPaint)
            canvas.drawLine(cx + sleeveEnd, topY + h * 0.245f, cx + sleeveEnd * 0.86f, topY + sleeveDrop, cuffPaint)
        }

        canvas.restore()

        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#555558")
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
        }
        canvas.drawPath(path, outlinePaint)

        // Collar stroke
        val collarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = collarInt
            style = Paint.Style.STROKE
            strokeWidth = 10f
            strokeCap = Paint.Cap.ROUND
        }
        val collarArc = Path().apply {
            moveTo(cx - collarHalf, topY)
            if (side == JerseyViewSide.FRONT && design.collar == CollarType.V_NECK) {
                lineTo(cx, topY + neckDrop)
                lineTo(cx + collarHalf, topY)
            } else {
                quadTo(cx, topY + neckDrop, cx + collarHalf, topY)
            }
        }
        canvas.drawPath(collarArc, collarPaint)

        val lum = (0.299 * Color.red(baseInt) + 0.587 * Color.green(baseInt) + 0.114 * Color.blue(baseInt)) / 255.0
        val inkColor = if (lum > 0.52) Color.parseColor("#121212") else Color.parseColor("#FAFAFA")

        if (side == JerseyViewSide.FRONT) {
            if (design.sponsorStyle != SponsorStyle.NONE && design.sponsorText.isNotBlank()) {
                val spPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkColor
                    textSize = 26f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    letterSpacing = 0.2f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(design.sponsorText.uppercase(), cx, topY + h * 0.46f, spPaint)
            }
        } else {
            if (design.playerName.isNotBlank()) {
                val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkColor
                    textSize = 30f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    letterSpacing = 0.18f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(design.playerName.uppercase(), cx, topY + h * 0.26f, namePaint)
            }
            if (design.playerNumber.isNotBlank()) {
                val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkColor
                    textSize = 128f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(design.playerNumber, cx, topY + h * 0.56f, numPaint)
            }
        }
    }

    suspend fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileNameBase: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeName = fileNameBase.lowercase()
                    .replace(Regex("[^a-z0-9]+"), "_")
                    .trim('_')
                    .ifBlank { "atelier_kit" }
                val fileName = "${safeName}_${System.currentTimeMillis()}.png"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AtelierKit")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("No se pudo crear el archivo en MediaStore.")
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    } ?: error("No se pudo abrir el flujo de salida.")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    uri
                } else {
                    // Fallback to cache FileProvider URI on API < 29 (zero storage permissions)
                    createShareablePngUri(context, bitmap, fileName)
                }
            }
        }

    suspend fun createShareablePngUri(
        context: Context,
        bitmap: Bitmap,
        fileName: String = "atelier_kit_${System.currentTimeMillis()}.png"
    ): Uri = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun launchShareSheet(context: Context, uri: Uri, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Atelier Kit — $title")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir diseño"))
    }
}
