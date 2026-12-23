package com.semyqofu.exprule.data.download

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.semyqofu.exprule.data.model.MediaType
import com.semyqofu.exprule.data.model.Rule34Post
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

data class DownloadOutcome(
    val uri: Uri?,
    val fileName: String,
    val mimeType: String
)

class MediaDownloader(
    private val context: Context,
    private val okHttpClient: OkHttpClient
) {
    suspend fun downloadPost(
        post: Rule34Post,
        onProgress: (Float) -> Unit = {}
    ): Result<DownloadOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val url = post.fileUrl.ifBlank { post.sampleUrl.ifBlank { post.previewUrl } }
            if (url.isBlank()) throw IOException("Нет ссылки на файл")

            val ext = post.fileExtension
            val mime = mimeTypeForExtension(ext)
            val fileName = "exprule_${post.id}.$ext"
            val isVideo = post.mediaType == MediaType.VIDEO

            val request = Request.Builder().url(url).get().build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                val body = response.body ?: throw IOException("Пустой ответ сервера")
                val totalBytes = body.contentLength()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val collection = if (isVideo) {
                        MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    } else {
                        MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    }
                    val relativePath = if (isVideo) {
                        "${Environment.DIRECTORY_MOVIES}/Exprule"
                    } else {
                        "${Environment.DIRECTORY_PICTURES}/Exprule"
                    }
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, mime)
                        put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(collection, values)
                        ?: throw IOException("Не удалось создать запись в галерее")

                    try {
                        resolver.openOutputStream(uri)?.use { out ->
                            copyWithProgress(body.byteStream(), out, totalBytes, onProgress)
                        } ?: throw IOException("Не удалось открыть поток записи")

                        val doneValues = ContentValues().apply {
                            put(MediaStore.MediaColumns.IS_PENDING, 0)
                        }
                        resolver.update(uri, doneValues, null, null)
                        DownloadOutcome(uri = uri, fileName = fileName, mimeType = mime)
                    } catch (e: Throwable) {
                        resolver.delete(uri, null, null)
                        throw e
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val rootDir = Environment.getExternalStoragePublicDirectory(
                        if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
                    )
                    val targetDir = File(rootDir, "Exprule").apply { mkdirs() }
                    val targetFile = File(targetDir, fileName)
                    FileOutputStream(targetFile).use { out ->
                        copyWithProgress(body.byteStream(), out, totalBytes, onProgress)
                    }
                    MediaScannerConnection.scanFile(
                        context,
                        arrayOf(targetFile.absolutePath),
                        arrayOf(mime),
                        null
                    )
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        targetFile
                    )
                    DownloadOutcome(uri = uri, fileName = fileName, mimeType = mime)
                }
            }
        }
    }

    suspend fun downloadToShareCache(post: Rule34Post): Result<Pair<Uri, String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = post.fileUrl.ifBlank { post.sampleUrl.ifBlank { post.previewUrl } }
                val ext = post.fileExtension
                val mime = mimeTypeForExtension(ext)
                val shareDir = File(context.cacheDir, "shared").apply { mkdirs() }
                val outFile = File(shareDir, "exprule_${post.id}.$ext")

                if (!outFile.exists() || outFile.length() == 0L) {
                    val request = Request.Builder().url(url).get().build()
                    okHttpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                        val body = response.body ?: throw IOException("Пустой ответ")
                        FileOutputStream(outFile).use { out ->
                            body.byteStream().copyTo(out)
                        }
                    }
                }

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )
                uri to mime
            }
        }

    private fun copyWithProgress(
        input: java.io.InputStream,
        output: java.io.OutputStream,
        totalBytes: Long,
        onProgress: (Float) -> Unit
    ) {
        val buffer = ByteArray(16 * 1024)
        var downloaded = 0L
        var read: Int
        while (input.read(buffer).also { read = it } != -1) {
            output.write(buffer, 0, read)
            downloaded += read
            if (totalBytes > 0L) {
                onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
            }
        }
        output.flush()
        onProgress(1f)
    }

    private fun mimeTypeForExtension(ext: String): String = when (ext.lowercase()) {
        "png" -> "image/png"
        "gif" -> "image/gif"
        "webp" -> "image/webp"
        "mp4", "m4v" -> "video/mp4"
        "webm" -> "video/webm"
        else -> "image/jpeg"
    }
}
