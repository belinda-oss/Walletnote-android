package com.example.walletnotepsas.network.model

import com.google.gson.annotations.SerializedName

data class ItemResponse(
    val data: ItemData,
    val message: String?
)

data class ItemsResponse(
    val data: List<ItemData>,
    val message: String?
)

data class ItemData(
    val id: Int,
    @SerializedName("note_id") val noteId: Int,
    @SerializedName("nama_item") val namaItem: String,
    val qty: Int,
    val harga: Double
)