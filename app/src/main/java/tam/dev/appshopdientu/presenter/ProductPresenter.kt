package tam.dev.appshopdientu.presenter

import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.contract.ProductContract
import tam.dev.appshopdientu.model.CartResponse
import tam.dev.appshopdientu.model.Product

class ProductPresenter(
    private var view: ProductContract.View?,
    private val apiService: ApiService
) : ProductContract.Presenter {

    override fun loadProducts() {
        view?.showLoading()
        apiService.getProductsCall().enqueue(object : Callback<List<Product>> {
            override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                view?.hideLoading()
                if (response.isSuccessful) {
                    val products = response.body() ?: emptyList()
                    Log.d("ProductPresenter", "Loaded ${products.size} products")
                    products.firstOrNull()?.let {
                        Log.d("ProductPresenter", "First product: name=${it.name}, thumbnail='${it.thumbnail}'")
                    }
                    view?.showProducts(products)
                } else {
                    Log.e("ProductPresenter", "Load products failed: ${response.code()}")
                    view?.onError("Không thể tải danh sách sản phẩm.")
                }
            }

            override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                view?.hideLoading()
                Log.e("ProductPresenter", "Load products error (trying wrapped response): ${t.message}", t)

                // Try wrapped response format
                loadProductsWrapped()
            }
        })
    }

    private fun loadProductsWrapped() {
        view?.showLoading()
        apiService.getProductsWrappedCall().enqueue(object : Callback<tam.dev.appshopdientu.model.ProductsResponse> {
            override fun onResponse(call: Call<tam.dev.appshopdientu.model.ProductsResponse>, response: Response<tam.dev.appshopdientu.model.ProductsResponse>) {
                view?.hideLoading()
                if (response.isSuccessful) {
                    val products = response.body()?.extractProducts() ?: emptyList()
                    Log.d("ProductPresenter", "Loaded ${products.size} products (wrapped)")
                    view?.showProducts(products)
                } else {
                    Log.e("ProductPresenter", "Load products wrapped failed: ${response.code()}")
                    view?.onError("Không thể tải danh sách sản phẩm.")
                }
            }

            override fun onFailure(call: Call<tam.dev.appshopdientu.model.ProductsResponse>, t: Throwable) {
                view?.hideLoading()
                Log.e("ProductPresenter", "Load products wrapped error: ${t.message}", t)
                view?.onError("Lỗi kết nối: ${t.message}")
            }
        })
    }

    override fun loadProductById(id: Int) {
        view?.showLoading()
        apiService.getProductByIdCall(id).enqueue(object : Callback<Product> {
            override fun onResponse(call: Call<Product>, response: Response<Product>) {
                view?.hideLoading()
                if (response.isSuccessful) {
                    response.body()?.let {
                        Log.d("ProductPresenter", "Loaded product: ${it.name}")
                        view?.showProduct(it)
                    } ?: view?.onError("Không tìm thấy sản phẩm.")
                } else {
                    Log.e("ProductPresenter", "Load product failed: ${response.code()}")
                    view?.onError("Không tìm thấy sản phẩm.")
                }
            }

            override fun onFailure(call: Call<Product>, t: Throwable) {
                view?.hideLoading()
                Log.e("ProductPresenter", "Load product error: ${t.message}", t)
                view?.onError("Lỗi kết nối: ${t.message}")
            }
        })
    }

    override fun addToCart(productId: Int, quantity: Int) {
        Log.d("ProductPresenter", "Adding to cart: productId=$productId, quantity=$quantity")
        val body = mapOf("productId" to productId, "quantity" to quantity)
        apiService.addToCartCall(body).enqueue(object : Callback<CartResponse> {
            override fun onResponse(call: Call<CartResponse>, response: Response<CartResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Log.d("ProductPresenter", "Add to cart success")
                    view?.onAddToCartSuccess()
                } else {
                    val error = response.errorBody()?.string() ?: "Unknown error"
                    Log.e("ProductPresenter", "Add to cart failed: ${response.code()} - $error")
                    view?.onError("Không thể thêm vào giỏ hàng")
                }
            }

            override fun onFailure(call: Call<CartResponse>, t: Throwable) {
                Log.e("ProductPresenter", "Add to cart error: ${t.message}", t)
                view?.onError("Lỗi kết nối: ${t.message}")
            }
        })
    }

    override fun onDestroy() {
        view = null
    }
}

