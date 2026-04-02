package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

data class OrderItem(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("productId") val productId: Int = 0,
    @SerializedName("quantity") val quantity: Int = 0,
    @SerializedName("price") val price: Double = 0.0,
    @SerializedName("product") val product: Product? = null
)

