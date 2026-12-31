package com.zeyad.saati

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File

/** ملف PDF اتحفظ، ومعاه الـ Uri اللي نفتحه أو نشاركه بيه. */
data class SavedPdf(val uri: Uri, val name: String, val shown: String)

object PdfSaver {

    fun authority(ctx: Context): String = ctx.packageName + ".fileprovider"

    /**
     * بيحفظ الملف في التنزيلات زي الأول، وبيرجّع Uri صالح للفتح والمشاركة.
     * من أندرويد 10: MediaStore. قبل كده: مجلد التطبيق على الكارت + FileProvider.
     */
    fun save(ctx: Context, bytes: ByteArray, name: String): SavedPdf? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues()
                values.put(MediaStore.Downloads.DISPLAY_NAME, name)
                values.put(MediaStore.Downloads.MIME_TYPE, PdfShare.MIME)
                values.put(MediaStore.Downloads.IS_PENDING, 1)
                val resolver = ctx.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri == null) {
                    null
                } else {
                    resolver.openOutputStream(uri)?.use { it.write(bytes) }
                    val done = ContentValues()
                    done.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, done, null, null)
                    SavedPdf(uri, name, name)
                }
            } else {
                val dir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: ctx.filesDir
                val f = File(dir, name)
                f.writeBytes(bytes)
                val uri = FileProvider.getUriForFile(ctx, authority(ctx), f)
                SavedPdf(uri, name, f.absolutePath)
            }
        } catch (e: Exception) {
            null
        }
    }
}
