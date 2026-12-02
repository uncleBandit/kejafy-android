package com.pitahmzalendo.kejafy.feature.agent.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.pitahmzalendo.kejafy.feature.agent.data.remote.AgentApi
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.CreateUploadRequestDto
import com.pitahmzalendo.kejafy.feature.agent.domain.model.UploadPurpose
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Sends a file straight to storage (Cloudflare R2): the backend hands out a
 * presigned URL, then the bytes go there directly, not through the API.
 *
 * Uses its own OkHttp client: the API client logs bodies in debug builds,
 * which would mean logging whole videos, and storage needs no session cookie.
 */
class MediaUploader(
    private val api: AgentApi,
    private val contentResolver: ContentResolver
) {
    private val storageClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.MINUTES)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun upload(purpose: UploadPurpose, uri: Uri, onProgress: (Float) -> Unit): String = withContext(Dispatchers.IO) {
        val contentType = contentResolver.getType(uri) ?: throw IOException("Unknown file type")
        val size = sizeOf(uri) ?: throw IOException("Couldn't read the file size")
        val body = object : RequestBody() {
            override fun contentType(): MediaType = contentType.toMediaType()
            override fun contentLength(): Long = size
            override fun writeTo(sink: BufferedSink) {
                val input = contentResolver.openInputStream(uri) ?: throw IOException("Couldn't open the file")
                input.source().use { source ->
                    var sent = 0L
                    while (true) {
                        val read = source.read(sink.buffer, 64 * 1024)
                        if (read == -1L) break
                        sink.flush()
                        sent += read
                        onProgress(sent.toFloat() / size)
                    }
                }
            }
        }
        put(purpose, contentType, size, body)
    }

    suspend fun upload(purpose: UploadPurpose, bytes: ByteArray, contentType: String): String = withContext(Dispatchers.IO) {
        put(purpose, contentType, bytes.size.toLong(), object : RequestBody() {
            override fun contentType(): MediaType = contentType.toMediaType()
            override fun contentLength(): Long = bytes.size.toLong()
            override fun writeTo(sink: BufferedSink) {
                sink.write(bytes)
            }
        })
    }

    private suspend fun put(purpose: UploadPurpose, contentType: String, size: Long, body: RequestBody): String {
        val target = api.createUpload(CreateUploadRequestDto(purpose.name, contentType, size))
        val request = Request.Builder()
            .url(target.uploadUrl)
            .apply {
                // Content-Length comes from the body; it's in the signature, so it must match.
                target.headers.filterKeys { !it.equals("Content-Length", ignoreCase = true) }
                    .forEach { (name, value) -> header(name, value) }
            }
            .method(target.method, body)
            .build()
        withContext(Dispatchers.IO) {
            storageClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Upload failed (${response.code})")
            }
        }
        return target.fileUrl
    }

    private fun sizeOf(uri: Uri): Long? =
        contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else null
        }
}
