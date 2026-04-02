package tam.dev.appshopdientu.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.model.User
import tam.dev.appshopdientu.utils.Resource
import tam.dev.appshopdientu.utils.TokenManager

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    private fun toAuthErrorMessage(error: Throwable): String {
        return if (error is HttpException) {
            when (error.code()) {
                400 -> "Thông tin đăng ký không hợp lệ"
                401, 403 -> "Phiên đăng nhập không hợp lệ. Vui lòng thử lại"
                404 -> "Không tìm thấy API đăng ký trên backend"
                409 -> "Email đã tồn tại"
                else -> "Lỗi máy chủ (${error.code()})"
            }
        } else {
            error.message ?: "Lỗi kết nối"
        }
    }

    suspend fun login(email: String, password: String): Flow<Resource<User>> = flow {
        try {
            emit(Resource.Loading())
            val body = mapOf("email" to email, "password" to password)
            
            val loginResponse = apiService.login(body)
            
            // Kiểm tra success flag
            if (loginResponse.success && loginResponse.user != null) {
                // Save JWT token (nếu có)
                if (!loginResponse.token.isNullOrEmpty()) {
                    tokenManager.saveToken(loginResponse.token)
                }
                
                // Save user data
                tokenManager.saveUserId(loginResponse.user.id)
                tokenManager.saveUserEmail(loginResponse.user.email ?: "")
                tokenManager.saveUserName(loginResponse.user.fullName ?: "")
                tokenManager.saveUserRole(loginResponse.user.role ?: "")
                
                // Set login flag (quan trọng cho session-based auth!)
                tokenManager.setLoggedIn(true)
                
                emit(Resource.Success(loginResponse.user))
            } else {
                val errorMessage = loginResponse.message ?: "Đăng nhập thất bại"
                emit(Resource.Error(errorMessage))
            }
        } catch (e: Exception) {
            emit(Resource.Error(toAuthErrorMessage(e)))
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        phone: String? = null,
        address: String? = null
    ): Flow<Resource<User>> = flow {
        try {
            emit(Resource.Loading())
            val body = mutableMapOf(
                "fullName" to fullName,
                "email" to email,
                "password" to password
            )
            
            // Thêm phone nếu có
            if (!phone.isNullOrBlank()) {
                body["phone"] = phone
            }

            // Thêm address nếu có
            if (!address.isNullOrBlank()) {
                body["address"] = address
            }
            
            val loginResponse = try {
                // Thử endpoint chính trước
                apiService.register(body)
            } catch (e: HttpException) {
                // Nếu bị redirect (302, 301) hoặc unauthorized (401, 403)
                // thử endpoint /register trực tiếp
                if (e.code() in listOf(301, 302, 401, 403)) {
                    apiService.registerDirect(body)
                } else {
                    throw e
                }
            }
            
            // Kiểm tra success flag
            if (loginResponse.success && loginResponse.user != null) {
                // Save JWT token (nếu có)
                if (!loginResponse.token.isNullOrEmpty()) {
                    tokenManager.saveToken(loginResponse.token)
                }
                
                // Save user data
                tokenManager.saveUserId(loginResponse.user.id)
                tokenManager.saveUserEmail(loginResponse.user.email ?: "")
                tokenManager.saveUserName(loginResponse.user.fullName ?: "")
                tokenManager.saveUserRole(loginResponse.user.role ?: "")
                
                // Set login flag
                tokenManager.setLoggedIn(true)
                
                emit(Resource.Success(loginResponse.user))
            } else {
                // Trả về lỗi từ backend
                val errorMessage = loginResponse.message ?: "Đăng ký thất bại"
                emit(Resource.Error(errorMessage))
            }
        } catch (e: Exception) {
            emit(Resource.Error(toAuthErrorMessage(e)))
        }
    }

    fun logout() {
        tokenManager.clearAll()
    }

    fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }

    fun getCurrentUser(): User? {
        return if (isLoggedIn()) {
            User(
                id = tokenManager.getUserId(),
                email = tokenManager.getUserEmail(),
                fullName = tokenManager.getUserName(),
                role = tokenManager.getUserRole()
            )
        } else {
            null
        }
    }

    fun getUserName(): String {
        return tokenManager.getUserName()
    }

    fun getUserEmail(): String {
        return tokenManager.getUserEmail()
    }
}