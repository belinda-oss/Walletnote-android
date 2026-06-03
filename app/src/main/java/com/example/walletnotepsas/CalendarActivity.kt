package com.example.walletnotepsas

import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.walletnotepsas.adapter.CalendarAdapter
import com.example.walletnotepsas.adapter.CalendarDay
import com.example.walletnotepsas.adapter.NoteAdapter
import com.example.walletnotepsas.network.RetrofitClient
import com.example.walletnotepsas.network.model.NoteData
import com.example.walletnotepsas.network.model.NoteRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Date
import java.util.HashMap
import java.util.HashSet
import java.util.Locale

class CalendarActivity : BaseActivity() {

    private lateinit var rvCalendarDays: RecyclerView
    private lateinit var rvNotesForDate: RecyclerView
    private lateinit var tvMonthYear: TextView
    private lateinit var btnPrevMonth: ImageButton
    private lateinit var btnNextMonth: ImageButton
    private lateinit var btnMark: Button
    private lateinit var prefs: SharedPreferences

    private var currentCalendar = Calendar.getInstance()
    private var selectedDate: Date = Date() // Default to today
    private val allNotesList = ArrayList<NoteData>()
    private val notesByDateMap = HashMap<String, ArrayList<NoteData>>()
    private val markedDatesSet = HashSet<String>()

    private val indonesianLocale = Locale("id", "ID")
    private val labelFormatter = SimpleDateFormat("MMMM yyyy", indonesianLocale)
    private val standardFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val apiFormatter = SimpleDateFormat("dd MMM yyyy", indonesianLocale)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        applyBottomNavInset(R.id.floatingBottomNav)

        prefs = getSharedPreferences("profil_user", MODE_PRIVATE)
        loadProfilTop(prefs)
        setupNavigation()

        // Bind Views
        rvCalendarDays = findViewById(R.id.rvCalendarDays)
        rvNotesForDate = findViewById(R.id.rvNotesForDate)
        tvMonthYear = findViewById(R.id.tvMonthYear)
        btnPrevMonth = findViewById(R.id.btnPrevMonth)
        btnNextMonth = findViewById(R.id.btnNextMonth)
        btnMark = findViewById(R.id.btnMark)

        // Setup LayoutManagers
        rvCalendarDays.layoutManager = GridLayoutManager(this, 7)
        rvNotesForDate.layoutManager = LinearLayoutManager(this)

        // Bind Navigation buttons
        btnPrevMonth.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            updateCalendarUI()
        }
        btnNextMonth.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            updateCalendarUI()
        }

        btnMark.setOnClickListener {
            showCreateNoteDialog()
        }

        loadNotes()
    }

    private fun loadNotes() {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@CalendarActivity)
                val response = api.getAllNotes()
                if (response.isSuccessful) {
                    allNotesList.clear()
                    allNotesList.addAll(response.body() ?: emptyList())

                    // Parse and categorize notes by formatted date
                    notesByDateMap.clear()
                    markedDatesSet.clear()
                    for (note in allNotesList) {
                        val dateObj = parseNoteDate(note.date) ?: continue
                        val key = standardFormatter.format(dateObj)
                        if (!notesByDateMap.containsKey(key)) {
                            notesByDateMap[key] = ArrayList()
                        }
                        notesByDateMap[key]?.add(note)
                        markedDatesSet.add(key)
                    }

                    updateCalendarUI()
                } else {
                    Toast.makeText(this@CalendarActivity, "Gagal memuat catatan", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@CalendarActivity, "Error koneksi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun parseNoteDate(dateStr: String?): Date? {
        if (dateStr.isNullOrBlank()) return null
        if (dateStr.matches(Regex("^\\d{4}-\\d{2}-\\d{2}.*"))) {
            return try {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateStr.substring(0, 10))
            } catch (e: Exception) { null }
        }
        val formats = arrayOf(
            SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")),
            SimpleDateFormat("dd MMM yyyy", Locale.US),
            SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")),
            SimpleDateFormat("dd MMMM yyyy", Locale.US)
        )
        for (f in formats) {
            try {
                val parsed = f.parse(dateStr)
                if (parsed != null) return parsed
            } catch (e: Exception) {}
        }
        return null
    }

    private fun updateCalendarUI() {
        // Set Month/Year label
        tvMonthYear.text = labelFormatter.format(currentCalendar.time)

        // Populate days
        val daysList = ArrayList<CalendarDay>()
        val monthCalendar = (currentCalendar.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }

        val firstDayOfWeek = monthCalendar.get(Calendar.DAY_OF_WEEK) - 1 // 0-indexed sunday (0=Sunday, 6=Saturday)
        val daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Previous month padding
        val prevMonthCalendar = (monthCalendar.clone() as Calendar).apply {
            add(Calendar.MONTH, -1)
        }
        val prevMonthDays = prevMonthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (i in firstDayOfWeek - 1 downTo 0) {
            daysList.add(CalendarDay(
                dayNumber = (prevMonthDays - i).toString(),
                date = null,
                isCurrentMonth = false,
                isToday = false
            ))
        }

        // Current month days
        val todayCalendar = Calendar.getInstance()
        for (day in 1..daysInMonth) {
            val cellCalendar = (monthCalendar.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, day)
            }
            val isToday = cellCalendar.get(Calendar.YEAR) == todayCalendar.get(Calendar.YEAR) &&
                    cellCalendar.get(Calendar.DAY_OF_YEAR) == todayCalendar.get(Calendar.DAY_OF_YEAR)

            daysList.add(CalendarDay(
                dayNumber = day.toString(),
                date = cellCalendar.time,
                isCurrentMonth = true,
                isToday = isToday
            ))
        }

        // Next month padding (make grid complete with 42 cells)
        val remainingCells = 42 - daysList.size
        for (day in 1..remainingCells) {
            daysList.add(CalendarDay(
                dayNumber = day.toString(),
                date = null,
                isCurrentMonth = false,
                isToday = false
            ))
        }

        // Set Adapter
        val adapter = CalendarAdapter(daysList, selectedDate, markedDatesSet) { date ->
            selectedDate = date
            updateCalendarUI() // Refresh selection state
        }
        rvCalendarDays.adapter = adapter

        // Update Note List for selected date
        updateNotesListForSelectedDate()
    }

    private fun updateNotesListForSelectedDate() {
        val key = standardFormatter.format(selectedDate)
        val filteredNotes = notesByDateMap[key] ?: ArrayList()

        val adapter = NoteAdapter(this, filteredNotes) {
            loadNotes() // Reload data on edit/delete inside NoteAdapter
        }
        rvNotesForDate.adapter = adapter
    }

    private fun showCreateNoteDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 24, 60, 24)
        }

        val dateStr = apiFormatter.format(selectedDate)
        val tvSelectedDateLabel = TextView(this).apply {
            text = "Tanggal Catatan: $dateStr"
            textSize = 15f
            setTextColor(Color.parseColor("#4B5563"))
            setPadding(0, 0, 0, 16)
        }

        val etNama = EditText(this).apply {
            hint = "Nama note (contoh: Belanja Bulanan)"
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
        }

        val etBudget = EditText(this).apply {
            hint = "Budget (contoh: 500000)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
            addTextChangedListener(NumberTextWatcher(this))
        }

        layout.addView(tvSelectedDateLabel)
        layout.addView(etNama)
        layout.addView(etBudget)

        AlertDialog.Builder(this)
            .setTitle("Tambah Note Baru")
            .setView(layout)
            .setPositiveButton("Tambah") { _, _ ->
                val nama = etNama.text.toString().trim()
                val budget = etBudget.text.toString().replace(".", "").toDoubleOrNull() ?: 0.0
                if (nama.isNotEmpty()) {
                    createNote(nama, dateStr, budget)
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
                val api = RetrofitClient.getInstance(this@CalendarActivity)
                val response = api.createNote(NoteRequest(title = title, date = date, budget = budget))
                if (response.isSuccessful) {
                    Toast.makeText(this@CalendarActivity, "Note ditambahkan!", Toast.LENGTH_SHORT).show()
                    loadNotes()
                } else {
                    Toast.makeText(this@CalendarActivity, "Gagal: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@CalendarActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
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
        navNotif?.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
        navCalendar?.setOnClickListener { }
        navSettings?.setOnClickListener {
            startActivity(Intent(this, SettingActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }
}