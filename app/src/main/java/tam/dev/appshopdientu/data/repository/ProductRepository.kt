package tam.dev.appshopdientu.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.model.CartResponse
import tam.dev.appshopdientu.model.Product
import tam.dev.appshopdientu.utils.Resource

class ProductRepository(
    private val apiService: ApiService
) {

    suspend fun getProducts(forceRefresh: Boolean = false): Flow<Resource<List<Product>>> = flow {
        try {
            emit(Resource.Loading())
            
            // Try direct array response first
            try {
                val products = apiService.getProducts()
                emit(Resource.Success(products))
            } catch (e: Exception) {
                // Try wrapped response
                try {
                    val wrappedResponse = apiService.getProductsWrapped()
                    val products = wrappedResponse.extractProducts()
                    emit(Resource.Success(products))
                } catch (e2: Exception) {
                    emit(Resource.Error("Không thể tải danh sách sản phẩm"))
                }
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Lỗi không xác định"))
        }
    }

    suspend fun getProductById(id: Int): Flow<Resource<Product>> = flow {
        try {
            emit(Resource.Loading())
            val product = apiService.getProductById(id)
            emit(Resource.Success(product))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Không tìm thấy sản phẩm"))
        }
    }

    suspend fun getProductsByCategory(categoryId: Int): Flow<Resource<List<Product>>> = flow {
        try {
            emit(Resource.Loading())
            
            // Try direct array response first
            try {
                val products = apiService.getProductsByCategory(categoryId)
                emit(Resource.Success(products))
            } catch (e: Exception) {
                // Try wrapped response
                try {
                    val wrappedResponse = apiService.getProductsByCategoryWrapped(categoryId)
                    val products = wrappedResponse.extractProducts()
                    emit(Resource.Success(products))
                } catch (e2: Exception) {
                    emit(Resource.Error("Không thể tải sản phẩm theo danh mục"))
                }
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Lỗi không xác định"))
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
            emit(Resource.Error(e.message ?: "Lỗi không xác định"))
        }
    }
}