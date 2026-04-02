package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

/**
 * Cart API Response từ backend
 * Backend trả về object chứa cartItems, không phải array trực tiếp
 */
data class CartResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("cartItems") val cartItems: List<CartItem> = emptyList(),
    @SerializedName("cartTotal") val cartTotal: Double = 0.0,
    @SerializedName("itemCount") val itemCount: Int = 0
)

