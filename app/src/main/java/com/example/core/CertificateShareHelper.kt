package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object CertificateShareHelper {

    fun generateCertificateBitmap(
        learnerName: String,
        title: String,
        subtitleGu: String,
        badgeLabel: String,
        dateLabel: String
    ): Bitmap {
        val width = 1080
        val height = 720
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // Rich teal background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#0D7F6B"), Color.parseColor("#084F43")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Inner cream card
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFDF7") }
        val cardRect = RectF(44f, 44f, width - 44f, height - 44f)
        canvas.drawRoundRect(cardRect, 36f, 36f, cardPaint)

        // Gold ornate border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor("#D99A1E")
        }
        canvas.drawRoundRect(RectF(62f, 62f, width - 62f, height - 62f), 26f, 26f, borderPaint)

        // Text helpers
        val center = width / 2f
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.parseColor("#0E8A73")
            letterSpacing = 0.12f
        }
        canvas.drawText("ENGLISH YATRA • અંગ્રેજી યાત્રા", center, 138f, brandPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 48f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            color = Color.parseColor("#18302B")
        }
        canvas.drawText(title, center, 224f, titlePaint)

        val presentedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 24f
            color = Color.parseColor("#546B65")
        }
        canvas.drawText("PROUDLY AWARDED TO", center, 290f, presentedPaint)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 58f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.parseColor("#0E8A73")
        }
        canvas.drawText(learnerName.ifBlank { "English Yatra Learner" }, center, 368f, namePaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 3f
            color = Color.parseColor("#E0A82E")
        }
        canvas.drawLine(center - 240f, 392f, center + 240f, 392f, linePaint)

        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF2CC") }
        canvas.drawRoundRect(RectF(center - 210f, 424f, center + 210f, 488f), 32f, 32f, badgeBgPaint)
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.parseColor("#8A5B00")
        }
        canvas.drawText(badgeLabel, center, 466f, badgeTextPaint)

        val guPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 28f
            color = Color.parseColor("#354C47")
        }
        canvas.drawText(subtitleGu, center, 548f, guPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 22f
            color = Color.parseColor("#6B7F7A")
        }
        canvas.drawText("Issued on $dateLabel • Keep learning every day!", center, 616f, footerPaint)

        return bmp
    }

    fun shareBitmap(context: Context, bitmap: Bitmap, fileName: String, shareText: String) {
        try {
            val dir = File(context.cacheDir, "certificates").apply { mkdirs() }
            val file = File(dir, "$fileName.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share your achievement")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e("CertificateShare", "Failed to share certificate", e)
        }
    }
}
