package tam.dev.appshopdientu.api

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.*
import tam.dev.appshopdientu.model.*

interface ApiService {

    // Auth - theo Postman
    @POST("api/auth/login")
    @Headers("Content-Type: application/json")
    suspend fun login(@Body body: Map<String, String>): LoginResponse

    @POST("api/auth/login")
    @Headers("Content-Type: application/json")
    fun loginCall(@Body body: Map<String, String>): Call<LoginResponse>

    // Register endpoint - thử nhiều variants
    @POST("api/auth/register")
    @Headers("Content-Type: application/json")
    suspend fun register(@Body body: Map<String, String>): LoginResponse

    @POST("api/auth/register")
    @Headers("Content-Type: application/json")
    fun registerCall(@Body body: Map<String, String>): Call<LoginResponse>

    // Fallback: thử endpoint /register trực tiếp
    @POST("register")
    @Headers("Content-Type: application/json")
    suspend fun registerDirect(@Body body: Map<String, String>): LoginResponse

    // Products - Support both direct array and wrapped object
    @GET("api/products")
    suspend fun getProducts(): List<Product>

    @GET("api/products")
    fun getProductsCall(): Call<List<Product>>

    @GET("api/products")
    suspend fun getProductsWrapped(): ProductsResponse

    @GET("api/products")
    fun getProductsWrappedCall(): Call<ProductsResponse>

    @GET("api/products/{id}")
    suspend fun getProductById(@Path("id") id: Int): Product

    @GET("api/products/{id}")
    fun getProductByIdCall(@Path("id") id: Int): Call<Product>

    @GET("api/products")
    suspend fun getProductsByCategory(@Query("categoryId") categoryId: Int): List<Product>

    @GET("api/products")
    fun getProductsByCategoryCall(@Query("categoryId") categoryId: Int): Call<List<Product>>

    @GET("api/products")
    suspend fun getProductsByCategoryWrapped(@Query("categoryId") categoryId: Int): ProductsResponse

    @GET("api/products")
    fun getProductsByCategoryWrappedCall(@Query("categoryId") categoryId: Int): Call<ProductsResponse>

    // Categories - Support both formats
    @GET("api/categories")
    suspend fun getCategories(): List<Category>

    @GET("api/categories")
    fun getCategoriesCall(): Call<List<Category>>

    @GET("api/categories")
    suspend fun getCategoriesWrapped(): CategoriesResponse

    @GET("api/categories")
    fun getCategoriesWrappedCall(): Call<CategoriesResponse>

    // Cart API - Theo backend mới (trả về object chứa cartItems)
    @GET("api/cart")
    suspend fun getCart(): CartResponse

    @GET("api/cart")
    fun getCartCall(): Call<CartResponse>

    @POST("api/cart/add")
    @Headers("Content-Type: application/json")
    suspend fun addToCart(@Body body: Map<String, Int>): CartResponse

    @POST("api/cart/add")
    @Headers("Content-Type: application/json")
    fun addToCartCall(@Body body: Map<String, Int>): Call<CartResponse>

    @PUT("api/cart/update/{id}")
    @Headers("Content-Type: application/json")
    suspend fun updateCartItem(
        @Path("id") id: Int,
        @Body body: Map<String, Int>
    ): CartResponse

    @PUT("api/cart/update/{id}")
    @Headers("Content-Type: application/json")
    fun updateCartItemCall(
        @Path("id") id: Int,
        @Body body: Map<String, Int>
    ): Call<CartResponse>

    @DELETE("api/cart/remove/{id}")
    suspend fun removeFromCart(@Path("id") id: Int): CartResponse

    @DELETE("api/cart/remove/{id}")
    fun removeFromCartCall(@Path("id") id: Int): Call<CartResponse>

    // Orders - theo Postman
    @GET("api/orders")
    suspend fun getOrders(): List<Order>

    @GET("api/orders")
    fun getOrdersCall(): Call<List<Order>>

    @GET("api/orders/{id}")
    suspend fun getOrderById(@Path("id") id: Int): Order

    @GET("api/orders/{id}")
    fun getOrderByIdCall(@Path("id") id: Int): Call<Order>

    // Checkout API - Theo backend mới
    @GET("api/checkout")
    suspend fun getCheckoutInfo(): CartResponse  // Lấy thông tin checkout

    @GET("api/checkout")
    fun getCheckoutInfoCall(): Call<CartResponse>

    @POST("api/checkout")
    @Headers("Content-Type: application/json")
    suspend fun checkout(@Body request: CheckoutRequest): Order  // Đặt hàng và trả về Order

    @POST("api/checkout")
    @Headers("Content-Type: application/json")
    fun checkoutCall(@Body request: CheckoutRequest): Call<Order>

    // Fallback: Form-based checkout (nếu /api/checkout chưa có)
    @POST("shop/checkout")
    @FormUrlEncoded
    fun checkoutForm(
        @Field("customerName") customerName: String,
        @Field("customerPhone") customerPhone: String,
        @Field("customerAddress") customerAddress: String,
        @Field("note") note: String,
        @Field("paymentMethod") paymentMethod: String
    ): Call<ResponseBody>
}

