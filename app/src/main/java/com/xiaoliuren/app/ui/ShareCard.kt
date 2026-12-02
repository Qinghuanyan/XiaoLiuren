package com.xiaoliuren.app.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.xiaoliuren.app.core.Divination
import com.xiaoliuren.app.core.Omen
import com.xiaoliuren.app.core.Palace
import com.xiaoliuren.app.core.Palaces
import com.xiaoliuren.app.core.Reader
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 生成竖版分享长图（1080×1620）并拉起系统分享 */
object ShareCard {

    private const val W = 1080
    private const val H = 1520
    private const val PAD = 72f

    private const val INK = 0xFF0E0B08.toInt()
    private const val SURFACE = 0xFF171310.toInt()
    private const val RAISED = 0xFF221C17.toInt()
    private const val GOLD = 0xFFD9A441.toInt()
    private const val GOLD_SOFT = 0xFF8C6B3F.toInt()
    private const val RICE = 0xFFEDE3D0.toInt()
    private const val MUTED = 0xFFB8AC99.toInt()
    private const val BAD = 0xFFC4614C.toInt()
    private const val MIXED = 0xFF8E9B6B.toInt()

    /** 三指三节：列 = 食指/中指/无名指，行 = 远节/中节/近节 */
    private val GRID = listOf(
        listOf(1, 2, 6),
        listOf(0, 5, 3),
        listOf(7, 4, 8),
    )
    private val FINGERS = listOf("食指", "中指", "无名指")

    fun share(context: Context, note: String, div: Divination) {
        val bitmap = render(note, div)
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "xiaoliuren_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, buildText(note, div))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "分享这一课"))
    }

    private fun buildText(note: String, r: Divination): String = buildString {
        appendLine("九宫小六壬 · $note")
        listOf("月" to r.monthPalace, "日" to r.dayPalace, "时" to r.hourPalace).forEach { (pos, p) ->
            appendLine("${pos}宫 ${p.name}（${p.element}·${p.direction}）${p.brief}")
        }
    }

    private fun render(note: String, r: Divination): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(INK)

        val title = paint(76f, RICE, bold = true).apply { color = GOLD }
        val sub = paint(30f, MUTED)
        val small = paint(28f, MUTED)
        val body = paint(34f, RICE)

        c.drawText("九宫小六壬", PAD, 150f, title)
        c.drawText("掌诀九宫 · 月日时三数起课", PAD, 208f, sub)
        c.drawText(note, PAD, 272f, body)

        // 掌诀九宫
        val cellW = (W - PAD * 2 - 36f) / 3f
        val cellH = 196f
        val top = 330f
        val roles = mapOf(r.monthIndex to "月", r.dayIndex to "日", r.hourIndex to "时")

        FINGERS.forEachIndexed { col, name ->
            val x = PAD + col * (cellW + 18f)
            c.drawText(name, x + cellW / 2 - 32f, top - 16f, small)
        }

        GRID.forEachIndexed { row, cols ->
            cols.forEachIndexed { col, idx ->
                val palace = Palaces.of(idx)
                val role = roles[idx]
                val left = PAD + col * (cellW + 18f)
                val cellTop = top + row * (cellH + 18f)
                val rect = RectF(left, cellTop, left + cellW, cellTop + cellH)

                val fill = if (role != null) GOLD else SURFACE
                c.drawRoundRect(rect, 24f, 24f, paint(0f, fill).apply { style = Paint.Style.FILL })
                if (role == null) {
                    c.drawRoundRect(rect, 24f, 24f, paint(2f, 0x668C6B3F))
                }

                val namePaint = paint(46f, if (role != null) INK else RICE, bold = role != null)
                c.drawText(palace.name, left + cellW / 2 - namePaint.measureText(palace.name) / 2, cellTop + 92f, namePaint)
                val metaPaint = paint(24f, if (role != null) 0xCC0E0B08.toInt() else MUTED)
                val meta = "${palace.element} · ${segmentLabel(row)}"
                c.drawText(meta, left + cellW / 2 - metaPaint.measureText(meta) / 2, cellTop + 140f, metaPaint)

                if (role != null) {
                    val badge = paint(22f, GOLD, bold = true)
                    val bw = badge.measureText(role) + 24f
                    val br = RectF(left + cellW - bw - 12f, cellTop + 12f, left + cellW - 12f, cellTop + 46f)
                    c.drawRoundRect(br, 10f, 10f, paint(0f, INK))
                    c.drawText(role, br.left + 12f, br.top + 25f, badge)
                }
            }
        }

        // 三宫断语
        var y = top + 3 * (cellH + 18f) + 56f
        listOf("月宫" to r.monthPalace, "日宫" to r.dayPalace, "时宫" to r.hourPalace).forEach { (pos, p) ->
            val color = omenColor(p.omen)
            c.drawRoundRect(RectF(PAD, y - 34f, PAD + 6f, y + 34f), 3f, 3f, paint(0f, color))
            c.drawText(pos, PAD + 24f, y - 4f, small)
            val namePaint = paint(44f, color, bold = true)
            c.drawText(p.name, PAD + 24f + 90f, y + 6f, namePaint)
            c.drawText("${p.element} · ${p.direction}", W - PAD - 160f, y - 4f, small)
            c.drawText(p.finger + "·" + p.segment, W - PAD - 160f, y + 28f, small)
            c.drawText(p.brief, PAD + 24f, y + 42f, paint(26f, MUTED))
            y += 108f
        }

        val reading = Reader.read(r)
        c.drawText("断语 · " + reading.summary, PAD, y + 6f, paint(34f, GOLD, bold = true))
        c.drawText(reading.timing, PAD, y + 44f, paint(22f, MUTED))

        val footer = paint(22f, GOLD_SOFT)
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(Date())
        c.drawText("起课于 $stamp · 九宫小六壬 v1.0.0", PAD, H - 44f, footer)

        return bmp
    }

    private fun segmentLabel(row: Int) = when (row) {
        0 -> "远"
        1 -> "中"
        else -> "近"
    }

    private fun omenColor(omen: Omen) = when (omen) {
        Omen.AUSPICIOUS -> GOLD
        Omen.INAUSPICIOUS -> BAD
        Omen.MIXED -> MIXED
    }

    private fun paint(size: Float, color: Int, bold: Boolean = false) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.color = color
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

    private fun blend(base: Int, overlay: Int, ratio: Float): Int {
        val br = Color.red(base); val bg = Color.green(base); val bb = Color.blue(base)
        val or = Color.red(overlay); val og = Color.green(overlay); val ob = Color.blue(overlay)
        return Color.rgb(
            (br + (or - br) * ratio).toInt(),
            (bg + (og - bg) * ratio).toInt(),
            (bb + (ob - bb) * ratio).toInt(),
        )
    }
}
