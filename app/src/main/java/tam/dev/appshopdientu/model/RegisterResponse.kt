package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

data class RegisterResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("token") val token: String? = null,
    @SerializedName("user") val user: User? = null
) {
    // Constructor để convert từ LoginResponse
    constructor(loginResponse: LoginResponse) : this(
        success = true,
        message = "Đăng ký thành công",
        token = loginResponse.token,
        user = loginResponse.user
    )
}
