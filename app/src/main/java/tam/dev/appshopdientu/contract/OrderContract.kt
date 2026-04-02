package tam.dev.appshopdientu.contract

import tam.dev.appshopdientu.model.Order

interface OrderContract {
    interface View {
        fun showLoading()
        fun hideLoading()
        fun showOrders(orders: List<Order>)
        fun onOrderCreated(order: Order)
        fun onError(message: String)
    }

    interface Presenter {
        fun loadOrders()
        fun createOrder(
            customerName: String,
            customerPhone: String,
            customerAddress: String,
            note: String,
            paymentMethod: String,
            totalAmount: Double,
            userId: Int
        )
        fun detachView()
    }
}

