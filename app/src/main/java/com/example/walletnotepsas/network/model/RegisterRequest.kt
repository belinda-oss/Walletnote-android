package com.example.walletnotepsas.network.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val phone_number: String
)