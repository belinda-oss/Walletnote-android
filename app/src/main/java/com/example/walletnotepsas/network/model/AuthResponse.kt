package com.example.walletnotepsas.network.model

data class AuthResponse(
    val message: String?,
    val token: String,
    val data: UserData  // ← Laravel pakai "data" bukan "user"
)

data class UserData(
    val id: Int,
    val name: String?,
    val username: String,  // ← Laravel kamu punya username
    val email: String,
    val phone_number: String?
)