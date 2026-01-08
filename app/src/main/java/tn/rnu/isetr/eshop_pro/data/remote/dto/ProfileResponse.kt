package tn.rnu.isetr.eshop_pro.data.remote.dto

import tn.rnu.isetr.eshop_pro.domain.model.UserProfile

data class ProfileResponse(
    val success: Boolean,
    val user: UserProfile?,
    val message: String? = null
)