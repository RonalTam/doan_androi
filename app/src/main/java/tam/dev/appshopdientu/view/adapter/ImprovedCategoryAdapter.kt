package tam.dev.appshopdientu.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.model.Category
import tam.dev.appshopdientu.utils.ImageUtils
import tam.dev.appshopdientu.utils.PicassoClient

class ImprovedCategoryAdapter(
    private var categories: List<Category>,
    private val onClick: (Category) -> Unit
) : RecyclerView.Adapter<ImprovedCategoryAdapter.ViewHolder>() {

    // Category icons map
    private val categoryIcons = mapOf(
        "điện tử" to "📱",
        "thời trang" to "👗",
        "mỹ phẩm" to "💄",
        "thực phẩm" to "🍔",
        "gia dụng" to "🏠",
        "sách" to "📚",
        "thể thao" to "⚽",
        "đồ chơi" to "🎮"
    )

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: MaterialCardView = view.findViewById(R.id.cardCategory)
        val ivCategoryImage: ImageView = view.findViewById(R.id.ivCategoryImage)
        val tvCategoryIcon: TextView = view.findViewById(R.id.tvCategoryIcon)
        val tvCategoryName: TextView = view.findViewById(R.id.tvCategoryName)
        val tvCategoryDescription: TextView = view.findViewById(R.id.tvCategoryDescription)
        val tvProductCount: TextView = view.findViewById(R.id.tvProductCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_improved, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val category = categories[position]

        holder.tvCategoryName.text = category.name

        // Set description or default
        holder.tvCategoryDescription.text = if (!category.description.isNullOrEmpty()) {
            category.description
        } else {
            "Khám phá sản phẩm ${category.name.lowercase()}"
        }

        // Set icon based on category name
        val icon = categoryIcons.entries.find {
            category.name.lowercase().contains(it.key)
        }?.value ?: "📦"
        holder.tvCategoryIcon.text = icon

        // Fake product count (you can get real count from backend)
        val productCount = 10 + (category.id * 5)
        holder.tvProductCount.text = "• $productCount sản phẩm"

        // Load category image
        val imageUrl = ImageUtils.buildImageUrl(category.thumbnail)
        PicassoClient.get()
            .load(imageUrl)
            .placeholder(R.drawable.ic_placeholder_image)
            .error(R.drawable.ic_placeholder_image)
            .fit()
            .centerCrop()
            .into(holder.ivCategoryImage)

        holder.cardView.setOnClickListener {
            onClick(category)
        }
    }

    override fun getItemCount() = categories.size

    fun updateData(newCategories: List<Category>) {
        categories = newCategories
        notifyDataSetChanged()
    }
}

