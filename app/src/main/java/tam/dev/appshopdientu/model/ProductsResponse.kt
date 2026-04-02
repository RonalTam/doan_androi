package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

data class ProductsResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("data") val data: List<Product>? = null,
    @SerializedName("products") val productsList: List<Product>? = null,
    @SerializedName("message") val message: String? = null
) {
    // Helper method to get products regardless of field name
    fun extractProducts(): List<Product> {
        return data ?: productsList ?: emptyList()
    }
}

