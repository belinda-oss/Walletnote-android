package com.example.walletnotepsas.network.model

data class CheckDuplicateRequest(
    val nama_item: String,
    val note_id: Int
)

data class DuplicateResponse(
    val is_duplicate: Boolean,
    val message: String?
)