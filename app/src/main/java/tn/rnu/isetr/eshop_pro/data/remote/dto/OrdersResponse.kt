package tn.rnu.isetr.eshop_pro.data.remote.dto

import tn.rnu.isetr.eshop_pro.domain.model.Order

data class OrdersResponse(
    val success: Boolean,
    val orders: List<Order>
)