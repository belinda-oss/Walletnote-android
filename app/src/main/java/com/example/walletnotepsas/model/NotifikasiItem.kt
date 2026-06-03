package com.example.walletnotepsas.model

data class NotifikasiItem(
    val id: Int = 0,
    val title: String,
    val message: String,
    val tanggal: String,
    val isRead: Boolean = false
)