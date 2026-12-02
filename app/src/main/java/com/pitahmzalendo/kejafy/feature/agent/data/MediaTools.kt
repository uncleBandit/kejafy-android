package com.pitahmzalendo.kejafy.feature.agent.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlin.math.max

/** Reading and preparing media on the device before upload. */
class MediaTools(private val context: Context) {

    data class VideoInfo(val durationSeconds: Int?, val thumbnailJpeg: ByteArray?)

    /** Length and a cover frame (1s in), scaled to at most 720px wide. */
    suspend fun inspectVideo(uri: Uri): VideoInfo = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            val frame = retriever.getFrameAtTime(1_000_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0)
            VideoInfo(
                durationSeconds = durationMs?.let { ((it + 500) / 1000).toInt() },
                thumbnailJpeg = frame?.let { jpeg(scaleDown(it, 720), quality = 82) }
            )
        } catch (_: Exception) {
            VideoInfo(null, null)
        } finally {
            retriever.release()
        }
    }

    /**
     * Any picked or captured photo as a JPEG at most 1600px on its long side.
     * Re-encoding also drops EXIF metadata such as GPS position and handles
     * formats the backend doesn't accept (e.g. HEIC).
     */
    suspend fun photoAsJpeg(uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                val longSide = max(info.size.width, info.size.height)
                if (longSide > 1600) decoder.setTargetSampleSize((longSide + 1599) / 1600)
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it) }
                ?: error("Couldn't read the photo")
        }
        jpeg(scaleDown(bitmap, 1600), quality = 85)
    }

    /** A file:// target the camera app can write to, shared via FileProvider. */
    fun newCaptureUri(extension: String): Uri {
        val dir = File(context.cacheDir, "captures").apply { mkdirs() }
        val file = File(dir, "${UUID.randomUUID()}.$extension")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun scaleDown(bitmap: Bitmap, maxSide: Int): Bitmap {
        val longSide = max(bitmap.width, bitmap.height)
        if (longSide <= maxSide) return bitmap
        val scale = maxSide.toFloat() / longSide
        return Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
    }

    private fun jpeg(bitmap: Bitmap, quality: Int): ByteArray =
        ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            out.toByteArray()
        }
}
