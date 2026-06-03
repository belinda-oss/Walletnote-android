package com.example.walletnotepsas.model

data class Note(
    var id: Int = 0,
    var title: String,
    var date: String,
    var budget: Double = 0.0
)