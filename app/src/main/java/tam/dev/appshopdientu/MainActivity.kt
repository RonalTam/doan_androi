package tam.dev.appshopdientu

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import tam.dev.appshopdientu.utils.TokenManager
import tam.dev.appshopdientu.view.HomeActivity
import tam.dev.appshopdientu.view.LoginActivity

class MainActivity : AppCompatActivity() {
    
    private lateinit var tokenManager: TokenManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize TokenManager manually
        tokenManager = TokenManager(this)
        
        if (tokenManager.isLoggedIn()) {
            startActivity(Intent(this, HomeActivity::class.java))
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}

