package tam.dev.appshopdientu.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class PersistentCookieJar(context: Context) : CookieJar {

    private val TAG = "PersistentCookieJar"
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "app_cookies",
        Context.MODE_PRIVATE
    )

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (cookies.isEmpty()) {
            Log.d(TAG, "No cookies to save from ${url.host}")
            return
        }

        Log.d(TAG, "💾 Saving ${cookies.size} cookies from ${url.host}")
        val editor = prefs.edit()

        cookies.forEach { cookie ->
            val key = createCookieKey(url.host, cookie.name)
            val value = encodeCookie(cookie)
            editor.putString(key, value)
            Log.d(TAG, "   Saved: ${cookie.name} = ${cookie.value.take(20)}... (expires: ${cookie.expiresAt})")
        }

        editor.apply()
        Log.d(TAG, "✅ Cookies saved to persistent storage")
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val cookies = mutableListOf<Cookie>()
        val allCookies = prefs.all
        val currentTime = System.currentTimeMillis()

        Log.d(TAG, "📂 Loading cookies for ${url.host}")

        allCookies.forEach { (key, value) ->
            if (key.startsWith("${url.host}_") && value is String) {
                try {
                    val cookie = decodeCookie(key, value, url.host)
                    if (cookie != null) {
                        // Check if cookie expired
                        if (cookie.expiresAt > currentTime) {
                            cookies.add(cookie)
                            Log.d(TAG, "   Loaded: ${cookie.name}")
                        } else {
                            Log.d(TAG, "   Expired: ${cookie.name} (removing)")
                            prefs.edit().remove(key).apply()
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to decode cookie: $key", e)
                }
            }
        }

        Log.d(TAG, "✅ Loaded ${cookies.size} valid cookies")
        return cookies
    }

    fun clearAll() {
        Log.d(TAG, "🗑️ Clearing all cookies")
        prefs.edit().clear().apply()
    }

    private fun createCookieKey(host: String, cookieName: String): String {
        return "${host}_${cookieName}"
    }

    private fun encodeCookie(cookie: Cookie): String {
        return "${cookie.value}|${cookie.expiresAt}|${cookie.path}|${cookie.domain}|${cookie.secure}|${cookie.httpOnly}"
    }

    private fun decodeCookie(key: String, value: String, defaultHost: String): Cookie? {
        val parts = value.split("|")
        if (parts.size < 4) return null

        val cookieName = key.substringAfter("_")
        val cookieValue = parts[0]
        val expiresAt = parts.getOrNull(1)?.toLongOrNull() ?: return null
        val path = parts.getOrNull(2) ?: "/"
        val domain = parts.getOrNull(3) ?: defaultHost
        val secure = parts.getOrNull(4)?.toBoolean() ?: false
        val httpOnly = parts.getOrNull(5)?.toBoolean() ?: false

        return try {
            Cookie.Builder()
                .name(cookieName)
                .value(cookieValue)
                .domain(domain)
                .path(path)
                .expiresAt(expiresAt)
                .apply {
                    if (secure) secure()
                    if (httpOnly) httpOnly()
                }
                .build()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to build cookie: $cookieName", e)
            null
        }
    }
}

