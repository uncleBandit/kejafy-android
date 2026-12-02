package com.pitahmzalendo.kejafy.core.network

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

/**
 * A message fit to show the user. The backend's error body carries a
 * readable "message" (e.g. "Add at least one video before submitting for
 * review."), which beats a generic fallback.
 */
fun Throwable.userMessage(fallback: String = "Something went wrong. Please try again."): String = when (this) {
    is HttpException -> runCatching {
        response()?.errorBody()?.string()?.let { JSONObject(it).optString("message") }
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: fallback
    is IOException -> "Couldn't reach KejaFy. Check your connection and try again."
    else -> message?.takeIf { it.isNotBlank() } ?: fallback
}

val Throwable.httpCode: Int? get() = (this as? HttpException)?.code()
