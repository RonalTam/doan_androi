package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

data class Order(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("code") val code: String = "",
    @SerializedName("userId") val userId: Int = 0,
    @SerializedName("customerName") val customerName: String = "",
    @SerializedName("customerPhone") val customerPhone: String = "",
    @SerializedName("customerAddress") val customerAddress: String = "",
    @SerializedName("note") val note: String = "",
    @SerializedName("totalAmount") val totalAmount: Double = 0.0,
    @SerializedName("status") val status: String = "",
    @SerializedName("paymentMethod") val paymentMethod: String = "",
    @SerializedName("createdAt") val createdAt: String = "",
    @SerializedName("items") val items: List<OrderItem> = emptyList()
)

data class CreateOrderRequest(
    @SerializedName("code") val code: String = "",
    @SerializedName("status") val status: String = "PENDING",
    @SerializedName("totalAmount") val totalAmount: Double,
    @SerializedName("customerName") val customerName: String,
    @SerializedName("customerPhone") val customerPhone: String,
    @SerializedName("customerAddress") val customerAddress: String,
    @SerializedName("shippingAddress") val shippingAddress: String,
    @SerializedName("note") val note: String = "",
    @SerializedName("paymentMethod") val paymentMethod: String = "COD",
    @SerializedName("user") val user: UserRef
)

data class UserRef(
    @SerializedName("id") val id: Int
)

data class OrderItemRequest(
    @SerializedName("productId") val productId: Int,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("price") val price: Double
)

