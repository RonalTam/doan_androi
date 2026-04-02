package tam.dev.appshopdientu.utils

import android.content.Context
import android.util.Log
import com.squareup.picasso.OkHttp3Downloader
import com.squareup.picasso.Picasso
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object PicassoClient {

    private const val TAG = "PicassoClient"

    fun init(context: Context) {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        val picasso = Picasso.Builder(context.applicationContext)
            .downloader(OkHttp3Downloader(okHttpClient))
            .listener { picasso, uri, exception ->
                Log.e(TAG, "❌ LOAD FAILED: $uri")
                Log.e(TAG, "❌ Exception: ${exception.javaClass.simpleName}: ${exception.message}")
                exception.printStackTrace()
            }
            .loggingEnabled(true)
            .indicatorsEnabled(true)  // Show colored indicators for debugging
            .build()

        // Must set before any Picasso.get() is called
        try {
            Picasso.setSingletonInstance(picasso)
            Log.d(TAG, "✅ Picasso initialized with OkHttp3Downloader + indicators")
        } catch (e: IllegalStateException) {
            Log.e(TAG, "❌ Picasso singleton already set. Error: ${e.message}")
        }
    }

    /** Use this instead of Picasso.get() everywhere in the app */
    fun get(): Picasso = Picasso.get()
}



