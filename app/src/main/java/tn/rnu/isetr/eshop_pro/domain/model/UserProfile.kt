package tn.rnu.isetr.eshop_pro.domain.model

data class UserProfile(
    val id: Int,
    val firstname: String,
    val lastname: String,
    val email: String,
    val address: String?,
    val phone: String?,
    val created_at: String
)