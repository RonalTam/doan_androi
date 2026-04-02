package tam.dev.appshopdientu.presenter

import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.contract.OrderContract
import tam.dev.appshopdientu.model.CheckoutRequest
import tam.dev.appshopdientu.model.Order

class OrderPresenter(
    private var view: OrderContract.View?,
    private val apiService: ApiService
) : OrderContract.Presenter {

    private val TAG = "OrderPresenter"

    override fun loadOrders() {
        view?.showLoading()
        apiService.getOrdersCall().enqueue(object : Callback<List<Order>> {
            override fun onResponse(call: Call<List<Order>>, response: Response<List<Order>>) {
                view?.hideLoading()
                if (response.isSuccessful) {
                    val orders = response.body() ?: emptyList()
                    Log.d(TAG, "Loaded ${orders.size} orders")
                    view?.showOrders(orders)
                } else {
                    Log.e(TAG, "Load orders failed: ${response.code()}")
                    view?.onError("Không thể tải đơn hàng")
                }
            }

            override fun onFailure(call: Call<List<Order>>, t: Throwable) {
                view?.hideLoading()
                Log.e(TAG, "Load orders error: ${t.message}", t)
                view?.onError("Lỗi kết nối: ${t.message}")
            }
        })
    }

    override fun createOrder(
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        note: String,
        paymentMethod: String,
        totalAmount: Double,
        userId: Int
    ) {
        view?.showLoading()

        Log.d(TAG, "Checkout via /api/checkout (JSON API)")

        // Create checkout request
        val checkoutRequest = CheckoutRequest(
            customerName = customerName,
            customerPhone = customerPhone,
            customerAddress = customerAddress,
            note = note,
            paymentMethod = paymentMethod
        )

        // Use new /api/checkout endpoint (trả về Order JSON)
        apiService.checkoutCall(checkoutRequest).enqueue(object : Callback<Order> {
            override fun onResponse(call: Call<Order>, response: Response<Order>) {
                view?.hideLoading()

                if (response.isSuccessful && response.body() != null) {
                    val order = response.body()!!
                    Log.d(TAG, "Checkout success: Order ${order.code}")
                    view?.onOrderCreated(order)
                } else {
                    val error = response.errorBody()?.string() ?: "HTTP ${response.code()}"
                    Log.e(TAG, "Checkout failed: $error")
                    view?.onError("Không thể đặt hàng (${response.code()})")
                }
            }

            override fun onFailure(call: Call<Order>, t: Throwable) {
                view?.hideLoading()
                Log.e(TAG, "Checkout error: ${t.message}", t)
                view?.onError("Lỗi kết nối: ${t.message}")
            }
        })
    }

    override fun detachView() {
        view = null
    }
}
