package tam.dev.appshopdientu.api

import android.content.Context
import android.util.Log
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import tam.dev.appshopdientu.utils.TokenManager
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val TAG = "RetrofitClient"
    private const val BASE_URL = "http://10.0.2.2:8080/"

    // JWT Token Manager
    private var tokenManager: TokenManager? = null

    // Persistent Cookie Storage (lưu vào SharedPreferences)
    private var persistentCookieJar: tam.dev.appshopdientu.utils.PersistentCookieJar? = null

    // Fallback in-memory cookie jar (nếu chưa init)
    private val fallbackCookieJar = object : CookieJar {
        private val cookieStore = mutableMapOf<String, List<Cookie>>()

        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            cookieStore[url.host] = cookies
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            return cookieStore[url.host] ?: listOf()
        }
    }

    fun init(context: Context) {
        tokenManager = TokenManager(context)
        persistentCookieJar = tam.dev.appshopdientu.utils.PersistentCookieJar(context)
        Log.d(TAG, "✅ RetrofitClient initialized with PersistentCookieJar")
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val jwtInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath
        val token = tokenManager?.getToken()
        val isAuthEndpoint = path.endsWith("/api/auth/login") ||
                path.endsWith("/api/auth/register") ||
                path.endsWith("/register")

        Log.d(TAG, "🔐 JWT Token: ${if (token.isNullOrEmpty()) "NONE" else "EXISTS (${token.take(20)}...)"}")

        val newRequest = if (!token.isNullOrEmpty() && !isAuthEndpoint) {
            Log.d(TAG, "   Adding Authorization header")
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            if (isAuthEndpoint) {
                Log.d(TAG, "   Auth endpoint detected - skip Authorization header")
            } else {
                Log.d(TAG, "   No token - using cookies only")
            }
            originalRequest
        }

        chain.proceed(newRequest)
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cookieJar(persistentCookieJar ?: fallbackCookieJar)  // Use persistent or fallback
            .addInterceptor(jwtInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    fun clearCookies() {
        Log.d(TAG, "🗑️ Clearing all persistent cookies")
        persistentCookieJar?.clearAll()
    }
}

