package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

data class CartItem(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("productId") val productId: Int = 0,
    @SerializedName("userId") val userId: Int = 0,
    @SerializedName("quantity") var quantity: Int = 0,
    @SerializedName("product") val product: Product? = null
)

