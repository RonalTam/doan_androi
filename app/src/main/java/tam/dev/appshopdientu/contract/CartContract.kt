package tam.dev.appshopdientu.contract

import tam.dev.appshopdientu.model.CartItem

interface CartContract {
    interface View {
        fun showLoading()
        fun hideLoading()
        fun showCartItems(items: List<CartItem>)
        fun onItemDeleted(cartItemId: Int)
        fun onItemUpdated(cartItemId: Int)
        fun onError(message: String)
        fun showEmptyCart()
    }

    interface Presenter {
        fun loadCart()
        fun deleteCartItem(cartItemId: Int)
        fun updateCartItem(cartItemId: Int, quantity: Int)
        fun detachView()
    }
}

