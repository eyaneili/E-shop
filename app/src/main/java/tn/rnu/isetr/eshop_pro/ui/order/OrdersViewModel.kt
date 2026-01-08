package tn.rnu.isetr.eshop_pro.ui.order

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tn.rnu.isetr.eshop_pro.domain.model.BasicResponse
import tn.rnu.isetr.eshop_pro.data.remote.RetrofitClient
import tn.rnu.isetr.eshop_pro.data.remote.dto.OrdersResponse
import tn.rnu.isetr.eshop_pro.domain.model.Order

class OrdersViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context = application.applicationContext

    private val _orders = MutableLiveData<List<Order>>(emptyList())
    val orders: LiveData<List<Order>> get() = _orders

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    private val _emptyMessage = MutableLiveData<String?>()
    val emptyMessage: LiveData<String?> get() = _emptyMessage

    fun loadOrders(userId: Int) {
        if (userId == 0) {
            _errorMessage.value = "Utilisateur non connecté"
            return
        }

        _isLoading.value = true
        _emptyMessage.value = null

        val request = mapOf("user_id" to userId)

        RetrofitClient.api.getOrders(request).enqueue(object : Callback<OrdersResponse> {
            override fun onResponse(call: Call<OrdersResponse>, response: Response<OrdersResponse>) {
                _isLoading.value = false

                if (response.isSuccessful && response.body()?.success == true) {
                    val orderList = response.body()!!.orders
                    _orders.value = orderList
                    if (orderList.isEmpty()) {
                        _emptyMessage.value = "Aucune commande trouvée"
                    }
                } else {
                    _orders.value = emptyList()
                    _emptyMessage.value = "Aucune commande trouvée"
                }
            }

            override fun onFailure(call: Call<OrdersResponse>, t: Throwable) {
                _isLoading.value = false
                _orders.value = emptyList()
                _errorMessage.value = "Erreur réseau: ${t.message}"
            }
        })
    }

    fun markNotificationsRead(userId: Int) {
        if (userId == 0) return

        val request = mapOf("user_id" to userId)

        RetrofitClient.api.markNotificationsRead(request).enqueue(object : Callback<BasicResponse> {
            override fun onResponse(call: Call<BasicResponse>, response: Response<BasicResponse>) {
                // Tu peux ajouter un LiveData pour notifier le succès si tu veux
            }

            override fun onFailure(call: Call<BasicResponse>, t: Throwable) {
                // Silencieux comme dans le code original
            }
        })
    }

    fun clearError() {
        _errorMessage.value = null
    }
}