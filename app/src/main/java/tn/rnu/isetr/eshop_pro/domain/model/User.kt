package tn.rnu.isetr.eshop_pro.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String
    // Add role if needed: val role: String
)