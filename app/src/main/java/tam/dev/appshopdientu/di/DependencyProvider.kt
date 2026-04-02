package tam.dev.appshopdientu.di

import android.content.Context
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.data.repository.AuthRepository
import tam.dev.appshopdientu.data.repository.CartRepository
import tam.dev.appshopdientu.data.repository.CategoryRepository
import tam.dev.appshopdientu.data.repository.ProductRepository
import tam.dev.appshopdientu.utils.TokenManager
import tam.dev.appshopdientu.viewmodel.AuthViewModel
import tam.dev.appshopdientu.viewmodel.CartViewModel
import tam.dev.appshopdientu.viewmodel.ProductViewModel

object DependencyProvider {
    
    private var apiService: ApiService? = null
    private var productRepository: ProductRepository? = null
    private var categoryRepository: CategoryRepository? = null
    private var cartRepository: CartRepository? = null
    private var authRepository: AuthRepository? = null
    
    fun getApiService(): ApiService {
        if (apiService == null) {
            apiService = RetrofitClient.apiService
        }
        return apiService!!
    }
    
    fun getProductRepository(): ProductRepository {
        if (productRepository == null) {
            productRepository = ProductRepository(getApiService())
        }
        return productRepository!!
    }
    
    fun getCategoryRepository(): CategoryRepository {
        if (categoryRepository == null) {
            categoryRepository = CategoryRepository(getApiService())
        }
        return categoryRepository!!
    }
    
    fun getCartRepository(): CartRepository {
        if (cartRepository == null) {
            cartRepository = CartRepository(getApiService())
        }
        return cartRepository!!
    }
    
    fun getAuthRepository(context: Context): AuthRepository {
        if (authRepository == null) {
            authRepository = AuthRepository(getApiService(), TokenManager(context))
        }
        return authRepository!!
    }
    
    fun createProductViewModel(): ProductViewModel {
        return ProductViewModel(
            getProductRepository(),
            getCategoryRepository()
        )
    }
    
    fun createCartViewModel(): CartViewModel {
        return CartViewModel(getCartRepository())
    }
    
    fun createAuthViewModel(context: Context): AuthViewModel {
        return AuthViewModel(getAuthRepository(context))
    }
}