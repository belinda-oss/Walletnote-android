package com.example.walletnotepsas.network.model

data class LoginRequest(
    val email: String? = null,      // opsional
    val username: String? = null,   // opsional
    val password: String            // wajib
)