package tam.dev.appshopdientu.view.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.model.Product
import tam.dev.appshopdientu.utils.ImageUtils
import tam.dev.appshopdientu.utils.PicassoClient
import java.text.NumberFormat
import java.util.Locale

class ImprovedProductAdapter(
    private var products: List<Product>,
    private val onClick: (Product) -> Unit,
    private val onAddToCart: ((Product) -> Unit)? = null,
    private val onWishlist: ((Product) -> Unit)? = null
) : RecyclerView.Adapter<ImprovedProductAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardProduct: MaterialCardView = view.findViewById(R.id.cardProduct)
        val imgProduct: ImageView = view.findViewById(R.id.imgProduct)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
        val tvViews: TextView = view.findViewById(R.id.tvViews)
        val btnAddToCart: View = view.findViewById(R.id.btnAddToCart)
        val btnWishlist: FloatingActionButton = view.findViewById(R.id.btnWishlist)
        val badgeHot: View = view.findViewById(R.id.badgeHot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_improved, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))

        holder.tvName.text = product.name
        holder.tvPrice.text = "${formatter.format(product.price)}đ"

        // Show rating (4.0 - 5.0 based on product id)
        val rating = 4.0 + (product.id % 11) / 10.0
        holder.tvRating.text = String.format("%.1f", rating)

        // Show view count (use product.view or generate)
        val views = product.view ?: (product.id * 150 + 800)
        holder.tvViews.text = when {
            views >= 1000 -> String.format("%.1fk", views / 1000.0)
            else -> views.toString()
        }

        // Show HOT badge for featured products
        holder.badgeHot.visibility = if (product.featured == true) View.VISIBLE else View.GONE

        // Load image
        val imageUrl = ImageUtils.buildImageUrl(product.thumbnail)
        Log.d("ImprovedProductAdapter", "Loading: ${product.name} - $imageUrl")

        PicassoClient.get()
            .load(imageUrl)
            .placeholder(R.drawable.ic_placeholder_image)
            .error(R.drawable.ic_placeholder_image)
            .fit()
            .centerCrop()
            .into(holder.imgProduct)

        // Click handlers
        holder.cardProduct.setOnClickListener {
            onClick(product)
        }

        holder.btnAddToCart.setOnClickListener {
            onAddToCart?.invoke(product)
        }

        holder.btnWishlist.setOnClickListener {
            onWishlist?.invoke(product)
            // TODO: Toggle wishlist state
        }
    }

    override fun getItemCount() = products.size

    fun updateData(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}

