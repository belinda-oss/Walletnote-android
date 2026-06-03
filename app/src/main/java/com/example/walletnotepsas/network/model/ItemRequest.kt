package com.example.walletnotepsas.network.model

data class ItemRequest(
    val note_id: Int,
    val nama_item: String,
    val qty: Int,
    val harga: Double
)