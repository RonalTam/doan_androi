package tam.dev.appshopdientu.utils

import android.content.Context
import android.content.res.Configuration
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.material.snackbar.Snackbar

object UiUtils {

    /**
     * Check if device is in dark mode
     */
    fun isDarkMode(context: Context): Boolean {
        return when (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
            Configuration.UI_MODE_NIGHT_YES -> true
            else -> false
        }
    }

    /**
     * Hide keyboard
     */
    fun hideKeyboard(context: Context, view: View) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    /**
     * Show keyboard
     */
    fun showKeyboard(context: Context, view: View) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
    }

    /**
     * Show shimmer loading
     */
    fun showShimmer(shimmerLayout: ShimmerFrameLayout) {
        shimmerLayout.visibility = View.VISIBLE
        shimmerLayout.startShimmer()
    }

    /**
     * Hide shimmer loading
     */
    fun hideShimmer(shimmerLayout: ShimmerFrameLayout) {
        shimmerLayout.stopShimmer()
        shimmerLayout.visibility = View.GONE
    }

    /**
     * Show error snackbar with retry action
     */
    fun showErrorSnackbar(
        view: View,
        message: String,
        retryAction: (() -> Unit)? = null
    ) {
        val snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG)
        
        retryAction?.let { action ->
            snackbar.setAction("Thử lại") { action() }
        }
        
        snackbar.show()
    }

    /**
     * Show success snackbar
     */
    fun showSuccessSnackbar(view: View, message: String) {
        val snackbar = Snackbar.make(view, message, Snackbar.LENGTH_SHORT)
        snackbar.show()
    }

    /**
     * Get color based on theme
     */
    fun getThemeColor(context: Context, colorRes: Int): Int {
        return ContextCompat.getColor(context, colorRes)
    }

    /**
     * Format price with Vietnamese currency
     */
    fun formatPrice(price: Double): String {
        return "${java.text.NumberFormat.getNumberInstance(java.util.Locale.forLanguageTag("vi-VN")).format(price)}đ"
    }

    /**
     * Format quantity text
     */
    fun formatQuantity(quantity: Int): String {
        return when {
            quantity <= 0 -> "Hết hàng"
            quantity < 10 -> "Còn $quantity sản phẩm"
            else -> "Còn hàng"
        }
    }

    /**
     * Get status color based on quantity
     */
    fun getStockStatusColor(context: Context, quantity: Int): Int {
        return when {
            quantity <= 0 -> getThemeColor(context, tam.dev.appshopdientu.R.color.error)
            quantity < 10 -> getThemeColor(context, tam.dev.appshopdientu.R.color.warning)
            else -> getThemeColor(context, tam.dev.appshopdientu.R.color.success)
        }
    }
}