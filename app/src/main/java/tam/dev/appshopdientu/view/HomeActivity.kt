package tam.dev.appshopdientu.view

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.contract.ProductContract
import tam.dev.appshopdientu.model.Product
import tam.dev.appshopdientu.presenter.ProductPresenter
import tam.dev.appshopdientu.utils.TokenManager
import tam.dev.appshopdientu.view.adapter.ProductAdapter

class HomeActivity : AppCompatActivity(), ProductContract.View {

    private lateinit var rvProducts: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvWelcome: TextView
    private lateinit var fabCart: FloatingActionButton
    private lateinit var presenter: ProductPresenter
    private lateinit var adapter: ProductAdapter
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        tokenManager = TokenManager(this)

        // Setup toolbar
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Thế Giới Mua Sắm"

        // Initialize views
        rvProducts = findViewById(R.id.rvProducts)
        progressBar = findViewById(R.id.progressBar)
        tvWelcome = findViewById(R.id.tvWelcome)
        fabCart = findViewById(R.id.fabCart)

        // Set welcome message
        val userName = tokenManager.getUserName()
        tvWelcome.text = if (userName.isNotEmpty()) {
            "Xin chào, $userName!"
        } else {
            "Xin chào!"
        }

        // Setup adapter with add to cart callback
        adapter = ProductAdapter(
            products = emptyList(),
            onClick = { product ->
                val intent = Intent(this, ProductDetailActivity::class.java)
                intent.putExtra("PRODUCT_ID", product.id)
                startActivity(intent)
            },
            onAddToCart = { product ->
                presenter.addToCart(product.id, 1)
            }
        )

        // Setup RecyclerView
        rvProducts.layoutManager = GridLayoutManager(this, 2)
        rvProducts.adapter = adapter

        // Setup FAB
        fabCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        // Check network status - TEMPORARILY DISABLED to avoid crash
        // TODO: Re-enable after confirming permissions work
        /*
        val networkStatus = NetworkUtils.getNetworkStatus(this)
        Log.d("HomeActivity", "Network: $networkStatus")

        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, "⚠️ Không có kết nối internet - Hình ảnh có thể không hiển thị", Toast.LENGTH_LONG).show()
        }
        */

        // Initialize presenter and load products
        presenter = ProductPresenter(this, RetrofitClient.apiService)
        presenter.loadProducts()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_cart -> {
                startActivity(Intent(this, CartActivity::class.java))
                true
            }
            R.id.action_categories -> {
                startActivity(Intent(this, CategoryActivity::class.java))
                true
            }
            R.id.action_orders -> {
                startActivity(Intent(this, OrderHistoryActivity::class.java))
                true
            }
            R.id.action_logout -> {
                tokenManager.clearAll()
                RetrofitClient.clearCookies()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun showLoading() {
        progressBar.visibility = View.VISIBLE
    }

    override fun hideLoading() {
        progressBar.visibility = View.GONE
    }

    override fun showProducts(products: List<Product>) {
        adapter.updateData(products)
    }

    override fun showProduct(product: Product) {}

    override fun onAddToCartSuccess() {
        Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show()
    }

    override fun onError(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.onDestroy()
    }
}

