package tn.rnu.isetr.eshop_pro.data.remote.dto

import tn.rnu.isetr.eshop_pro.domain.model.User

data class LoginResponse(
    val success: Boolean,
    val user: User?,
    val message: String?
)