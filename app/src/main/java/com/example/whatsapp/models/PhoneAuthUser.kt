package com.example.whatsapp.models

data class PhoneAuthUser(
    val userId: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val authProvider: String = "email",
    val name: String = "",
    val status: String = "",
    val profileImage: String? = null
)
