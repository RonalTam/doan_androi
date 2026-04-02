package tam.dev.appshopdientu.utils

import android.util.Log

object ImageUtils {
    private const val SERVER_BASE_URL = "http://10.0.2.2:8080"
    private const val TAG = "ImageUtils"

    /**
     * Converts thumbnail to a full loadable URL for the Android emulator.
     * Handles:
     *  - null/blank                        → return placeholder URL
     *  - "http://localhost:8080/..."       → "http://10.0.2.2:8080/..."
     *  - "http://127.0.0.1:8080/..."      → "http://10.0.2.2:8080/..."
     *  - "http://10.0.2.2:8080/..."       → returned as-is
     *  - "https://..."                     → returned as-is
     *  - "/images/abc.jpg"                → "http://10.0.2.2:8080/images/abc.jpg"
     *  - "images/abc.jpg"                 → "http://10.0.2.2:8080/images/abc.jpg"
     *  - "/upload/abc.jpg"                → "http://10.0.2.2:8080/upload/abc.jpg"
     */
    fun buildImageUrl(thumbnail: String?): String {
        // If thumbnail is null or blank, return a default placeholder
        if (thumbnail.isNullOrBlank()) {
            Log.w(TAG, "⚠️ thumbnail is NULL or BLANK → using placeholder")
            // Using HTTP placeholder for testing (emulator might have HTTPS issues)
            return "http://via.placeholder.com/400x400.png?text=No+Image"
        }

        val url = when {
            // Replace localhost / 127.0.0.1 with emulator-accessible address
            thumbnail.contains("localhost") -> {
                thumbnail.replace("http://localhost", "http://10.0.2.2")
                    .replace("https://localhost", "http://10.0.2.2")
            }
            thumbnail.contains("127.0.0.1") -> {
                thumbnail.replace("http://127.0.0.1", "http://10.0.2.2")
            }
            // Already a full URL
            thumbnail.startsWith("http://") || thumbnail.startsWith("https://") -> thumbnail
            // Relative path starting with /
            thumbnail.startsWith("/") -> "$SERVER_BASE_URL$thumbnail"
            // Relative path without leading /
            else -> "$SERVER_BASE_URL/$thumbnail"
        }

        Log.d(TAG, "🔗 '$thumbnail' → '$url'")
        return url
    }
}



