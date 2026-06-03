package com.example.walletnotepsas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.walletnotepsas.network.RetrofitClient
import com.example.walletnotepsas.network.TokenManager
import com.example.walletnotepsas.network.model.LoginRequest
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var editEmail: EditText
    private lateinit var editPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var txtRegister: TextView
    private lateinit var imgMethod1: ImageView

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private val RC_SIGN_IN = 9001

    // Flag biar tidak bisa double klik Google
    private var isGoogleLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        if (TokenManager.isLoggedIn(this)) {
            goToHome()
            return
        }

        editEmail = findViewById(R.id.editEmail)
        editPassword = findViewById(R.id.editPassword)
        btnLogin = findViewById(R.id.btnLogin)
        txtRegister = findViewById(R.id.txtRegister)
        imgMethod1 = findViewById(R.id.imgMethod1)

        auth = FirebaseAuth.getInstance()

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        btnLogin.setOnClickListener {
            // Cegah double click
            if (!btnLogin.isEnabled) return@setOnClickListener

            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString().trim()

            if (email.isEmpty()) {
                editEmail.error = "Email tidak boleh kosong"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                editPassword.error = "Password tidak boleh kosong"
                return@setOnClickListener
            }

            doLogin(email, password)
        }

        imgMethod1.setOnClickListener {
            // Cegah double click Google
            if (isGoogleLoading) return@setOnClickListener
            signInWithGoogle()
        }

        txtRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun doLogin(email: String, password: String) {
        btnLogin.isEnabled = false
        btnLogin.text = "Loading..."

        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@LoginActivity)
                val request = if (email.contains("@")) {
                    LoginRequest(email = email, password = password)
                } else {
                    LoginRequest(username = email, password = password)
                }

                val response = api.login(request)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        TokenManager.saveToken(this@LoginActivity, body.token)
                        TokenManager.saveUser(
                            this@LoginActivity,
                            body.data.username,
                            body.data.email
                        )

                        // Simpan ke profil_user juga
                        getSharedPreferences("profil_user", MODE_PRIVATE)
                            .edit()
                            .putString("nama", body.data.username)
                            .putString("email", body.data.email)
                            .apply()

                        Toast.makeText(
                            this@LoginActivity,
                            "Login berhasil! Selamat datang, ${body.data.username}",
                            Toast.LENGTH_SHORT
                        ).show()
                        goToHome()
                    }
                } else {
                    when (response.code()) {
                        401 -> Toast.makeText(this@LoginActivity, "Email/Username atau password salah", Toast.LENGTH_SHORT).show()
                        422 -> Toast.makeText(this@LoginActivity, "Format tidak valid", Toast.LENGTH_SHORT).show()
                        else -> Toast.makeText(this@LoginActivity, "Login gagal (${response.code()})", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Tidak bisa terhubung ke server", Toast.LENGTH_LONG).show()
            } finally {
                btnLogin.isEnabled = true
                btnLogin.text = "login"
            }
        }
    }

    private fun signInWithGoogle() {
        isGoogleLoading = true
        imgMethod1.alpha = 0.5f // visual feedback loading

        googleSignInClient.signOut().addOnCompleteListener {
            val signInIntent = googleSignInClient.signInIntent
            startActivityForResult(signInIntent, RC_SIGN_IN)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                // Hanya tampilkan error kalau bukan cancel (status 12501 = user cancel)
                if (e.statusCode != 12501) {
                    Toast.makeText(
                        this,
                        "Google Sign-In gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                // Reset loading state
                isGoogleLoading = false
                imgMethod1.alpha = 1.0f
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val nama = user?.displayName ?: "User"
                    val email = user?.email ?: ""

                    lifecycleScope.launch {
                        try {
                            val api = RetrofitClient.getInstance(this@LoginActivity)
                            val request = com.example.walletnotepsas.network.model.GoogleLoginRequest(
                                email = email,
                                username = nama
                            )
                            val response = api.googleLogin(request)

                            if (response.isSuccessful) {
                                val body = response.body()
                                if (body != null) {
                                    TokenManager.saveToken(this@LoginActivity, body.token)
                                    TokenManager.saveUser(
                                        this@LoginActivity,
                                        body.data.username,
                                        body.data.email
                                    )

                                    getSharedPreferences("profil_user", MODE_PRIVATE)
                                        .edit()
                                        .putString("nama", body.data.username)
                                        .putString("email", body.data.email)
                                        .apply()

                                    Toast.makeText(
                                        this@LoginActivity,
                                        "Login berhasil! Selamat datang, ${body.data.username}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    goToHome()
                                }
                            } else {
                                Toast.makeText(
                                    this@LoginActivity,
                                    "Gagal sinkronisasi dengan server (${response.code()})",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(
                                this@LoginActivity,
                                "Error koneksi server: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        } finally {
                            isGoogleLoading = false
                            imgMethod1.alpha = 1.0f
                        }
                    }
                } else {
                    isGoogleLoading = false
                    imgMethod1.alpha = 1.0f
                    Toast.makeText(
                        this,
                        "Autentikasi gagal: ${task.exception?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private fun goToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}