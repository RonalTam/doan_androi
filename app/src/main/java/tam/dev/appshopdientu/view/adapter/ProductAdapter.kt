package tam.dev.appshopdientu.view.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.model.Product
import tam.dev.appshopdientu.utils.ImageUtils
import tam.dev.appshopdientu.utils.PicassoClient
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(
    private var products: List<Product>,
    private val onClick: (Product) -> Unit,
    private val onAddToCart: ((Product) -> Unit)? = null
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProductImage: ImageView = view.findViewById(R.id.ivProductImage)
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvProductPrice: TextView = view.findViewById(R.id.tvProductPrice)
        val btnAddToCart: MaterialButton = view.findViewById(R.id.btnAddToCart)
        val badgeFeatured: MaterialCardView = view.findViewById(R.id.badgeFeatured)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]

        // Set product name
        holder.tvProductName.text = product.name

        // Format and set price
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
        holder.tvProductPrice.text = "${formatter.format(product.price)}đ"

        // Show featured badge if product is featured
        holder.badgeFeatured.visibility = if (product.featured) View.VISIBLE else View.GONE

        // Load image with Picasso
        val imageUrl = ImageUtils.buildImageUrl(product.thumbnail)
        Log.d("ProductAdapter", "📸 [${product.id}] ${product.name}")
        Log.d("ProductAdapter", "   thumbnail='${product.thumbnail}'")
        Log.d("ProductAdapter", "   imageUrl='$imageUrl'")

        PicassoClient.get()
            .load(imageUrl)
            .memoryPolicy(com.squareup.picasso.MemoryPolicy.NO_CACHE)
            .networkPolicy(com.squareup.picasso.NetworkPolicy.NO_CACHE)
            .placeholder(R.drawable.ic_placeholder_image)
            .error(R.drawable.ic_placeholder_image)
            .fit()
            .centerCrop()
            .into(holder.ivProductImage, object : com.squareup.picasso.Callback {
                override fun onSuccess() {
                    Log.d("ProductAdapter", "   ✅ Loaded: ${product.name}")
                }

                override fun onError(e: Exception?) {
                    Log.e("ProductAdapter", "   ❌ Failed: ${product.name} - ${e?.message}")
                    e?.printStackTrace()
                }
            })

        // Click listeners
        holder.itemView.setOnClickListener { onClick(product) }
        holder.btnAddToCart.setOnClickListener {
            onAddToCart?.invoke(product)
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateData(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}

