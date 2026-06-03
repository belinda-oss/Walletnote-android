package com.example.walletnotepsas

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.walletnotepsas.adapter.NotificationAdapter
import com.example.walletnotepsas.model.NotifikasiItem
import com.example.walletnotepsas.network.TokenManager
import com.google.android.material.button.MaterialButton

class NotificationActivity : BaseActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var notifList: ArrayList<NotifikasiItem>
    private lateinit var notifAdapter: NotificationAdapter
    private lateinit var userEmail: String
    private lateinit var prefs: SharedPreferences  // ← TAMBAHKAN

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        applyBottomNavInset(R.id.floatingBottomNav)

        db = DatabaseHelper(this)
        userEmail = TokenManager.getUserEmail(this)
        prefs = getSharedPreferences("profil_user", MODE_PRIVATE)  // ← TAMBAHKAN

        loadProfilTop(prefs)  // ← TAMBAHKAN
        setupRecyclerView()
        setupButtons()
        setupNavigation()
    }



    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvNotifications)
        notifList = db.getAllNotifications(userEmail)
        notifAdapter = NotificationAdapter(this, notifList)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = notifAdapter
    }

    private fun setupButtons() {
        val btnDeleteAll = findViewById<MaterialButton>(R.id.btnDeleteAll)
        val btnReadAll = findViewById<MaterialButton>(R.id.btnReadAll)

        btnDeleteAll.setOnClickListener {
            db.deleteAllNotifications(userEmail)
            notifList.clear()
            notifAdapter.notifyDataSetChanged()
            Toast.makeText(this, "Semua notifikasi dihapus", Toast.LENGTH_SHORT).show()
        }

        btnReadAll.setOnClickListener {
            db.markAllAsRead(userEmail)
            Toast.makeText(this, "Semua ditandai dibaca", Toast.LENGTH_SHORT).show()
        }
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
        navNotif?.setOnClickListener { }
        navCalendar?.setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
        navSettings?.setOnClickListener {
            startActivity(Intent(this, SettingActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }
}