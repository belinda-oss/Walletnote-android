// Wadah untuk mengirim data
data class RegisterRequest(val username: String, val email: String, val password: String, val phone_number: String)
data class LoginRequest(val username: String, val password: String)
data class NoteRequest(val judul: String, val catatan: String)
data class ShoppingItemRequest(val note_id: Int, val nama_item: String)

// Wadah untuk menerima jawaban dari Laravel
data class AuthResponse(val message: String, val token: String)
data class BasicResponse(val message: String)