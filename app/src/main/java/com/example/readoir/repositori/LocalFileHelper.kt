package com.example.readoir.repositori

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream

data class LocalAttachmentInfo(
    val file: File,
    val fileName: String,
    val exists: Boolean,
    val isImage: Boolean,
    val isTextFile: Boolean,
    val sizeKb: Long
)

object LocalFileHelper {

    private const val ATTACHMENTS_DIR = "journal_attachments"
    private const val MAX_FILE_SIZE_BYTES = 10L * 1024L * 1024L
    private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp")
    private val TEXT_EXTENSIONS = setOf("txt", "md", "csv", "log")

    fun copyUriToInternalStorage(context: Context, sourceUri: Uri): Result<String> {
        return try {
            val contentResolver = context.contentResolver
            val reportedSize = queryFileSize(context, sourceUri)
            if (reportedSize != null && reportedSize > MAX_FILE_SIZE_BYTES) {
                return Result.failure(Exception("Ukuran file lampiran maksimal 10 MB"))
            }

            val originalName = queryDisplayName(context, sourceUri)
            val mimeType = contentResolver.getType(sourceUri)
            val extFromMime = mimeType?.let {
                MimeTypeMap.getSingleton().getExtensionFromMimeType(it)
            }

            val cleanBaseName = (originalName ?: "lampiran")
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .take(80)

            val finalFileName = if (cleanBaseName.contains('.') || extFromMime.isNullOrBlank()) {
                "jrn_${System.currentTimeMillis()}_$cleanBaseName"
            } else {
                "jrn_${System.currentTimeMillis()}_${cleanBaseName}.$extFromMime"
            }

            val targetDir = File(context.filesDir, ATTACHMENTS_DIR)
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }

            val destFile = File(targetDir, finalFileName)
            val inputStream = contentResolver.openInputStream(sourceUri)
                ?: return Result.failure(Exception("Gagal membaca file yang dipilih"))

            var totalCopied = 0L
            inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(8 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        totalCopied += read
                        if (totalCopied > MAX_FILE_SIZE_BYTES) {
                            output.close()
                            destFile.delete()
                            return Result.failure(Exception("Ukuran file lampiran maksimal 10 MB"))
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }

            Result.success(destFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menyimpan file ke penyimpanan lokal"))
        }
    }

    fun deleteLocalFile(filePath: String?) {
        if (filePath.isNullOrBlank()) return
        runCatching {
            val file = File(filePath)
            if (file.exists() && file.isFile) {
                file.delete()
            }
        }
    }

    fun getAttachmentInfo(filePath: String?): LocalAttachmentInfo? {
        if (filePath.isNullOrBlank()) return null
        val file = File(filePath)
        val rawName = file.name.replace(Regex("^jrn_\\d+_"), "")
        val ext = file.extension.lowercase()
        val exists = file.exists() && file.isFile
        val sizeKb = if (exists) (file.length() / 1024L).coerceAtLeast(1L) else 0L
        return LocalAttachmentInfo(
            file = file,
            fileName = rawName.ifBlank { file.name },
            exists = exists,
            isImage = ext in IMAGE_EXTENSIONS,
            isTextFile = ext in TEXT_EXTENSIONS,
            sizeKb = sizeKb
        )
    }

    fun readTextPreview(file: File, maxChars: Int = 800): String? {
        return runCatching {
            if (!file.exists() || !file.isFile) return null
            val content = file.readText()
            if (content.length > maxChars) content.take(maxChars) + "..." else content
        }.getOrNull()
    }

    fun queryDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull()
    }

    private fun queryFileSize(context: Context, uri: Uri): Long? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (idx >= 0 && !cursor.isNull(idx)) cursor.getLong(idx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull()
    }
}
