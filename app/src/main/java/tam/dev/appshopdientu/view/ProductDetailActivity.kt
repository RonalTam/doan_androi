package tam.dev.appshopdientu.view

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.databinding.ActivityProductDetailBinding
import tam.dev.appshopdientu.model.Product
import tam.dev.appshopdientu.utils.ImageUtils
import tam.dev.appshopdientu.utils.PicassoClient
import tam.dev.appshopdientu.utils.Resource
import tam.dev.appshopdientu.viewmodel.ProductViewModel
import tam.dev.appshopdientu.viewmodel.ViewModelFactory
import java.text.NumberFormat
import java.util.Locale

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private val viewModelFactory by lazy { ViewModelFactory(this) }
    private val viewModel: ProductViewModel by viewModels { viewModelFactory }
    
    private var currentProduct: Product? = null
    private var quantity = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupObservers()
        
        // Load product
        val productId = intent.getIntExtra("PRODUCT_ID", -1)
        if (productId != -1) {
            viewModel.loadProductById(productId)
        } else {
            Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupUI() {
        // Setup toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Setup quantity controls
        binding.btnIncrease.setOnClickListener {
            quantity++
            binding.tvQuantity.text = quantity.toString()
        }

        binding.btnDecrease.setOnClickListener {
            if (quantity > 1) {
                quantity--
                binding.tvQuantity.text = quantity.toString()
            }
        }

        // Setup add to cart button
        binding.btnAddToCart.setOnClickListener {
            currentProduct?.let { product ->
                if (quantity > product.quantity) {
                    Toast.makeText(this, "Số lượng vượt quá tồn kho", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                binding.btnAddToCart.isEnabled = false
                viewModel.addToCart(product.id, quantity)
            } ?: Toast.makeText(this, "Sản phẩm chưa được tải", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupObservers() {
        // Observe selected product
        lifecycleScope.launch {
            viewModel.selectedProduct.collect { resource ->
                resource?.let {
                    when (it) {
                        is Resource.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                        }
                        is Resource.Success -> {
                            binding.progressBar.visibility = View.GONE
                            showProduct(it.data!!)
                        }
                        is Resource.Error -> {
                            binding.progressBar.visibility = View.GONE
                            showError(it.message ?: "Lỗi không xác định")
                        }
                    }
                }
            }
        }

        // Observe add to cart result
        lifecycleScope.launch {
            viewModel.addToCartResult.collect { resource ->
                resource?.let {
                    when (it) {
                        is Resource.Success -> {
                            binding.btnAddToCart.isEnabled = true
                            Toast.makeText(this@ProductDetailActivity, "Đã thêm ${quantity} sản phẩm vào giỏ hàng!", Toast.LENGTH_SHORT).show()
                            // Reset quantity
                            quantity = 1
                            binding.tvQuantity.text = "1"
                            viewModel.clearAddToCartResult()
                        }
                        is Resource.Error -> {
                            binding.btnAddToCart.isEnabled = true
                            showError(it.message ?: "Lỗi không xác định")
                            viewModel.clearAddToCartResult()
                        }
                        is Resource.Loading -> {
                            // Keep button disabled during loading
                        }
                    }
                }
            }
        }
    }

    private fun showProduct(product: Product) {
        currentProduct = product

        // Set product info
        binding.tvProductName.text = product.name
        binding.tvDescription.text = product.description

        // Format and set price
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
        binding.tvPrice.text = "${formatter.format(product.price)}đ"

        // Set stock status
        binding.tvStock.text = if (product.quantity > 0) {
            binding.tvStock.setTextColor(getColor(R.color.success))
            "Còn ${product.quantity} sản phẩm"
        } else {
            binding.tvStock.setTextColor(getColor(R.color.error))
            "Hết hàng"
        }

        // Set category
        product.category?.let {
            binding.chipCategory.text = it.name
            binding.chipCategory.visibility = View.VISIBLE
        } ?: run {
            binding.chipCategory.visibility = View.GONE
        }

        // Load image
        val imageUrl = ImageUtils.buildImageUrl(product.thumbnail)
        Log.d("ProductDetail", "Loading image: $imageUrl from thumbnail: ${product.thumbnail}")

        // Force ImageView to have a visible background first
        binding.ivProductImage.setBackgroundColor(getColor(R.color.primary_light))

        PicassoClient.get()
            .load(imageUrl)
            .memoryPolicy(com.squareup.picasso.MemoryPolicy.NO_CACHE)
            .networkPolicy(com.squareup.picasso.NetworkPolicy.NO_CACHE)
            .resize(1080, 1080) // Explicit size
            .centerCrop()
            .placeholder(R.drawable.ic_placeholder_image)
            .error(R.drawable.ic_placeholder_image)
            .into(binding.ivProductImage, object : com.squareup.picasso.Callback {
                override fun onSuccess() {
                    Log.d("ProductDetail", "✅ IMAGE LOADED SUCCESSFULLY for: ${product.name}")
                    binding.ivProductImage.visibility = View.VISIBLE
                }

                override fun onError(e: Exception?) {
                    Log.e("ProductDetail", "❌ IMAGE LOAD FAILED for: ${product.name}")
                    Log.e("ProductDetail", "   Error: ${e?.message}")
                    e?.printStackTrace()
                }
            })

        // Enable/disable add to cart button based on stock
        binding.btnAddToCart.isEnabled = product.quantity > 0
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }
}