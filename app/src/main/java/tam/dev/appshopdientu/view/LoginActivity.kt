package tam.dev.appshopdientu.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import tam.dev.appshopdientu.databinding.ActivityLoginBinding
import tam.dev.appshopdientu.model.User
import tam.dev.appshopdientu.utils.Resource
import tam.dev.appshopdientu.viewmodel.AuthViewModel
import tam.dev.appshopdientu.viewmodel.ViewModelFactory

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModelFactory by lazy { ViewModelFactory(this) }
    private val viewModel: AuthViewModel by viewModels { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupObservers()
    }

    private fun setupUI() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            // Validate input
            val validationError = viewModel.validateLoginInput(email, password)
            if (validationError != null) {
                showSnackbar(validationError)
                return@setOnClickListener
            }
            
            viewModel.login(email, password)
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.loginState.collect { resource ->
                resource?.let {
                    when (it) {
                        is Resource.Loading -> {
                            showLoading()
                        }
                        is Resource.Success -> {
                            hideLoading()
                            onLoginSuccess(it.data!!)
                        }
                        is Resource.Error -> {
                            hideLoading()
                            showSnackbar(it.message ?: "Đăng nhập thất bại")
                        }
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
        binding.btnLogin.isEnabled = true
    }

    private fun onLoginSuccess(user: User) {
        val name = user.fullName?.takeIf { it.isNotEmpty() } ?: user.email ?: "bạn"
        showSnackbar("Xin chào, $name!")
        startActivity(Intent(this, MainNavigationActivity::class.java))
        finish()
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.clearLoginState()
    }
}
