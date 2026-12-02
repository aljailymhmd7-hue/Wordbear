package com.example.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.model.BearStage
import java.io.File
import java.io.FileOutputStream

object MilestoneShareHelper {

  fun shareMilestone(
    context: Context,
    totalLevelsCompleted: Int,
    bearStage: BearStage,
    streakDays: Int,
    message: String,
  ) {
    val file = renderMilestoneCard(context, totalLevelsCompleted, bearStage, streakDays, message)
    val shareText =
      "🐻🍯 $message My little star reached ${bearStage.displayName} (Level $totalLevelsCompleted/500) with a $streakDays-day honey streak in WordBear!"

    val intent = Intent(Intent.ACTION_SEND).apply {
      putExtra(Intent.EXTRA_TEXT, shareText)
      if (file != null) {
        val uri = FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          file,
        )
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      } else {
        type = "text/plain"
      }
    }

    val chooser = Intent.createChooser(intent, "Share Bear Achievement").apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
  }

  private fun renderMilestoneCard(
    context: Context,
    totalLevelsCompleted: Int,
    bearStage: BearStage,
    streakDays: Int,
    message: String,
  ): File? {
    return try {
      val size = 960
      val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)

      // Cream background
      canvas.drawColor(Color.parseColor("#FFF8E7"))

      // Golden border frame
      val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD93D")
        style = Paint.Style.STROKE
        strokeWidth = 28f
      }
      canvas.drawRoundRect(RectF(24f, 24f, size - 24f, size - 24f), 64f, 64f, borderPaint)

      // Top golden pill header
      val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFA500")
      }
      canvas.drawRoundRect(RectF(120f, 64f, size - 120f, 152f), 44f, 44f, headerPaint)

      val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 44f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText("WordBear Milestone!", size / 2f, 123f, titlePaint)

      // Bear illustration
      val bearRaw = BitmapFactory.decodeResource(context.resources, bearStage.drawableRes)
      if (bearRaw != null) {
        val bearRect = RectF(260f, 185f, 700f, 625f)
        val circleBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#FFF1D0")
        }
        canvas.drawCircle(size / 2f, 405f, 235f, circleBgPaint)
        canvas.drawBitmap(bearRaw, null, bearRect, null)
        bearRaw.recycle()
      }

      // Achievement copy
      val mainTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C4033")
        textSize = 42f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText(message, size / 2f, 705f, mainTextPaint)

      val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8B4513")
        textSize = 34f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText(
        "${bearStage.displayName} • $totalLevelsCompleted/500 Levels • $streakDays-Day Streak",
        size / 2f,
        772f,
        subTextPaint,
      )

      val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8C6B5D")
        textSize = 26f
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText("WordBear • 5 Games in 1 • Safe & Ad-Free", size / 2f, 865f, footerPaint)

      val dir = File(context.cacheDir, "milestones").apply { mkdirs() }
      val outFile = File(dir, "wordbear_milestone.png")
      FileOutputStream(outFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
      }
      bitmap.recycle()
      outFile
    } catch (_: Throwable) {
      null
    }
  }
}
