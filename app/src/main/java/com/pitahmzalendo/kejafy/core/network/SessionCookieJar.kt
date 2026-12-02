package com.pitahmzalendo.kejafy.core.network

import android.content.Context
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Keeps the backend's session cookie across app restarts. The backend
 * signs users in with a server-side session (JSESSIONID) rather than a
 * bearer token, so losing this cookie means signing in again.
 *
 * Session cookies have no expiry, so OkHttp would normally drop them when
 * the process dies; here they're persisted until the server replaces or
 * expires them, or [clear] is called on sign-out.
 */
class SessionCookieJar(context: Context) : CookieJar {

    private val prefs = context.getSharedPreferences("kejafy_cookies", Context.MODE_PRIVATE)
    private val cookies = mutableMapOf<String, Cookie>()

    init {
        prefs.all.forEach { (key, value) ->
            // Stored as "<origin url>\t<Set-Cookie value>".
            val (url, header) = (value as? String)?.split('\t', limit = 2) ?: return@forEach
            val cookie = url.toHttpUrlOrNull()?.let { Cookie.parse(it, header) }
            if (cookie != null && !cookie.isExpired()) cookies[key] = cookie
        }
    }

    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val editor = prefs.edit()
        cookies.forEach { cookie ->
            val key = cookie.key()
            if (cookie.isExpired()) {
                this.cookies.remove(key)
                editor.remove(key)
            } else {
                this.cookies[key] = cookie
                editor.putString(key, "${url.scheme}://${cookie.domain}${cookie.path}\t$cookie")
            }
        }
        editor.apply()
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        cookies.values.removeAll { it.isExpired() }
        return cookies.values.filter { it.matches(url) }
    }

    @Synchronized
    fun hasCookies(): Boolean = cookies.values.any { !it.isExpired() }

    @Synchronized
    fun clear() {
        cookies.clear()
        prefs.edit().clear().apply()
    }

    private fun Cookie.key() = "$name|$domain|$path"

    private fun Cookie.isExpired() = expiresAt < System.currentTimeMillis()
}
