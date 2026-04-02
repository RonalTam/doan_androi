package tam.dev.appshopdientu.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.model.Order
import java.text.NumberFormat
import java.util.Locale

class OrderAdapter(
    private val orders: List<Order>
) : RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCode: TextView = view.findViewById(R.id.tvCode)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvTotal: TextView = view.findViewById(R.id.tvTotal)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = orders[position]
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
        holder.tvCode.text = "Mã đơn: ${order.code}"
        holder.tvDate.text = "Ngày: ${order.createdAt.take(10)}"
        holder.tvTotal.text = "Tổng: ${formatter.format(order.totalAmount)} đ"
        holder.tvStatus.text = "Trạng thái: ${translateStatus(order.status)}"
    }

    override fun getItemCount(): Int = orders.size

    private fun translateStatus(status: String): String = when (status) {
        "PENDING" -> "Chờ xác nhận"
        "CONFIRMED" -> "Đã xác nhận"
        "SHIPPING" -> "Đang giao hàng"
        "DELIVERED" -> "Đã giao hàng"
        "CANCELLED" -> "Đã hủy"
        else -> status
    }
}

