package com.example.walletnotepsas.network.model

import com.google.gson.annotations.SerializedName

data class NoteRequest(
    val title: String,
    val date: String,
    val budget: Double
)