package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

/**
 * Request body cho POST /api/checkout
 */
data class CheckoutRequest(
    @SerializedName("customerName") val customerName: String,
    @SerializedName("customerPhone") val customerPhone: String,
    @SerializedName("customerAddress") val customerAddress: String,
    @SerializedName("note") val note: String = "",
    @SerializedName("paymentMethod") val paymentMethod: String = "COD"
)

