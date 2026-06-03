package com.example.walletnotepsas

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.walletnotepsas.network.TokenManager
import com.google.android.material.button.MaterialButton

class SettingActivity : BaseActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var tvNama: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvInisial: TextView
    private var fotoUri: Uri? = null

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            fotoUri = result.data?.data
            fotoUri?.let {
                val email = TokenManager.getUserEmail(this)
                val savedPath = saveImageToInternalStorage(it, email)
                if (savedPath != null) {
                    prefs.edit()
                        .putString("foto_uri_" + email, savedPath)
                        .putString("foto_uri", savedPath)
                        .apply()
                    loadFoto(Uri.parse(savedPath))
                    loadProfilTop(prefs)
                }
            }
        }
    }

    private fun saveImageToInternalStorage(uri: Uri, email: String): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val fileName = "profile_picture_" + email.hashCode() + ".jpg"
            val file = java.io.File(filesDir, fileName)
            val outputStream = java.io.FileOutputStream(file)
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setting)

        // ✅ PERBAIKAN: hapus enableEdgeToEdge() dan ViewCompat lama
        // ganti dengan applyBottomNavInset dari BaseActivity
        applyBottomNavInset(R.id.floatingBottomNav)

        prefs = getSharedPreferences("profil_user", MODE_PRIVATE)

        tvNama = findViewById(R.id.tvNamaUser)
        tvEmail = findViewById(R.id.tvEmailUser)
        tvInisial = findViewById(R.id.tvInisialProfil)

        loadProfil()
        setupButtons()
        setupNavigation()
    }

    private fun loadProfil() {
        val emailDariLogin = TokenManager.getUserEmail(this)
        val namaDariLogin = TokenManager.getUserName(this)

        val nama = prefs.getString("nama_" + emailDariLogin, prefs.getString("nama", namaDariLogin)) ?: namaDariLogin
        val email = emailDariLogin.ifEmpty {
            prefs.getString("email", "ipsum@gmail.com") ?: "ipsum@gmail.com"
        }
        val fotoUriStr = prefs.getString("foto_uri_" + emailDariLogin, prefs.getString("foto_uri", null))

        tvNama.text = nama
        tvEmail.text = email
        tvInisial.text = nama.firstOrNull()?.uppercaseChar()?.toString() ?: "L"

        prefs.edit()
            .putString("nama_" + emailDariLogin, nama)
            .putString("nama", nama)
            .putString("email", email)
            .apply()

        loadProfilTop(prefs)

        if (fotoUriStr != null) {
            loadFoto(Uri.parse(fotoUriStr))
        }
    }

    private fun loadFoto(uri: Uri) {
        try {
            val bitmap = if (uri.scheme == "file") {
                android.graphics.BitmapFactory.decodeFile(uri.path)
            } else {
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            }
            if (bitmap != null) {
                val size = bitmap.width.coerceAtMost(bitmap.height)
                val x = (bitmap.width - size) / 2
                val y = (bitmap.height - size) / 2
                val cropped = android.graphics.Bitmap.createBitmap(bitmap, x, y, size, size)
                val output = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(output)
                val paint = android.graphics.Paint().apply {
                    isAntiAlias = true
                }
                val rect = android.graphics.RectF(0f, 0f, size.toFloat(), size.toFloat())
                canvas.drawOval(rect, paint)
                paint.xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN)
                canvas.drawBitmap(cropped, 0f, 0f, paint)

                val ivFoto = findViewById<ImageView>(R.id.ivFotoProfil)
                ivFoto.setImageBitmap(output)
                ivFoto.visibility = android.view.View.VISIBLE
                findViewById<TextView>(R.id.tvInisialProfil).visibility = android.view.View.GONE
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupButtons() {
        val btnEditProfile = findViewById<MaterialButton>(R.id.btnEditProfile)
        val btnSignOut = findViewById<MaterialButton>(R.id.btnSignOut)
        val ivCamera = findViewById<ImageView>(R.id.ivCamera)

        ivCamera.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            galleryLauncher.launch(intent)
        }

        btnEditProfile.setOnClickListener {
            showEditProfilDialog()
        }

        btnSignOut.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Yakin mau keluar?")
                .setPositiveButton("Keluar") { _, _ ->
                    TokenManager.clearAll(this)
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun showEditProfilDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 20, 60, 0)
        }

        val emailDariLogin = TokenManager.getUserEmail(this)
        val etNamaBaru = EditText(this).apply {
            hint = "Nama"
            setText(prefs.getString("nama_" + emailDariLogin, prefs.getString("nama", "Lorem")))
        }
        val etEmailBaru = EditText(this).apply {
            hint = "Email"
            setText(emailDariLogin.ifEmpty { prefs.getString("email", "ipsum@gmail.com") })
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }

        layout.addView(TextView(this).apply { text = "Nama" })
        layout.addView(etNamaBaru)
        layout.addView(TextView(this).apply {
            text = "Email"
            setPadding(0, 16, 0, 0)
        })
        layout.addView(etEmailBaru)

        AlertDialog.Builder(this)
            .setTitle("Edit Profile")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val namaBaru = etNamaBaru.text.toString().trim()
                val emailBaru = etEmailBaru.text.toString().trim()
                if (namaBaru.isNotEmpty() && emailBaru.isNotEmpty()) {
                    prefs.edit()
                        .putString("nama_" + emailDariLogin, namaBaru)
                        .putString("nama", namaBaru)
                        .putString("email", emailBaru)
                        .apply()
                    tvNama.text = namaBaru
                    tvEmail.text = emailBaru
                    tvInisial.text = namaBaru.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                    loadProfilTop(prefs)
                    Toast.makeText(this, "Profil diperbarui!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Nama dan email tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navNotif = findViewById<LinearLayout>(R.id.nav_notification)
        val navCalendar = findViewById<LinearLayout>(R.id.nav_calendar)
        val navSettings = findViewById<LinearLayout>(R.id.nav_settings)

        val imgHome = findViewById<ImageView>(R.id.imgHome)
        val imgNotif = findViewById<ImageView>(R.id.imgNotif)
        val imgCalendar = findViewById<ImageView>(R.id.imgCalendar)
        val imgSettings = findViewById<ImageView>(R.id.imgSettings)

        imgHome?.setColorFilter(Color.WHITE)
        imgNotif?.setColorFilter(Color.WHITE)
        imgCalendar?.setColorFilter(Color.WHITE)
        imgSettings?.setColorFilter(Color.WHITE)

        navHome?.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
        navNotif?.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
        navCalendar?.setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
        navSettings?.setOnClickListener { }
    }
}