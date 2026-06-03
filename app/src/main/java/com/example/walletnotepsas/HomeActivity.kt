package com.example.walletnotepsas

import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.*
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.walletnotepsas.adapter.NoteAdapter
import com.example.walletnotepsas.network.RetrofitClient
import com.example.walletnotepsas.network.model.NoteData
import com.example.walletnotepsas.network.model.NoteRequest
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HomeActivity : BaseActivity() {

    private lateinit var noteList: ArrayList<NoteData>
    private lateinit var noteAdapter: NoteAdapter
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        applyBottomNavInset(R.id.floatingBottomNav)

        prefs = getSharedPreferences("profil_user", MODE_PRIVATE)

        findViewById<ImageView>(R.id.ivSearch).setOnClickListener {
            startActivity(Intent(this, ChartActivity::class.java))
        }

        setupRecyclerView()
        setupNavigation()
        setupActionButtons()
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
        loadProfilTop(prefs)
    }

    private fun loadNotes() {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@HomeActivity)
                val response = api.getAllNotes()
                if (response.isSuccessful) {
                    val data = response.body() ?: emptyList()
                    noteList.clear()
                    noteList.addAll(data)
                    noteAdapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(this@HomeActivity, "Gagal load notes: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@HomeActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }



    private fun setupRecyclerView() {
        val rvNotes = findViewById<RecyclerView>(R.id.rvNotes)
        noteList = ArrayList()
        noteAdapter = NoteAdapter(this, noteList) { loadNotes() }
        rvNotes.layoutManager = LinearLayoutManager(this)
        rvNotes.adapter = noteAdapter
    }

    private fun setupActionButtons() {
        findViewById<MaterialButton>(R.id.btnAddFile).setOnClickListener { showAddNoteDialog() }
    }

    private fun showAddNoteDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 20, 60, 0)
        }
        val etNama = EditText(this).apply { hint = "Nama note (contoh: Belanja Mei)" }
        val etBudget = EditText(this).apply {
            hint = "Budget (contoh: 500000)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            addTextChangedListener(NumberTextWatcher(this))
        }
        val tvLabelTanggal = TextView(this).apply { text = "Tanggal"; setPadding(0, 16, 0, 0) }
        val datePicker = DatePicker(android.view.ContextThemeWrapper(this, android.R.style.Theme_Holo_Light_Dialog)).apply {
            val today = Calendar.getInstance()
            init(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH), null)
            calendarViewShown = false
            spinnersShown = true
        }
        layout.addView(etNama)
        layout.addView(etBudget)
        layout.addView(tvLabelTanggal)
        layout.addView(datePicker)

        AlertDialog.Builder(this)
            .setTitle("Tambah Note Baru")
            .setView(layout)
            .setPositiveButton("Tambah") { _, _ ->
                val nama = etNama.text.toString().trim()
                val budget = etBudget.text.toString().replace(".", "").toDoubleOrNull() ?: 0.0
                if (nama.isNotEmpty()) {
                    val cal = Calendar.getInstance().apply {
                        set(datePicker.year, datePicker.month, datePicker.dayOfMonth)
                    }
                    val tanggal = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.time)
                    createNote(nama, tanggal, budget)
                } else {
                    Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun createNote(title: String, date: String, budget: Double) {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@HomeActivity)
                val response = api.createNote(NoteRequest(title = title, date = date, budget = budget))
                if (response.isSuccessful) {
                    Toast.makeText(this@HomeActivity, "Note ditambahkan!", Toast.LENGTH_SHORT).show()
                    loadNotes()
                } else {
                    Toast.makeText(this@HomeActivity, "Gagal: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@HomeActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupNavigation() {
        val navHome     = findViewById<LinearLayout>(R.id.navHome)
        val navNotif    = findViewById<LinearLayout>(R.id.nav_notification)
        val navCalendar = findViewById<LinearLayout>(R.id.nav_calendar)
        val navSettings = findViewById<LinearLayout>(R.id.nav_settings)

        navHome.setOnClickListener { }
        navNotif.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
            overridePendingTransition(0, 0); finish()
        }
        navCalendar.setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
            overridePendingTransition(0, 0); finish()
        }
        navSettings.setOnClickListener {
            startActivity(Intent(this, SettingActivity::class.java))
            overridePendingTransition(0, 0); finish()
        }
    }
}