package tam.dev.appshopdientu.presenter

import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.contract.LoginContract
import tam.dev.appshopdientu.model.LoginResponse
import tam.dev.appshopdientu.utils.TokenManager

class LoginPresenter(
    private var view: LoginContract.View?,
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : LoginContract.Presenter {

    override fun login(email: String, password: String) {
        view?.showLoading()
        val body = mapOf("email" to email, "password" to password)

        apiService.loginCall(body).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                view?.hideLoading()
                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!
                    
                    // Kiểm tra success flag
                    if (loginResponse.success && loginResponse.user != null) {
                        Log.d("LoginPresenter", "Login successful: ${loginResponse.user.email}")

                        // Save JWT token (nếu có)
                        if (!loginResponse.token.isNullOrEmpty()) {
                            tokenManager.saveToken(loginResponse.token)
                            Log.d("LoginPresenter", "JWT token saved")
                        }

                        // Save user data
                        tokenManager.saveUserId(loginResponse.user.id)
                        tokenManager.saveUserEmail(loginResponse.user.email ?: "")
                        tokenManager.saveUserName(loginResponse.user.fullName ?: "")
                        tokenManager.saveUserRole(loginResponse.user.role ?: "")

                        // ⭐ Set login flag (quan trọng cho session-based auth!)
                        tokenManager.setLoggedIn(true)
                        Log.d("LoginPresenter", "Login flag set to true")

                        view?.onLoginSuccess(loginResponse.user)
                    } else {
                        val errorMessage = loginResponse.message ?: "Đăng nhập thất bại"
                        Log.e("LoginPresenter", "Login failed: $errorMessage")
                        view?.onLoginError(errorMessage)
                    }
                } else {
                    Log.e("LoginPresenter", "Login failed: ${response.code()} - ${response.message()}")
                    view?.onLoginError("Đăng nhập thất bại. Vui lòng kiểm tra email và mật khẩu.")
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                view?.hideLoading()
                Log.e("LoginPresenter", "Login error: ${t.message}", t)
                view?.onLoginError("Lỗi kết nối: ${t.message}")
            }
        })
    }


    override fun detachView() {
        view = null
    }
}



