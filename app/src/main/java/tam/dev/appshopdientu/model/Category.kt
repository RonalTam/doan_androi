package tam.dev.appshopdientu.model

import com.google.gson.annotations.SerializedName

data class Category(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("thumbnail") val thumbnail: String = "",
    @SerializedName("description") val description: String = ""
)

