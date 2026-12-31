package com.zeyad.saati

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/** فتح الملف اللي اتنزّل، ومشاركته من قائمة المشاركة بتاعة أندرويد. */
object PdfShare {

    const val MIME = "application/pdf"

    /** نسخة في الكاش عشان المشاركة تعدي بـ FileProvider من غير ما ننزّل حاجة. */
    fun cache(ctx: Context, bytes: ByteArray, name: String): SavedPdf? {
        return try {
            val dir = File(ctx.cacheDir, "pdf")
            if (!dir.exists()) dir.mkdirs()
            val f = File(dir, name)
            f.writeBytes(bytes)
            val uri = FileProvider.getUriForFile(ctx, PdfSaver.authority(ctx), f)
            SavedPdf(uri, name, f.absolutePath)
        } catch (e: Exception) {
            null
        }
    }

    /** بيفتح الملف بقارئ الـ PDF اللي على الموبايل. بيرجّع false لو مفيش قارئ. */
    fun open(ctx: Context, saved: SavedPdf): Boolean {
        return try {
            val i = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(saved.uri, MIME)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(i)
            true
        } catch (e: Exception) {
            false
        }
    }

    /** قائمة المشاركة: واتساب، تليجرام، إيميل، أي حاجة. */
    fun share(ctx: Context, saved: SavedPdf): Boolean {
        return try {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = MIME
                putExtra(Intent.EXTRA_STREAM, saved.uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(send, L("شارك ملف الشهر", "Share the month file")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(chooser)
            true
        } catch (e: Exception) {
            false
        }
    }
}
