package com.example.walletnotepsas.model

data class ItemBelanja(
    var id: Int = 0,
    var noteId: Int = 0,
    var nama: String,
    var qty: Int,
    var harga: Double
)