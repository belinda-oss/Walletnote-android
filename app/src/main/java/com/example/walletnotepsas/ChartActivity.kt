package com.example.walletnotepsas

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.walletnotepsas.network.RetrofitClient
import com.example.walletnotepsas.network.model.NoteData
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ChartActivity : AppCompatActivity() {

    private lateinit var pieChart: PieChart
    private var allNotes = ArrayList<NoteData>()
    
    // Filter controls
    private lateinit var spinnerFilterMode: Spinner
    private lateinit var layoutMonthFilter: LinearLayout
    private lateinit var spinnerMonthSelect: Spinner
    private lateinit var layoutDateRangeFilter: LinearLayout
    private lateinit var tvStartDate: TextView
    private lateinit var tvEndDate: TextView

    private var startDate: Date? = null
    private var endDate: Date? = null
    
    private val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chart)

        pieChart = findViewById(R.id.pieChart)
        
        // Tombol back
        findViewById<android.widget.ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        initFilterViews()
        loadNotesFromApi()
    }

    private fun initFilterViews() {
        spinnerFilterMode = findViewById(R.id.spinnerFilterMode)
        layoutMonthFilter = findViewById(R.id.layoutMonthFilter)
        spinnerMonthSelect = findViewById(R.id.spinnerMonthSelect)
        layoutDateRangeFilter = findViewById(R.id.layoutDateRangeFilter)
        tvStartDate = findViewById(R.id.tvStartDate)
        tvEndDate = findViewById(R.id.tvEndDate)

        val modes = arrayOf("Semua Bulan", "Pilih Bulan", "Rentang Tanggal")
        val modeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, modes).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinnerFilterMode.adapter = modeAdapter

        spinnerFilterMode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> { // Semua Bulan
                        layoutMonthFilter.visibility = View.GONE
                        layoutDateRangeFilter.visibility = View.GONE
                        applyFiltersAndRender()
                    }
                    1 -> { // Pilih Bulan
                        layoutMonthFilter.visibility = View.VISIBLE
                        layoutDateRangeFilter.visibility = View.GONE
                        applyFiltersAndRender()
                    }
                    2 -> { // Rentang Tanggal
                        layoutMonthFilter.visibility = View.GONE
                        layoutDateRangeFilter.visibility = View.VISIBLE
                        applyFiltersAndRender()
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Date Picker listeners
        tvStartDate.setOnClickListener {
            showDatePicker { date ->
                startDate = date
                tvStartDate.text = dateFormatter.format(date)
                applyFiltersAndRender()
            }
        }

        tvEndDate.setOnClickListener {
            showDatePicker { date ->
                endDate = date
                tvEndDate.text = dateFormatter.format(date)
                applyFiltersAndRender()
            }
        }
    }

    private fun showDatePicker(onDateSelected: (Date) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedCal = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                onDateSelected(selectedCal.time)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun loadNotesFromApi() {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@ChartActivity)
                val response = api.getAllNotes()
                if (response.isSuccessful) {
                    val data = response.body() ?: emptyList()
                    allNotes.clear()
                    allNotes.addAll(data)
                    setupMonthSpinner()
                    applyFiltersAndRender()
                } else {
                    Toast.makeText(this@ChartActivity, "Gagal memuat statistik", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ChartActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupMonthSpinner() {
        val monthsSet = mutableSetOf<String>()
        for (note in allNotes) {
            val noteDate = parseNoteDate(note.date) ?: continue
            val label = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(noteDate)
            monthsSet.add(label)
        }
        val monthsList = monthsSet.toList().sortedWith(compareByDescending {
            try {
                SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).parse(it)
            } catch (e: Exception) {
                Date(0)
            }
        })

        if (monthsList.isNotEmpty()) {
            val monthAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, monthsList).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            spinnerMonthSelect.adapter = monthAdapter
            spinnerMonthSelect.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    applyFiltersAndRender()
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
    }

    private fun parseNoteDate(dateStr: String?): Date? {
        if (dateStr.isNullOrBlank()) return null
        
        if (dateStr.matches(Regex("^\\d{4}-\\d{2}-\\d{2}.*"))) {
            return try {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateStr.substring(0, 10))
            } catch (e: Exception) {
                null
            }
        }
        
        val parts = dateStr.trim().split("\\s+".toRegex())
        if (parts.size == 3) {
            val day = parts[0].toIntOrNull() ?: 1
            val monthStr = parts[1].lowercase()
            val year = parts[2].toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
            
            val month = when (monthStr) {
                "jan", "januari", "january" -> 0
                "feb", "februari", "february" -> 1
                "mar", "maret", "march" -> 2
                "apr", "april" -> 3
                "mei", "may" -> 4
                "jun", "juni", "june" -> 5
                "jul", "juli", "july" -> 6
                "agu", "agustus", "august", "aug" -> 7
                "sep", "september" -> 8
                "okt", "oktober", "october", "oct" -> 9
                "nov", "november" -> 10
                "des", "desember", "december", "dec" -> 11
                else -> 0
            }
            
            val cal = Calendar.getInstance()
            cal.set(year, month, day, 0, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.time
        }
        
        return try {
            SimpleDateFormat("dd MMM yyyy", Locale.US).parse(dateStr)
        } catch (e: Exception) {
            try {
                SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).parse(dateStr)
            } catch (e2: Exception) {
                null
            }
        }
    }

    private fun applyFiltersAndRender() {
        val cvChart = findViewById<androidx.cardview.widget.CardView>(R.id.cvChart)
        val cvStatistik = findViewById<androidx.cardview.widget.CardView>(R.id.cvStatistik)
        val layoutEmpty = findViewById<LinearLayout>(R.id.layoutEmpty)
        val tvBulanBoros = findViewById<TextView>(R.id.tvBulanBoros)
        val tvBulanHemat = findViewById<TextView>(R.id.tvBulanHemat)
        val tvRataRata = findViewById<TextView>(R.id.tvRataRata)
        val fmt = NumberFormat.getNumberInstance(Locale("id", "ID"))

        if (allNotes.isEmpty()) {
            cvChart.visibility = View.GONE
            cvStatistik.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
            return
        }

        val activeMode = spinnerFilterMode.selectedItemPosition
        
        // Filter Notes
        val filteredNotes = when (activeMode) {
            0 -> allNotes // Semua Bulan
            1 -> { // Pilih Bulan
                val selectedMonthLabel = spinnerMonthSelect.selectedItem as? String
                if (selectedMonthLabel != null) {
                    allNotes.filter { note ->
                        val noteDate = parseNoteDate(note.date)
                        if (noteDate != null) {
                            val label = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(noteDate)
                            label == selectedMonthLabel
                        } else false
                    }
                } else allNotes
            }
            2 -> { // Rentang Tanggal
                val start = startDate
                val end = endDate
                if (start != null && end != null) {
                    allNotes.filter { note ->
                        val noteDate = parseNoteDate(note.date)
                        noteDate != null && !noteDate.before(start) && !noteDate.after(end)
                    }
                } else allNotes
            }
            else -> allNotes
        }

        // Hitung total pengeluaran untuk notes yang relevan
        val notesWithSpending = filteredNotes.filter { (it.totalSpent ?: 0.0) > 0 }

        if (notesWithSpending.isEmpty()) {
            cvChart.visibility = View.GONE
            cvStatistik.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
            return
        }

        cvChart.visibility = View.VISIBLE
        cvStatistik.visibility = View.VISIBLE
        layoutEmpty.visibility = View.GONE

        val entries = ArrayList<PieEntry>()
        val colors = ArrayList<Int>()
        val warnaPalet = listOf(
            Color.parseColor("#DA6B00"),
            Color.parseColor("#4CAF50"),
            Color.parseColor("#2196F3"),
            Color.parseColor("#E91E63"),
            Color.parseColor("#FF9800"),
            Color.parseColor("#9C27B0"),
            Color.parseColor("#00BCD4"),
            Color.parseColor("#F44336"),
            Color.parseColor("#8BC34A"),
            Color.parseColor("#FFC107"),
            Color.parseColor("#3F51B5"),
            Color.parseColor("#009688")
        )

        // Rendering logic based on filter specificity
        if (activeMode == 0) {
            // Group by Month Year
            val pengeluaranPerBulan = mutableMapOf<String, Double>()
            val budgetPerBulan = mutableMapOf<String, Double>()
            for (note in notesWithSpending) {
                val noteDate = parseNoteDate(note.date) ?: continue
                val label = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(noteDate)
                pengeluaranPerBulan[label] = (pengeluaranPerBulan[label] ?: 0.0) + (note.totalSpent ?: 0.0)
                budgetPerBulan[label] = (budgetPerBulan[label] ?: 0.0) + note.budget
            }
            
            pengeluaranPerBulan.entries.forEachIndexed { index, entry ->
                entries.add(PieEntry(entry.value.toFloat(), entry.key))
                colors.add(warnaPalet[index % warnaPalet.size])
            }
            
            // Statistics calculations
            val bulanBoros = pengeluaranPerBulan.maxByOrNull { it.value }
            val bulanHemat = pengeluaranPerBulan.minByOrNull { it.value }
            val rataRata = pengeluaranPerBulan.values.average()
            val totalBelanja = pengeluaranPerBulan.values.sum()
            val totalBudget = budgetPerBulan.values.sum()

            tvBulanBoros.visibility = View.VISIBLE
            tvBulanHemat.visibility = View.VISIBLE
            tvBulanBoros.text = "📈 Bulan Paling Boros: ${bulanBoros?.key}\n     Rp ${fmt.format(bulanBoros?.value ?: 0)}"
            tvBulanHemat.text = "📉 Bulan Paling Hemat: ${bulanHemat?.key}\n     Rp ${fmt.format(bulanHemat?.value ?: 0)}"
            tvRataRata.text = "📊 Rata-rata Pengeluaran: Rp ${fmt.format(rataRata)}\n\n💰 Total Anggaran: Rp ${fmt.format(totalBudget)}\n💸 Total Pengeluaran: Rp ${fmt.format(totalBelanja)}"
        } else {
            // Drill down: display breakdown of notes
            notesWithSpending.forEachIndexed { index, note ->
                entries.add(PieEntry((note.totalSpent ?: 0.0).toFloat(), note.title))
                colors.add(warnaPalet[index % warnaPalet.size])
            }
            
            // Statistics calculations for the selected month or date range
            val totalBelanja = notesWithSpending.sumOf { it.totalSpent ?: 0.0 }
            val totalBudget = notesWithSpending.sumOf { it.budget }
            val rataRata = totalBelanja / notesWithSpending.size

            tvBulanBoros.visibility = View.GONE
            tvBulanHemat.visibility = View.GONE
            tvRataRata.text = "📊 Rata-rata per Catatan: Rp ${fmt.format(rataRata)}\n\n💰 Total Anggaran: Rp ${fmt.format(totalBudget)}\n💸 Total Pengeluaran: Rp ${fmt.format(totalBelanja)}"
        }

        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            sliceSpace = 2f
            valueTextSize = 12f
            valueTextColor = Color.WHITE
        }

        val pieData = PieData(dataSet).apply {
            setValueFormatter(PercentFormatter(pieChart))
        }

        pieChart.apply {
            data = pieData
            isDrawHoleEnabled = true
            holeRadius = 45f
            setHoleColor(Color.WHITE)
            setUsePercentValues(true)
            description.isEnabled = false
            legend.isEnabled = true
            legend.textSize = 12f
            legend.formSize = 12f
            setEntryLabelColor(Color.TRANSPARENT)
            animateY(1000)
            invalidate()
        }
    }
}