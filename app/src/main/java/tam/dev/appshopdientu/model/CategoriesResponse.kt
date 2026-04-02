package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

data class CategoriesResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("data") val data: List<Category>? = null,
    @SerializedName("categories") val categoriesList: List<Category>? = null,
    @SerializedName("message") val message: String? = null
) {
    fun extractCategories(): List<Category> {
        return data ?: categoriesList ?: emptyList()
    }
}

