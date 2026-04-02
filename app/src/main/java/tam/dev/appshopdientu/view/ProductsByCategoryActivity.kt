package tam.dev.appshopdientu.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.snackbar.Snackbar
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.model.Product
import tam.dev.appshopdientu.view.adapter.ProductAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProductsByCategoryActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var rvProducts: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: ProductAdapter
    private var categoryId: Int = -1
    private var categoryName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_products_by_category)

        // Get category info from intent
        categoryId = intent.getIntExtra("CATEGORY_ID", -1)
        categoryName = intent.getStringExtra("CATEGORY_NAME") ?: "Sản phẩm"

        // Setup toolbar
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = categoryName
        toolbar.setNavigationOnClickListener { finish() }

        // Initialize views
        rvProducts = findViewById(R.id.rvProducts)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty = findViewById(R.id.tvEmpty)

        // Setup adapter
        adapter = ProductAdapter(
            products = emptyList(),
            onClick = { product ->
                val intent = Intent(this, ProductDetailActivity::class.java)
                intent.putExtra("PRODUCT_ID", product.id)
                startActivity(intent)
            },
            onAddToCart = { product ->
                // Add to cart functionality
                Snackbar.make(findViewById(android.R.id.content),
                    "Đã thêm ${product.name} vào giỏ hàng",
                    Snackbar.LENGTH_SHORT).show()
            }
        )

        // Setup RecyclerView
        rvProducts.layoutManager = GridLayoutManager(this, 2)
        rvProducts.adapter = adapter

        // Load products
        if (categoryId != -1) {
            loadProducts(categoryId)
        }
    }

    private fun loadProducts(categoryId: Int) {
        progressBar.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE

        RetrofitClient.apiService.getProductsByCategoryCall(categoryId)
            .enqueue(object : Callback<List<Product>> {
                override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful) {
                        val products = response.body() ?: emptyList()

                        if (products.isEmpty()) {
                            tvEmpty.visibility = View.VISIBLE
                            tvEmpty.text = "Chưa có sản phẩm trong danh mục này"
                        } else {
                            adapter.updateData(products)
                        }
                    } else {
                        Snackbar.make(findViewById(android.R.id.content),
                            "Không thể tải sản phẩm",
                            Snackbar.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    android.util.Log.e("ProductsByCategory", "Load error (trying wrapped): ${t.message}", t)
                    // Try wrapped response
                    loadProductsWrapped(categoryId)
                }
            })
    }

    private fun loadProductsWrapped(categoryId: Int) {
        progressBar.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE

        RetrofitClient.apiService.getProductsByCategoryWrappedCall(categoryId)
            .enqueue(object : Callback<tam.dev.appshopdientu.model.ProductsResponse> {
                override fun onResponse(
                    call: Call<tam.dev.appshopdientu.model.ProductsResponse>,
                    response: Response<tam.dev.appshopdientu.model.ProductsResponse>
                ) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful) {
                        val products = response.body()?.extractProducts() ?: emptyList()
                        android.util.Log.d("ProductsByCategory", "Loaded ${products.size} products (wrapped)")

                        if (products.isEmpty()) {
                            tvEmpty.visibility = View.VISIBLE
                            tvEmpty.text = "Chưa có sản phẩm trong danh mục này"
                        } else {
                            adapter.updateData(products)
                        }
                    } else {
                        Snackbar.make(findViewById(android.R.id.content),
                            "Không thể tải sản phẩm",
                            Snackbar.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<tam.dev.appshopdientu.model.ProductsResponse>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    android.util.Log.e("ProductsByCategory", "Load wrapped error: ${t.message}", t)
                    Snackbar.make(findViewById(android.R.id.content),
                        "Lỗi kết nối: ${t.message}",
                        Snackbar.LENGTH_LONG).show()
                }
            })
    }
}

