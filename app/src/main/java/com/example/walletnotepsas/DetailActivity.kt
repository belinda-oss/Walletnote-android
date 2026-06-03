package com.example.walletnotepsas

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.app.AlertDialog
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.walletnotepsas.adapter.ItemAdapter
import com.example.walletnotepsas.model.ItemBelanja
import com.example.walletnotepsas.network.RetrofitClient
import com.example.walletnotepsas.network.model.CheckDuplicateRequest
import com.example.walletnotepsas.network.model.ItemData
import com.example.walletnotepsas.network.model.ItemRequest
import com.example.walletnotepsas.network.model.NoteRequest
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class DetailActivity : BaseActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var itemList: ArrayList<ItemData>
    private lateinit var itemAdapter: ItemAdapter
    private var noteId: Int = 0
    private var budget: Double = 0.0
    private var noteTitle: String = ""
    private var noteDate: String = ""

    private lateinit var etNoteTitle: EditText
    private lateinit var etBudget: EditText
    private lateinit var tvTotal: TextView
    private lateinit var tvTersisa: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        NotificationHelper.createChannel(this)
        requestNotifPermission()

        prefs = getSharedPreferences("profil_user", MODE_PRIVATE)

        noteId    = intent.getIntExtra("NOTE_ID", 0)
        budget    = intent.getDoubleExtra("NOTE_BUDGET", 0.0)
        noteTitle = intent.getStringExtra("NOTE_TITLE") ?: "Note"
        noteDate = intent.getStringExtra("NOTE_DATE") ?: "-"

        etNoteTitle = findViewById(R.id.etNoteTitle)
        etBudget    = findViewById(R.id.etBudget)
        tvTotal     = findViewById(R.id.tvTotalCalculated)
        tvTersisa   = findViewById(R.id.tvTersisaCalculated)

        etNoteTitle.setText(noteTitle)
        etBudget.addTextChangedListener(NumberTextWatcher(etBudget))
        val formatter = java.text.NumberFormat.getInstance(java.util.Locale("id", "ID"))
        etBudget.setText(formatter.format(budget))

        etNoteTitle.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) saveNote() }
        etBudget.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) saveNote() }

        etNoteTitle.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                etNoteTitle.clearFocus()
                val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                imm.hideSoftInputFromWindow(etNoteTitle.windowToken, 0)
                true
            } else {
                false
            }
        }

        etBudget.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                etBudget.clearFocus()
                val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                imm.hideSoftInputFromWindow(etBudget.windowToken, 0)
                true
            } else {
                false
            }
        }

        setupRecyclerView()
        setupButtons()
        setupNavigation()
        loadProfilTop(prefs)
        loadItems()
    }

    private fun loadItems() {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@DetailActivity)
                val response = api.getItemsByNote(noteId)

                if (response.isSuccessful) {
                    // 1. Kita paksa Android Studio mengenali ini sebagai ItemsResponse!
                    val responseBody = response.body() as? com.example.walletnotepsas.network.model.ItemsResponse

                    // 2. Sekarang .data pasti dikenali dan tidak akan merah lagi
                    val itemDataList = responseBody?.data ?: emptyList()

                    // 3. Bersihkan list lama
                    itemList.clear()

                    // 4. Masukkan ke itemList (ArrayList juga otomatis sembuh karena itemDataList sudah jelas tipenya)
                    itemList.addAll(ArrayList(itemDataList))

                    itemAdapter.notifyDataSetChanged()
                    updateTotals()

                } else {
                    Toast.makeText(this@DetailActivity, "Gagal load items: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveNote() {
        val title = etNoteTitle.text.toString().trim()
        if (title.isEmpty()) return
        val inputBudget = etBudget.text.toString().replace(".", "").toDoubleOrNull() ?: 0.0
        budget = inputBudget
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@DetailActivity)
                api.updateNote(noteId, NoteRequest(
                    title = title,
                    date = noteDate.ifEmpty { "-" },
                    budget = budget
                ))
                updateTotals()
            } catch (_: Exception) {}
        }
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvItems)
        itemList = ArrayList()
        itemAdapter = ItemAdapter(
            this, itemList,
            onEdit = { item, position -> showEditItemDialog(item, position) },
            onDelete = { item, position ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus item?")
                    .setMessage("Yakin hapus '${item.namaItem}'?")
                    .setPositiveButton("Hapus") { _, _ -> deleteItem(item.id, position) }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = itemAdapter
    }

    private fun setupButtons() {
        findViewById<MaterialButton>(R.id.btnAddItem).setOnClickListener { showAddItemDialog() }
    }

    private fun showAddItemDialog() {
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(60, 20, 60, 0) }
        val etNama  = EditText(this).apply { hint = "Nama item (contoh: Beras)" }
        val etQty   = EditText(this).apply { hint = "Jumlah (contoh: 2)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER }
        val etHarga = EditText(this).apply {
            hint = "Harga satuan (contoh: 15000)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            addTextChangedListener(NumberTextWatcher(this))
        }
        layout.addView(TextView(this).apply { text = "Nama Item" })
        layout.addView(etNama)
        layout.addView(TextView(this).apply { text = "Jumlah"; setPadding(0, 16, 0, 0) })
        layout.addView(etQty)
        layout.addView(TextView(this).apply { text = "Harga Satuan (Rp)"; setPadding(0, 16, 0, 0) })
        layout.addView(etHarga)

        AlertDialog.Builder(this)
            .setTitle("Tambah Item Belanja")
            .setView(layout)
            .setPositiveButton("Tambah") { _, _ ->
                val nama  = etNama.text.toString().trim()
                val qty   = etQty.text.toString().toIntOrNull() ?: 1
                val harga = etHarga.text.toString().replace(".", "").toDoubleOrNull() ?: 0.0
                if (nama.isNotEmpty()) {
                    createItem(nama, qty, harga)
                } else {
                    Toast.makeText(this, "Nama item tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showEditItemDialog(item: ItemData, position: Int) {
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(60, 20, 60, 0) }
        val etNama  = EditText(this).apply { setText(item.namaItem) }
        val etQty   = EditText(this).apply { setText(item.qty.toString()); inputType = android.text.InputType.TYPE_CLASS_NUMBER }
        val etHarga = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            addTextChangedListener(NumberTextWatcher(this))
            val formatter = java.text.NumberFormat.getInstance(java.util.Locale("id", "ID"))
            setText(formatter.format(item.harga))
        }
        layout.addView(TextView(this).apply { text = "Nama Item" })
        layout.addView(etNama)
        layout.addView(TextView(this).apply { text = "Jumlah"; setPadding(0, 16, 0, 0) })
        layout.addView(etQty)
        layout.addView(TextView(this).apply { text = "Harga Satuan (Rp)"; setPadding(0, 16, 0, 0) })
        layout.addView(etHarga)

        AlertDialog.Builder(this)
            .setTitle("Edit Item")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val nama  = etNama.text.toString().trim()
                val qty   = etQty.text.toString().toIntOrNull() ?: 1
                val harga = etHarga.text.toString().replace(".", "").toDoubleOrNull() ?: 0.0
                if (nama.isNotEmpty()) updateItem(item.id, nama, qty, harga, position)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun createItem(nama: String, qty: Int, harga: Double) {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@DetailActivity)
                val response = api.createItem(ItemRequest(note_id = noteId, nama_item = nama, qty = qty, harga = harga))
                if (response.isSuccessful) {
                    Toast.makeText(this@DetailActivity, "Item ditambahkan!", Toast.LENGTH_SHORT).show()
                    cekDanKirimNotifikasi(nama)  // ← cek duplikat
                    loadItems()
                } else {
                    Toast.makeText(this@DetailActivity, "Gagal: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cekDanKirimNotifikasi(namaItem: String) {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@DetailActivity)
                val response = api.checkDuplicate(CheckDuplicateRequest(nama_item = namaItem, note_id = noteId))

                if (response.isSuccessful) {
                    val responseBody = response.body()
                    if (responseBody != null && responseBody.is_duplicate) {
                        val title = "Pembelian Berulang Terdeteksi"
                        val message = responseBody.message ?: ""
                        val tanggal = if (noteDate == "-" || noteDate.isBlank()) {
                            java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())
                        } else {
                            noteDate
                        }

                        NotificationHelper.showNotification(
                            context = this@DetailActivity,
                            title = title,
                            message = message,
                            tanggal = tanggal,
                            notifId = namaItem.hashCode()
                        )
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun updateItem(id: Int, nama: String, qty: Int, harga: Double, position: Int) {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@DetailActivity)
                val response = api.updateItem(id, ItemRequest(note_id = noteId, nama_item = nama, qty = qty, harga = harga))
                if (response.isSuccessful) {
                    loadItems()
                } else {
                    Toast.makeText(this@DetailActivity, "Gagal update", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteItem(id: Int, position: Int) {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@DetailActivity)
                val response = api.deleteItem(id)
                if (response.isSuccessful) {
                    itemList.removeAt(position)
                    itemAdapter.notifyItemRemoved(position)
                    updateTotals()
                    Toast.makeText(this@DetailActivity, "Item dihapus", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateTotals() {
        val total = itemList.sumOf { it.qty * it.harga }
        val tersisa = budget - total
        tvTotal.text = "Rp ${formatRupiah(total)}"
        if (tersisa < 0) {
            tvTersisa.text = "-Rp ${formatRupiah(-tersisa)} (MELEBIHI BUDGET!)"
            tvTersisa.setTextColor(Color.parseColor("#E11D48"))
        } else {
            tvTersisa.text = "Rp ${formatRupiah(tersisa)}"
            tvTersisa.setTextColor(Color.parseColor("#16A34A"))
        }
    }

    override fun onBackPressed() {
        saveNote()
        super.onBackPressed()
    }

    private fun setupNavigation() {
        findViewById<ImageView>(R.id.ivWallet).setOnClickListener { saveNote(); finish() }
        findViewById<LinearLayout>(R.id.navHome)?.setOnClickListener {
            saveNote(); startActivity(Intent(this, HomeActivity::class.java)); overridePendingTransition(0, 0); finish()
        }
        findViewById<LinearLayout>(R.id.nav_notification)?.setOnClickListener {
            saveNote(); startActivity(Intent(this, NotificationActivity::class.java)); overridePendingTransition(0, 0); finish()
        }
        findViewById<LinearLayout>(R.id.nav_calendar)?.setOnClickListener {
            saveNote(); startActivity(Intent(this, CalendarActivity::class.java)); overridePendingTransition(0, 0); finish()
        }
        findViewById<LinearLayout>(R.id.nav_settings)?.setOnClickListener {
            saveNote(); startActivity(Intent(this, SettingActivity::class.java)); overridePendingTransition(0, 0); finish()
        }
    }

    private fun requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }

    private fun formatRupiah(amount: Double): String {
        return NumberFormat.getNumberInstance(Locale("id", "ID")).format(amount)
    }
}