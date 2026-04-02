package tam.dev.appshopdientu.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import tam.dev.appshopdientu.databinding.ActivityRegisterBinding
import tam.dev.appshopdientu.model.User
import tam.dev.appshopdientu.utils.Resource
import tam.dev.appshopdientu.viewmodel.AuthViewModel
import tam.dev.appshopdientu.viewmodel.ViewModelFactory

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModelFactory by lazy { ViewModelFactory(this) }
    private val viewModel: AuthViewModel by viewModels { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupObservers()
    }

    private fun setupUI() {
        binding.btnRegister.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            
            // Validate input
            val validationError = viewModel.validateRegisterInput(
                fullName, email, password, confirmPassword
            )
            if (validationError != null) {
                showSnackbar(validationError)
                return@setOnClickListener
            }
            
            viewModel.register(fullName, email, password, phone.ifBlank { null })
        }

        binding.tvLoginLink.setOnClickListener {
            finish() // Quay lại màn hình đăng nhập
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.registerState.collect { resource ->
                resource?.let {
                    when (it) {
                        is Resource.Loading -> {
                            showLoading()
                        }
                        is Resource.Success -> {
                            hideLoading()
                            onRegisterSuccess(it.data!!)
                        }
                        is Resource.Error -> {
                            hideLoading()
                            showSnackbar(it.message ?: "Đăng ký thất bại")
                        }
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
        binding.btnRegister.isEnabled = true
    }

    private fun onRegisterSuccess(user: User) {
        val name = user.fullName?.takeIf { it.isNotEmpty() } ?: user.email ?: "bạn"
        showSnackbar("Đăng ký thành công! Xin chào, $name!")
        
        // Chuyển đến màn hình chính
        startActivity(Intent(this, MainNavigationActivity::class.java))
        finish()
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.clearRegisterState()
    }
}
