package com.example.walletnotepsas.network

import com.example.walletnotepsas.network.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==================== AUTH ====================
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("google-login")
    suspend fun googleLogin(@Body request: GoogleLoginRequest): Response<AuthResponse>

    @POST("logout")
    suspend fun logout(): Response<MessageResponse>

    // ==================== NOTES ====================
    @GET("notes")
    suspend fun getAllNotes(): Response<List<NoteData>>

    @POST("notes")
    suspend fun createNote(@Body request: NoteRequest): Response<NoteData>

    @PUT("notes/{id}")
    suspend fun updateNote(@Path("id") id: Int, @Body request: NoteRequest): Response<NoteData>

    @DELETE("notes/{id}")
    suspend fun deleteNote(@Path("id") id: Int): Response<MessageResponse>

    // ==================== ITEMS ====================
    @GET("shopping-items")
    suspend fun getItemsByNote(@Query("note_id") noteId: Int): Response<ItemsResponse>

    @POST("shopping-items")
    suspend fun createItem(@Body request: ItemRequest): Response<ItemData>

    @PUT("shopping-items/{id}")
    suspend fun updateItem(@Path("id") id: Int, @Body request: ItemRequest): Response<ItemData>

    @DELETE("shopping-items/{id}")
    suspend fun deleteItem(@Path("id") id: Int): Response<MessageResponse>

    @POST("shopping-items/check-duplicate")
    suspend fun checkDuplicate(@Body request: CheckDuplicateRequest): Response<DuplicateResponse>
}