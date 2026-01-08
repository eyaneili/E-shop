package tn.rnu.isetr.eshop_pro.ui.contact

data class ContactRequest(
    val name: String,
    val email: String,
    val subject: String,
    val message: String
)