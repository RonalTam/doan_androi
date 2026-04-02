package tam.dev.appshopdientu.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.model.CartResponse
import tam.dev.appshopdientu.utils.Resource

class CartRepository(
    private val apiService: ApiService
) {

    suspend fun getCart(): Flow<Resource<CartResponse>> = flow {
        try {
            emit(Resource.Loading())
            val cartResponse = apiService.getCart()
            if (cartResponse.success) {
                emit(Resource.Success(cartResponse))
            } else {
                emit(Resource.Success(CartResponse(success = true, cartItems = emptyList(), cartTotal = 0.0)))
            }
        } catch (e: Exception) {
            when {
                e.message?.contains("401") == true -> {
                    emit(Resource.Error("Vui lòng đăng nhập lại để xem giỏ hàng"))
                }
                e.message?.contains("404") == true -> {
                    emit(Resource.Error("API giỏ hàng chưa sẵn sàng"))
                }
                else -> {
                    emit(Resource.Error(e.message ?: "Lỗi kết nối"))
                }
            }
        }
    }

    suspend fun addToCart(productId: Int, quantity: Int): Flow<Resource<CartResponse>> = flow {
        try {
            emit(Resource.Loading())
            val body = mapOf("productId" to productId, "quantity" to quantity)
            val cartResponse = apiService.addToCart(body)
            if (cartResponse.success == true) {
                emit(Resource.Success(cartResponse))
            } else {
                emit(Resource.Error("Không thể thêm vào giỏ hàng"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Lỗi kết nối"))
        }
    }

    suspend fun updateCartItem(cartItemId: Int, quantity: Int): Flow<Resource<CartResponse>> = flow {
        try {
            emit(Resource.Loading())
            val body = mapOf("quantity" to quantity)
            val cartResponse = apiService.updateCartItem(cartItemId, body)
            if (cartResponse.success == true) {
                emit(Resource.Success(cartResponse))
            } else {
                emit(Resource.Error("Không thể cập nhật số lượng"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Lỗi kết nối"))
        }
    }

    suspend fun removeFromCart(cartItemId: Int): Flow<Resource<CartResponse>> = flow {
        try {
            emit(Resource.Loading())
            val cartResponse = apiService.removeFromCart(cartItemId)
            if (cartResponse.success == true) {
                emit(Resource.Success(cartResponse))
            } else {
                emit(Resource.Error("Không thể xóa sản phẩm"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Lỗi kết nối"))
        }
    }
}