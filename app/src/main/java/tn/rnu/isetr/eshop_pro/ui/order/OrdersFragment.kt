package tn.rnu.isetr.eshop_pro.ui.order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.eshop_pro.ui.order.OrdersViewModel
import tn.rnu.isetr.eshop_pro.R

class OrdersFragment : Fragment() {

    private lateinit var recyclerOrders: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var orderAdapter: OrderAdapter

    // ViewModel
    private val viewModel: OrdersViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_orders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialiser les vues
        recyclerOrders = view.findViewById(R.id.recycler_orders)
        progressBar = view.findViewById(R.id.progress_bar)
        tvEmpty = view.findViewById(R.id.tv_empty)

        recyclerOrders.layoutManager = LinearLayoutManager(requireContext())
        orderAdapter = OrderAdapter(mutableListOf()) // Liste vide au départ
        recyclerOrders.adapter = orderAdapter

        // Récupérer l'userId
        val userId = requireContext().getSharedPreferences("eshop_prefs", 0)
            .getInt("user_id", 0)

        // Charger les commandes
        viewModel.loadOrders(userId)

        // Observer les changements
        setupObservers()
    }

    override fun onResume() {
        super.onResume()
        val userId = requireContext().getSharedPreferences("eshop_prefs", 0)
            .getInt("user_id", 0)
        viewModel.markNotificationsRead(userId)
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            recyclerOrders.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.orders.observe(viewLifecycleOwner) { orderList ->
            orderAdapter = OrderAdapter(orderList.toMutableList())
            recyclerOrders.adapter = orderAdapter
        }

        viewModel.emptyMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                tvEmpty.visibility = View.VISIBLE
                tvEmpty.text = it
            } ?: run {
                tvEmpty.visibility = View.GONE
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }
}