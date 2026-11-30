package com.quotebrowser.app.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface

/**
 * v1.92: renders the shareable "Year in Quotes" recap card as a bitmap —
 * a pure Canvas draw (no composable capture), in the same spirit as the
 * sticker renderer. Portrait 1080x1350, deep teal with white type, and
 * the standing export footer bottom-right.
 */
object YearCardRenderer {

    fun render(
        year: Int,
        statLines: List<Pair<String, String>>,
        footer: String = "www.Quote404.com"
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(0x0F, 0x76, 0x6E))

        val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val soft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, 255, 255, 255)
        }

        // Header.
        white.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        white.textSize = 92f
        white.textAlign = Paint.Align.LEFT
        canvas.drawText("My $year", 80f, 190f, white)
        canvas.drawText("in Quotes", 80f, 300f, white)

        soft.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        soft.textSize = 40f
        canvas.drawText("Quote404 reading recap", 82f, 380f, soft)

        // Divider.
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(120, 255, 255, 255)
        }
        canvas.drawRect(RectF(80f, 430f, width - 80f, 436f), line)

        // Stat rows: big value, small label under it.
        var y = 580f
        for ((value, label) in statLines.take(5)) {
            white.textSize = 84f
            canvas.drawText(value, 80f, y, white)
            soft.textSize = 38f
            canvas.drawText(label, 82f, y + 58f, soft)
            y += 168f
            if (y > height - 220f) break
        }

        // Footer, bottom-right (standing export rule).
        white.textSize = 40f
        white.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        white.textAlign = Paint.Align.RIGHT
        canvas.drawText(footer, width - 60f, height - 56f, white)
        return bmp
    }
}
