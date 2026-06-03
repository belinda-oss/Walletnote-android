package com.example.walletnotepsas

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Penanganan agar tidak tertutup system bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupNavigation()
    }

    private fun setupNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navNotif = findViewById<LinearLayout>(R.id.nav_notification)

        // Coba tambahkan Toast untuk tes apakah tombol benar-benar disentuh
        navHome.setOnClickListener {
            android.widget.Toast.makeText(this, "Beranda diklik!", android.widget.Toast.LENGTH_SHORT).show()
        }

        navNotif.setOnClickListener {
            android.widget.Toast.makeText(this, "Notif diklik!", android.widget.Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, NotificationActivity::class.java))
        }
    }
}