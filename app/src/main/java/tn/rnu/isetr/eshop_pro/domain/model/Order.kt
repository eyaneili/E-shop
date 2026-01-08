package tn.rnu.isetr.eshop_pro.domain.model

data class Order(
    val id: Int,
    val client_id: Int,
    val status: String,
    val date: String,
    val payment_method: String,
    val total: Double,
    val shipping_cost: Double,
    val shipping_method: String,
    val firstname: String,
    val lastname: String,
    val phone: String,
    val address: String,
    val postal: String,
    val city: String,
    val country: String
)