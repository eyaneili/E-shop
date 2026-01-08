package tn.rnu.isetr.eshop_pro.ui.order

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.eshop_pro.R
import tn.rnu.isetr.eshop_pro.domain.model.Order

class OrderAdapter(
    private val orders: List<Order>
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderId: TextView = itemView.findViewById(R.id.tv_order_id)
        val tvDate: TextView = itemView.findViewById(R.id.tv_date)
        val tvTotal: TextView = itemView.findViewById(R.id.tv_total)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_status)
        val tvAddress: TextView = itemView.findViewById(R.id.tv_address)

    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.tvOrderId.text = "Commande #${order.id}"
        holder.tvDate.text = order.date  // Format date nicely if needed
        holder.tvTotal.text = "${order.total} DT"
        holder.tvStatus.text = order.status.replace("_", " ").uppercase()
        holder.tvAddress.text = "Livré à : ${order.firstname} ${order.lastname}\n ${order.city}, ${order.country}"

        // Change badge color based on status (optional – create more drawables)
        when (order.status) {
            "payee" -> holder.tvStatus.setBackgroundResource(R.drawable.badge_green)
            "en_attente" -> holder.tvStatus.setBackgroundResource(R.drawable.badge_yellow)  // Create this
            "expediee" -> holder.tvStatus.setBackgroundResource(R.drawable.badge_blue)
            else -> holder.tvStatus.setBackgroundResource(R.drawable.badge_gray)
        }
    }

    override fun getItemCount(): Int = orders.size
}