package tam.dev.appshopdientu.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.contract.CartContract
import tam.dev.appshopdientu.model.CartItem
import tam.dev.appshopdientu.presenter.CartPresenter
import tam.dev.appshopdientu.view.adapter.CartAdapter
import java.text.NumberFormat
import java.util.Locale

class CartActivity : AppCompatActivity(), CartContract.View {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvTotal: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var btnCheckout: Button
    private lateinit var presenter: CartPresenter
    private lateinit var adapter: CartAdapter
    private val cartItems = mutableListOf<CartItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Giỏ hàng"

        recyclerView = findViewById(R.id.recyclerViewCart)
        progressBar = findViewById(R.id.progressBar)
        tvTotal = findViewById(R.id.tvTotal)
        tvEmpty = findViewById(R.id.tvEmpty)
        btnCheckout = findViewById(R.id.btnCheckout)

        // Initialize presenter
        presenter = CartPresenter(this, RetrofitClient.apiService)

        adapter = CartAdapter(
            cartItems,
            onIncrease = { item ->
                presenter.updateCartItem(item.id, item.quantity + 1)
            },
            onDecrease = { item ->
                if (item.quantity > 1) {
                    presenter.updateCartItem(item.id, item.quantity - 1)
                } else {
                    presenter.deleteCartItem(item.id)
                }
            },
            onDelete = { item ->
                presenter.deleteCartItem(item.id)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        presenter.loadCart()

        btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Snackbar.make(findViewById(android.R.id.content), "Giỏ hàng trống!", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            startActivity(Intent(this, CheckoutActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        presenter.loadCart()
    }

    private fun updateTotal() {
        val total = cartItems.sumOf { (it.product?.price ?: 0.0) * it.quantity }
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
        tvTotal.text = "Tổng: ${formatter.format(total)} đ"
    }

    override fun showLoading() {
        progressBar.visibility = View.VISIBLE
    }

    override fun hideLoading() {
        progressBar.visibility = View.GONE
    }

    override fun showCartItems(items: List<CartItem>) {
        tvEmpty.visibility = View.GONE
        recyclerView.visibility = View.VISIBLE
        cartItems.clear()
        cartItems.addAll(items)
        adapter.notifyDataSetChanged()
        updateTotal()
    }

    override fun onItemDeleted(cartItemId: Int) {
        // Item already deleted and cart reloaded from server response
    }

    override fun onItemUpdated(cartItemId: Int) {
        // Item already updated and cart reloaded from server response
    }

    override fun onError(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show()
    }

    override fun showEmptyCart() {
        recyclerView.visibility = View.GONE
        tvEmpty.visibility = View.VISIBLE
        tvTotal.text = "Tổng: 0 đ"
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }
}

