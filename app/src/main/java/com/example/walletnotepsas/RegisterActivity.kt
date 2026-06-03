package com.example.walletnotepsas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.walletnotepsas.network.RetrofitClient
import com.example.walletnotepsas.network.model.RegisterRequest
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var editUsername: EditText
    private lateinit var editEmail: EditText
    private lateinit var editPassword: EditText
    private lateinit var editPhone: EditText
    private lateinit var btnRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        editUsername = findViewById(R.id.editUsername)
        editEmail    = findViewById(R.id.editEmail)
        editPassword = findViewById(R.id.editPassword)
        editPhone    = findViewById(R.id.editPhone)
        btnRegister  = findViewById(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val username = editUsername.text.toString().trim()
            val email    = editEmail.text.toString().trim()
            val password = editPassword.text.toString().trim()
            val phone    = editPhone.text.toString().trim()

            if (username.isEmpty()) { editUsername.error = "Username tidak boleh kosong"; return@setOnClickListener }
            if (email.isEmpty())    { editEmail.error = "Email tidak boleh kosong"; return@setOnClickListener }
            if (password.isEmpty()) { editPassword.error = "Password tidak boleh kosong"; return@setOnClickListener }

            doRegister(username, email, password, phone)
        }
    }

    private fun doRegister(username: String, email: String, password: String, phone: String) {
        btnRegister.isEnabled = false
        btnRegister.text = "Loading..."

        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@RegisterActivity)
                val response = api.register(
                    RegisterRequest(username = username, email = email, password = password, phone_number = phone)
                )
                if (response.isSuccessful) {
                    Toast.makeText(this@RegisterActivity, "Register berhasil! Silakan login.", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                    finish()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    Toast.makeText(this@RegisterActivity, "Gagal: $errorMsg", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RegisterActivity, "Tidak bisa terhubung: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                btnRegister.isEnabled = true
                btnRegister.text = "sign up"
            }
        }
    }
}