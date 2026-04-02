package tam.dev.appshopdientu.view

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.snackbar.Snackbar
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.contract.CartContract
import tam.dev.appshopdientu.contract.OrderContract
import tam.dev.appshopdientu.model.CartItem
import tam.dev.appshopdientu.model.CreateOrderRequest
import tam.dev.appshopdientu.model.Order
import tam.dev.appshopdientu.model.OrderItemRequest
import tam.dev.appshopdientu.presenter.CartPresenter
import tam.dev.appshopdientu.presenter.OrderPresenter
import tam.dev.appshopdientu.utils.TokenManager

class CheckoutActivity : AppCompatActivity(), OrderContract.View, CartContract.View {

    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etAddress: EditText
    private lateinit var etNote: EditText
    private lateinit var btnPlaceOrder: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var orderPresenter: OrderPresenter
    private lateinit var cartPresenter: CartPresenter
    private lateinit var tokenManager: TokenManager
    private var cartItems: List<CartItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        tokenManager = TokenManager(this)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Đặt hàng"

        etName = findViewById(R.id.etName)
        etPhone = findViewById(R.id.etPhone)
        etAddress = findViewById(R.id.etAddress)
        etNote = findViewById(R.id.etNote)
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder)
        progressBar = findViewById(R.id.progressBar)

        // Pre-fill user info
        etName.setText(tokenManager.getUserName())

        orderPresenter = OrderPresenter(this, RetrofitClient.apiService)
        cartPresenter = CartPresenter(this, RetrofitClient.apiService)

        // Load cart to build order items
        cartPresenter.loadCart()

        btnPlaceOrder.setOnClickListener {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val note = etNote.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                showSnackbar("Vui lòng nhập đầy đủ thông tin")
                return@setOnClickListener
            }
            if (cartItems.isEmpty()) {
                showSnackbar("Giỏ hàng trống!")
                return@setOnClickListener
            }

            // Calculate total from cart
            val totalAmount = cartItems.sumOf {
                (it.product?.price ?: 0.0) * it.quantity
            }

            val userId = tokenManager.getUserId()
            if (userId == 0) {
                showSnackbar("Vui lòng đăng nhập lại")
                return@setOnClickListener
            }

            // Call createOrder with all parameters
            orderPresenter.createOrder(
                customerName = name,
                customerPhone = phone,
                customerAddress = address,
                note = note,
                paymentMethod = "COD",
                totalAmount = totalAmount,
                userId = userId
            )
        }
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show()
    }

    override fun showLoading() {
        progressBar.visibility = View.VISIBLE
        btnPlaceOrder.isEnabled = false
    }

    override fun hideLoading() {
        progressBar.visibility = View.GONE
        btnPlaceOrder.isEnabled = true
    }

    override fun showOrders(orders: List<Order>) {}

    override fun onOrderCreated(order: Order) {
        showSnackbar("Đặt hàng thành công! Mã đơn: ${order.code}")
        finish()
    }

    override fun onError(message: String) {
        showSnackbar(message)
    }

    // CartContract.View
    override fun showCartItems(items: List<CartItem>) { cartItems = items }
    override fun onItemDeleted(cartItemId: Int) {}
    override fun onItemUpdated(cartItemId: Int) {}
    override fun showEmptyCart() { cartItems = emptyList() }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        orderPresenter.detachView()
        cartPresenter.detachView()
    }
}
