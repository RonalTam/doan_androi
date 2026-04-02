package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

data class Product(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("price") val price: Double = 0.0,
    @SerializedName("quantity") val quantity: Int = 0,
    @SerializedName("thumbnail") val thumbnail: String = "",
    @SerializedName("view") val view: Int = 0,
    @SerializedName("featured") val featured: Boolean = false,
    @SerializedName("categoryId") val categoryId: Int = 0,
    @SerializedName("category") val category: Category? = null
)

