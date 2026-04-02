package tam.dev.appshopdientu.view.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.contract.CartContract
import tam.dev.appshopdientu.model.CartItem
import tam.dev.appshopdientu.presenter.CartPresenter
import tam.dev.appshopdientu.view.CheckoutActivity
import tam.dev.appshopdientu.view.adapter.CartAdapter
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment(), CartContract.View {

    private lateinit var rvCart: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvTotal: TextView
    private lateinit var tvEmptyCart: TextView
    private lateinit var btnCheckout: Button
    private lateinit var presenter: CartPresenter
    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_cart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        rvCart = view.findViewById(R.id.rvCart)
        progressBar = view.findViewById(R.id.progressBar)
        tvTotal = view.findViewById(R.id.tvTotal)
        tvEmptyCart = view.findViewById(R.id.tvEmptyCart)
        btnCheckout = view.findViewById(R.id.btnCheckout)

        // Setup adapter
        adapter = CartAdapter(
            onIncrease = { cartItem ->
                presenter.updateCartItem(cartItem.id, cartItem.quantity + 1)
            },
            onDecrease = { cartItem ->
                if (cartItem.quantity > 1) {
                    presenter.updateCartItem(cartItem.id, cartItem.quantity - 1)
                }
            },
            onDelete = { cartItem ->
                presenter.deleteCartItem(cartItem.id)
            }
        )

        // Setup RecyclerView
        rvCart.layoutManager = LinearLayoutManager(requireContext())
        rvCart.adapter = adapter

        // Checkout button
        btnCheckout.setOnClickListener {
            startActivity(Intent(requireContext(), CheckoutActivity::class.java))
        }

        // Initialize presenter
        presenter = CartPresenter(this, RetrofitClient.apiService)
        presenter.loadCart()
    }

    override fun onResume() {
        super.onResume()
        presenter.loadCart()
    }

    override fun showLoading() {
        progressBar.visibility = View.VISIBLE
    }

    override fun hideLoading() {
        progressBar.visibility = View.GONE
    }

    override fun showCartItems(items: List<CartItem>) {
        if (items.isEmpty()) {
            showEmptyCart()
        } else {
            rvCart.visibility = View.VISIBLE
            tvTotal.visibility = View.VISIBLE
            btnCheckout.visibility = View.VISIBLE
            tvEmptyCart.visibility = View.GONE

            adapter.updateItems(items)

            // Calculate total
            val total = items.sumOf { (it.product?.price?.toDouble() ?: 0.0) * it.quantity }
            val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
            tvTotal.text = "Tổng: ${formatter.format(total)}"
        }
    }

    override fun showEmptyCart() {
        rvCart.visibility = View.GONE
        tvTotal.visibility = View.GONE
        btnCheckout.visibility = View.GONE
        tvEmptyCart.visibility = View.VISIBLE
    }

    override fun onItemDeleted(cartItemId: Int) {
        presenter.loadCart()
    }

    override fun onItemUpdated(cartItemId: Int) {
        presenter.loadCart()
    }

    override fun onError(message: String) {
        view?.let {
            Snackbar.make(it, message, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.detachView()
    }
}

