package tam.dev.appshopdientu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tam.dev.appshopdientu.data.repository.CategoryRepository
import tam.dev.appshopdientu.data.repository.ProductRepository
import tam.dev.appshopdientu.model.Category
import tam.dev.appshopdientu.model.Product
import tam.dev.appshopdientu.utils.Resource

class ProductViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _products = MutableStateFlow<Resource<List<Product>>>(Resource.Loading())
    val products: StateFlow<Resource<List<Product>>> = _products.asStateFlow()

    private val _categories = MutableStateFlow<Resource<List<Category>>>(Resource.Loading())
    val categories: StateFlow<Resource<List<Category>>> = _categories.asStateFlow()

    private val _selectedProduct = MutableStateFlow<Resource<Product>?>(null)
    val selectedProduct: StateFlow<Resource<Product>?> = _selectedProduct.asStateFlow()

    private val _addToCartResult = MutableStateFlow<Resource<String>?>(null)
    val addToCartResult: StateFlow<Resource<String>?> = _addToCartResult.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun loadProducts(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (forceRefresh) {
                _isRefreshing.value = true
            }
            productRepository.getProducts(forceRefresh).collect { result ->
                _products.value = result
                if (forceRefresh) {
                    _isRefreshing.value = false
                }
            }
        }
    }

    fun loadCategories(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            categoryRepository.getCategories(forceRefresh).collect { result ->
                _categories.value = result
            }
        }
    }

    fun loadProductById(id: Int) {
        viewModelScope.launch {
            productRepository.getProductById(id).collect { result ->
                _selectedProduct.value = result
            }
        }
    }

    fun loadProductsByCategory(categoryId: Int) {
        viewModelScope.launch {
            productRepository.getProductsByCategory(categoryId).collect { result ->
                _products.value = result
            }
        }
    }

    fun addToCart(productId: Int, quantity: Int) {
        viewModelScope.launch {
            productRepository.addToCart(productId, quantity).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _addToCartResult.value = Resource.Success("Đã thêm vào giỏ hàng")
                    }
                    is Resource.Error -> {
                        _addToCartResult.value = Resource.Error(result.message ?: "Lỗi không xác định")
                    }
                    is Resource.Loading -> {
                        _addToCartResult.value = Resource.Loading()
                    }
                }
            }
        }
    }

    fun searchProducts(query: String, allProducts: List<Product>): List<Product> {
        return if (query.isEmpty()) {
            allProducts
        } else {
            allProducts.filter { product ->
                product.name.contains(query, ignoreCase = true) ||
                product.description.contains(query, ignoreCase = true)
            }
        }
    }

    fun refreshData() {
        loadProducts(forceRefresh = true)
        loadCategories(forceRefresh = true)
    }

    fun clearAddToCartResult() {
        _addToCartResult.value = null
    }
}