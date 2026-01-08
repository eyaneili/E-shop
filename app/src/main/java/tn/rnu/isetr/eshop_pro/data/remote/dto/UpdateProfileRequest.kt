package tn.rnu.isetr.eshop_pro.data.remote.dto

data class UpdateProfileRequest(
    val user_id: Int,
    val firstname: String,
    val lastname: String,
    val email: String,
    val address: String,
    val phone: String
)