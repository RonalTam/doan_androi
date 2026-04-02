package tam.dev.appshopdientu.presenter

import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.contract.CartContract
import tam.dev.appshopdientu.model.CartResponse

class CartPresenter(
    private var view: CartContract.View?,
    private val apiService: ApiService
) : CartContract.Presenter {

    private val TAG = "CartPresenter"

    override fun loadCart() {
        view?.showLoading()
        apiService.getCartCall().enqueue(object : Callback<CartResponse> {
            override fun onResponse(call: Call<CartResponse>, response: Response<CartResponse>) {
                view?.hideLoading()
                when (response.code()) {
                    200 -> {
                        val cartResponse = response.body()
                        if (cartResponse != null && cartResponse.success) {
                            val items = cartResponse.cartItems
                            Log.d(TAG, "Cart loaded: ${items.size} items, total: ${cartResponse.cartTotal}")
                            if (items.isEmpty()) {
                                view?.showEmptyCart()
                            } else {
                                view?.showCartItems(items)
                            }
                        } else {
                            view?.showEmptyCart()
                        }
                    }
                    401 -> {
                        Log.e(TAG, "401 Unauthorized - Chưa đăng nhập hoặc session hết hạn")
                        view?.showEmptyCart()
                        view?.onError("Vui lòng đăng nhập lại để xem giỏ hàng")
                    }
                    404 -> {
                        Log.e(TAG, "404 Not Found - API chưa tồn tại")
                        view?.showEmptyCart()
                        view?.onError("API giỏ hàng chưa sẵn sàng")
                    }
                    else -> {
                        Log.e(TAG, "Load cart failed: HTTP ${response.code()}")
                        view?.showEmptyCart()
                        view?.onError("Không thể tải giỏ hàng (Lỗi ${response.code()})")
                    }
                }
            }

            override fun onFailure(call: Call<CartResponse>, t: Throwable) {
                view?.hideLoading()
                Log.e(TAG, "Load cart error: ${t.message}", t)
                view?.showEmptyCart()
                view?.onError("Lỗi kết nối: ${t.message}")
            }
        })
    }

    override fun deleteCartItem(cartItemId: Int) {
        apiService.removeFromCartCall(cartItemId).enqueue(object : Callback<CartResponse> {
            override fun onResponse(call: Call<CartResponse>, response: Response<CartResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Log.d(TAG, "Item removed: id=$cartItemId")
                    view?.onItemDeleted(cartItemId)
                    // Show updated cart from response
                    response.body()?.let { cartResponse ->
                        if (cartResponse.cartItems.isEmpty()) {
                            view?.showEmptyCart()
                        } else {
                            view?.showCartItems(cartResponse.cartItems)
                        }
                    }
                } else {
                    Log.e(TAG, "Delete item failed: ${response.code()}")
                    view?.onError("Không thể xóa sản phẩm")
                }
            }

            override fun onFailure(call: Call<CartResponse>, t: Throwable) {
                Log.e(TAG, "Delete item error: ${t.message}", t)
                view?.onError("Lỗi kết nối: ${t.message}")
            }
        })
    }

    override fun updateCartItem(cartItemId: Int, quantity: Int) {
        val body = mapOf("quantity" to quantity)
        apiService.updateCartItemCall(cartItemId, body).enqueue(object : Callback<CartResponse> {
            override fun onResponse(call: Call<CartResponse>, response: Response<CartResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Log.d(TAG, "Item updated: id=$cartItemId, quantity=$quantity")
                    view?.onItemUpdated(cartItemId)
                    // Show updated cart from response
                    response.body()?.let { cartResponse ->
                        view?.showCartItems(cartResponse.cartItems)
                    }
                } else {
                    Log.e(TAG, "Update item failed: ${response.code()}")
                    view?.onError("Không thể cập nhật số lượng")
                }
            }

            override fun onFailure(call: Call<CartResponse>, t: Throwable) {
                Log.e(TAG, "Update item error: ${t.message}", t)
                view?.onError("Lỗi kết nối: ${t.message}")
            }
        })
    }

    override fun detachView() {
        view = null
    }
}

