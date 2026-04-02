package tam.dev.appshopdientu.contract

import tam.dev.appshopdientu.model.Product

interface ProductContract {
    interface View {
        fun showLoading()
        fun hideLoading()
        fun showProducts(products: List<Product>)
        fun showProduct(product: Product)
        fun onAddToCartSuccess()
        fun onError(message: String)
    }

    interface Presenter {
        fun loadProducts()
        fun loadProductById(id: Int)
        fun addToCart(productId: Int, quantity: Int)
        fun onDestroy()
    }
}

