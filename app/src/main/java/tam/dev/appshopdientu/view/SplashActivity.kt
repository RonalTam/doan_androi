package tam.dev.appshopdientu.view

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.utils.TokenManager

/**
 * SplashActivity - Màn hình khởi động
 * - Check user đã login chưa
 * - Nếu đã login → HomeActivity
 * - Nếu chưa → LoginActivity
 */
class SplashActivity : AppCompatActivity() {

    private lateinit var tokenManager: TokenManager
    private val TAG = "SplashActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        tokenManager = TokenManager(this)

        Log.d(TAG, "SplashActivity started")

        // Delay 1.5s để hiển thị splash screen
        Handler(Looper.getMainLooper()).postDelayed({
            checkLoginStatus()
        }, 1500)
    }

    private fun checkLoginStatus() {
        val isLoggedIn = tokenManager.isLoggedIn()
        val userId = tokenManager.getUserId()
        val userEmail = tokenManager.getUserEmail()

        Log.d(TAG, "Checking login status...")
        Log.d(TAG, "isLoggedIn: $isLoggedIn")
        Log.d(TAG, "userId: $userId")
        Log.d(TAG, "userEmail: $userEmail")

        if (isLoggedIn) {
            // Đã login → Go to Main Navigation
            Log.d(TAG, "User logged in, navigating to MainNavigation")
            startActivity(Intent(this, MainNavigationActivity::class.java))
        } else {
            // Chưa login → Go to Login
            Log.d(TAG, "User not logged in, navigating to Login")
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}

