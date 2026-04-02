package tam.dev.appshopdientu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tam.dev.appshopdientu.data.repository.AuthRepository
import tam.dev.appshopdientu.model.User
import tam.dev.appshopdientu.utils.Resource

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<User>?>(null)
    val loginState: StateFlow<Resource<User>?> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<Resource<User>?>(null)
    val registerState: StateFlow<Resource<User>?> = _registerState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        // Load current user if logged in
        _currentUser.value = repository.getCurrentUser()
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            repository.login(email, password).collect { result ->
                _loginState.value = result
                if (result is Resource.Success) {
                    _currentUser.value = result.data
                }
            }
        }
    }

    fun register(fullName: String, email: String, password: String, phone: String? = null) {
        viewModelScope.launch {
            repository.register(fullName, email, password, phone).collect { result ->
                _registerState.value = result
                if (result is Resource.Success) {
                    _currentUser.value = result.data
                }
            }
        }
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
        _loginState.value = null
        _registerState.value = null
    }

    fun clearLoginState() {
        _loginState.value = null
    }

    fun clearRegisterState() {
        _registerState.value = null
    }

    fun isLoggedIn(): Boolean {
        return repository.isLoggedIn()
    }

    fun getUserName(): String {
        return repository.getUserName()
    }

    fun getUserEmail(): String {
        return repository.getUserEmail()
    }

    fun validateLoginInput(email: String, password: String): String? {
        return when {
            email.isBlank() -> "Email không được để trống"
            password.isBlank() -> "Mật khẩu không được để trống"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Email không hợp lệ"
            password.length < 6 -> "Mật khẩu phải có ít nhất 6 ký tự"
            else -> null
        }
    }

    fun validateRegisterInput(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): String? {
        return when {
            fullName.isBlank() -> "Họ tên không được để trống"
            fullName.length < 2 -> "Họ tên phải có ít nhất 2 ký tự"
            email.isBlank() -> "Email không được để trống"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Email không hợp lệ"
            password.isBlank() -> "Mật khẩu không được để trống"
            password.length < 6 -> "Mật khẩu phải có ít nhất 6 ký tự"
            confirmPassword.isBlank() -> "Vui lòng xác nhận mật khẩu"
            password != confirmPassword -> "Mật khẩu xác nhận không khớp"
            else -> null
        }
    }
}