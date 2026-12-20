package com.imran.tvos.data.repository

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import com.imran.tvos.data.model.MediaCategory
import com.imran.tvos.data.model.MediaEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Mengimbas fail video, muzik dan gambar sebenar daripada storan dalaman & pemacu USB
 * melalui Android MediaStore. Tiada media palsu dipaparkan.
 */
class MediaRepository(private val context: Context) {

    suspend fun loadLocalMedia(limitPerType: Int = 80): Result<List<MediaEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val results = mutableListOf<MediaEntry>()
                results.addAll(queryVideos(limitPerType))
                results.addAll(queryAudios(limitPerType))
                results.addAll(queryImages(limitPerType))
                results
            }
        }

    private fun queryVideos(limit: Int): List<MediaEntry> = queryCollection(
        uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
        category = MediaCategory.VIDEO,
        includeDuration = true,
        limit = limit
    )

    private fun queryAudios(limit: Int): List<MediaEntry> = queryCollection(
        uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
        category = MediaCategory.AUDIO,
        includeDuration = true,
        limit = limit
    )

    private fun queryImages(limit: Int): List<MediaEntry> = queryCollection(
        uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        category = MediaCategory.IMAGE,
        includeDuration = false,
        limit = limit
    )

    private fun queryCollection(
        uri: Uri,
        category: MediaCategory,
        includeDuration: Boolean,
        limit: Int
    ): List<MediaEntry> {
        val list = mutableListOf<MediaEntry>()
        val projection = mutableListOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATA
        )
        if (includeDuration) {
            projection.add(MediaStore.Video.VideoColumns.DURATION)
        }
        if (category == MediaCategory.VIDEO) {
            projection.add(MediaStore.Video.VideoColumns.WIDTH)
            projection.add(MediaStore.Video.VideoColumns.HEIGHT)
        }

        val sortOrder = "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
        context.contentResolver.query(uri, projection.toTypedArray(), null, null, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndex(MediaStore.MediaColumns._ID)
            val nameCol = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
            val mimeCol = cursor.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
            val sizeCol = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE)
            val dataCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
            val durCol = if (includeDuration) cursor.getColumnIndex(MediaStore.Video.VideoColumns.DURATION) else -1
            val widthCol = if (category == MediaCategory.VIDEO) cursor.getColumnIndex(MediaStore.Video.VideoColumns.WIDTH) else -1
            val heightCol = if (category == MediaCategory.VIDEO) cursor.getColumnIndex(MediaStore.Video.VideoColumns.HEIGHT) else -1

            var count = 0
            while (cursor.moveToNext() && count < limit) {
                val id = if (idCol >= 0) cursor.getLong(idCol) else continue
                val title = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else "Fail Media"
                val mime = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else defaultMime(category)
                val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                val duration = if (durCol >= 0) cursor.getLong(durCol) else 0L
                val width = if (widthCol >= 0) cursor.getInt(widthCol) else 0
                val height = if (heightCol >= 0) cursor.getInt(heightCol) else 0
                val path = if (dataCol >= 0) cursor.getString(dataCol).orEmpty() else ""
                val folder = path.substringBeforeLast('/', "").substringAfterLast('/', "Storan Peranti")
                    .ifBlank { "Storan Peranti" }
                val contentUri = ContentUris.withAppendedId(uri, id)

                list.add(
                    MediaEntry(
                        id = id,
                        title = title.ifBlank { "Fail Media" },
                        category = category,
                        mimeType = mime.ifBlank { defaultMime(category) },
                        sizeBytes = size,
                        durationMs = duration,
                        contentUri = contentUri,
                        folderLabel = folder,
                        width = width,
                        height = height
                    )
                )
                count++
            }
        }
        return list
    }

    fun openMedia(entry: MediaEntry): Result<Unit> = runCatching {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(entry.contentUri, entry.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openMediaWithChooser(entry: MediaEntry): Result<Unit> = runCatching {
        val baseIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(entry.contentUri, entry.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(baseIntent, "Pilih Pemain Video 4K / HD").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }

    private fun defaultMime(category: MediaCategory): String = when (category) {
        MediaCategory.VIDEO -> "video/*"
        MediaCategory.AUDIO -> "audio/*"
        MediaCategory.IMAGE -> "image/*"
        MediaCategory.ALL -> "*/*"
    }
}
