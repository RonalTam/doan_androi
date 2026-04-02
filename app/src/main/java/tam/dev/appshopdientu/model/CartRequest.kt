package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

data class AddToCartRequest(
    @SerializedName("userId") val userId: Int,
    @SerializedName("productId") val productId: Int,
    @SerializedName("quantity") val quantity: Int
)

data class UpdateCartRequest(
    @SerializedName("quantity") val quantity: Int
)

