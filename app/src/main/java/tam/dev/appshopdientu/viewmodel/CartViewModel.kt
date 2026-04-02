package tam.dev.appshopdientu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tam.dev.appshopdientu.data.repository.CartRepository
import tam.dev.appshopdientu.model.CartItem
import tam.dev.appshopdientu.model.CartResponse
import tam.dev.appshopdientu.utils.Resource

class CartViewModel(
    private val repository: CartRepository
) : ViewModel() {

    private val _cartState = MutableStateFlow<Resource<CartResponse>>(Resource.Loading())
    val cartState: StateFlow<Resource<CartResponse>> = _cartState.asStateFlow()

    private val _updateResult = MutableStateFlow<Resource<String>?>(null)
    val updateResult: StateFlow<Resource<String>?> = _updateResult.asStateFlow()

    fun loadCart() {
        viewModelScope.launch {
            repository.getCart().collect { result ->
                _cartState.value = result
            }
        }
    }

    fun addToCart(productId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.addToCart(productId, quantity).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _updateResult.value = Resource.Success("Đã thêm vào giỏ hàng")
                        // Reload cart to get updated data
                        loadCart()
                    }
                    is Resource.Error -> {
                        _updateResult.value = Resource.Error(result.message ?: "Lỗi không xác định")
                    }
                    is Resource.Loading -> {
                        _updateResult.value = Resource.Loading()
                    }
                }
            }
        }
    }

    fun updateCartItem(cartItemId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartItem(cartItemId, quantity).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _updateResult.value = Resource.Success("Đã cập nhật số lượng")
                        // Update cart state with new data
                        _cartState.value = Resource.Success(result.data!!)
                    }
                    is Resource.Error -> {
                        _updateResult.value = Resource.Error(result.message ?: "Lỗi không xác định")
                    }
                    is Resource.Loading -> {
                        _updateResult.value = Resource.Loading()
                    }
                }
            }
        }
    }

    fun removeFromCart(cartItemId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _updateResult.value = Resource.Success("Đã xóa sản phẩm")
                        // Update cart state with new data
                        _cartState.value = Resource.Success(result.data!!)
                    }
                    is Resource.Error -> {
                        _updateResult.value = Resource.Error(result.message ?: "Lỗi không xác định")
                    }
                    is Resource.Loading -> {
                        _updateResult.value = Resource.Loading()
                    }
                }
            }
        }
    }

    fun clearUpdateResult() {
        _updateResult.value = null
    }

    fun getTotalPrice(cartItems: List<CartItem>): Double {
        return cartItems.sumOf { item ->
            (item.product?.price ?: 0.0) * item.quantity
        }
    }

    fun getTotalItems(cartItems: List<CartItem>): Int {
        return cartItems.sumOf { it.quantity }
    }
}