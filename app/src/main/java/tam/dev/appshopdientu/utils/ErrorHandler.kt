package tam.dev.appshopdientu.utils

import android.content.Context
import android.util.Log
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorHandler {

    private const val TAG = "ErrorHandler"

    /**
     * Convert exception to user-friendly message
     */
    fun getErrorMessage(context: Context, throwable: Throwable): String {
        Log.e(TAG, "Error occurred", throwable)
        
        return when (throwable) {
            is UnknownHostException -> "Không có kết nối internet. Vui lòng kiểm tra mạng."
            is SocketTimeoutException -> "Kết nối quá chậm. Vui lòng thử lại."
            is IOException -> "Lỗi kết nối. Vui lòng thử lại."
            is HttpException -> {
                when (throwable.code()) {
                    400 -> "Yêu cầu không hợp lệ"
                    401 -> "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."
                    403 -> "Bạn không có quyền truy cập"
                    404 -> "Không tìm thấy dữ liệu"
                    500 -> "Lỗi máy chủ. Vui lòng thử lại sau."
                    502, 503 -> "Máy chủ đang bảo trì. Vui lòng thử lại sau."
                    else -> "Lỗi không xác định (${throwable.code()})"
                }
            }
            else -> throwable.message ?: "Đã xảy ra lỗi không xác định"
        }
    }

    /**
     * Check if error is network related
     */
    fun isNetworkError(throwable: Throwable): Boolean {
        return throwable is UnknownHostException || 
               throwable is SocketTimeoutException || 
               throwable is IOException
    }

    /**
     * Check if error is authentication related
     */
    fun isAuthError(throwable: Throwable): Boolean {
        return throwable is HttpException && (throwable.code() == 401 || throwable.code() == 403)
    }

    /**
     * Check if error is server related
     */
    fun isServerError(throwable: Throwable): Boolean {
        return throwable is HttpException && throwable.code() >= 500
    }

    /**
     * Log error with context
     */
    fun logError(tag: String, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.e(tag, message, throwable)
        } else {
            Log.e(tag, message)
        }
    }

    /**
     * Handle common errors and return appropriate action
     */
    fun handleError(context: Context, throwable: Throwable): ErrorAction {
        return when {
            isAuthError(throwable) -> ErrorAction.LOGOUT
            isNetworkError(throwable) -> ErrorAction.RETRY
            isServerError(throwable) -> ErrorAction.RETRY_LATER
            else -> ErrorAction.SHOW_MESSAGE
        }
    }

    enum class ErrorAction {
        LOGOUT,
        RETRY,
        RETRY_LATER,
        SHOW_MESSAGE
    }
}