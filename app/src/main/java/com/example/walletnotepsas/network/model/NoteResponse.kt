package com.example.walletnotepsas.network.model

import com.google.gson.annotations.SerializedName

// NoteController return langsung tanpa wrapper, jadi kita buat flexible
data class NoteResponse(
    val id: Int? = null,
    val title: String? = null,
    val date: String? = null,
    val budget: Double? = null,
    val message: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class NoteData(
    val id: Int,
    val title: String,
    val date: String?,   // nullable karena bisa null dari DB
    val budget: Double,
    @SerializedName("total_spent") val totalSpent: Double? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

// GET /notes return array langsung
typealias NotesResponse = List<NoteData>