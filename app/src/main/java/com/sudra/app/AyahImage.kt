package com.sudra.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import java.io.File
import java.io.FileOutputStream

/** توليد بطاقة صورة فخمة للآية للمشاركة: خلفية كحلية متدرجة بإطار ذهبي مزدوج ونص قرآني أميري. */
object AyahImageCard {
    fun render(context: Context, ayahText: String, surahName: String, ayahNum: Int): File {
        val w = 1080
        val h = 1440
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val bg = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(0xFF0C1A2E.toInt(), 0xFF16273F.toInt()), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        val glow = Paint().apply {
            shader = RadialGradient(w / 2f, h * 0.42f, w * 0.8f, intArrayOf(0x2AE4B23E, 0x000C1A2E), null, Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), glow)

        val border = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 4f; color = 0x66E4B23E.toInt() }
        val inset = 46f
        c.drawRoundRect(RectF(inset, inset, w - inset, h - inset), 28f, 28f, border)
        val border2 = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = 0x33E4B23E.toInt() }
        val inset2 = inset + 14f
        c.drawRoundRect(RectF(inset2, inset2, w - inset2, h - inset2), 22f, 22f, border2)

        val quranType = ResourcesCompat.getFont(context, R.font.amiriquran) ?: Typeface.SERIF
        val cairoType = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.SANS_SERIF

        val textW = (w - 2 * (inset2 + 60f)).toInt()
        val tp = TextPaint().apply {
            isAntiAlias = true
            typeface = quranType
            textSize = 46f
            color = 0xFFEAE2D0.toInt()
            textAlign = Paint.Align.CENTER
        }
        val full = "﴿$ayahText﴾"
        val sl = StaticLayout.Builder.obtain(full, 0, full.length, tp, textW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, 1.55f)
            .build()

        val footerPaint = TextPaint().apply { isAntiAlias = true; typeface = cairoType; textSize = 30f; color = 0xFFE4B23E.toInt(); textAlign = Paint.Align.CENTER }
        val brand = TextPaint().apply { isAntiAlias = true; typeface = cairoType; textSize = 24f; color = 0x992ED0BE.toInt(); textAlign = Paint.Align.CENTER }
        val footer = "سورة $surahName · الآية ${arNum(ayahNum)}"

        val y = (h - sl.height - 230f) / 2f
        c.save()
        c.translate((w - textW) / 2f, y)
        sl.draw(c)
        c.restore()

        val fy = y + sl.height + 70f
        val div = Paint().apply { strokeWidth = 2f; color = 0x55E4B23E.toInt() }
        c.drawLine(w / 2f - 120f, fy + 30f, w / 2f + 120f, fy + 30f, div)
        c.drawText(footer, w / 2f, fy, footerPaint)
        c.drawText("سُدرة", w / 2f, fy + 70f, brand)

        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val f = File(dir, "ayah_" + surahName.trim() + "_" + ayahNum + ".png")
        FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return f
    }
}
