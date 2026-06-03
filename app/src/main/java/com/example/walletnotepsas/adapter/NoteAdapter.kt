package com.example.walletnotepsas.adapter

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.walletnotepsas.DetailActivity
import com.example.walletnotepsas.R
import com.example.walletnotepsas.network.RetrofitClient
import com.example.walletnotepsas.network.model.NoteData
import com.example.walletnotepsas.network.model.NoteRequest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import com.google.android.material.bottomsheet.BottomSheetDialog

class NoteAdapter(
    private val context: Context,
    private val noteList: ArrayList<NoteData>,
    private val onDataChanged: () -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    inner class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        val tvDate: TextView = itemView.findViewById(R.id.tvNoteDate)
        val tvBudgetInfo: TextView = itemView.findViewById(R.id.tvBudgetInfo)
        val progressBudget: ProgressBar = itemView.findViewById(R.id.progressBudget)
        val tvBuka: TextView = itemView.findViewById(R.id.tvBuka)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = noteList[position]
        holder.tvTitle.text = note.title
        holder.tvDate.text = note.date ?: "-"

        // Progress bar disembunyikan dulu karena total item perlu fetch API terpisah
        holder.progressBudget.visibility = View.GONE
        holder.tvBudgetInfo.visibility = View.GONE

        val fmt = NumberFormat.getNumberInstance(Locale("id", "ID"))
        if (note.budget > 0) {
            holder.tvBudgetInfo.visibility = View.VISIBLE
            holder.tvBudgetInfo.text = "Budget: Rp ${fmt.format(note.budget)}"
            holder.tvBudgetInfo.setTextColor(Color.parseColor("#16A34A"))
        }

        holder.tvBuka.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("NOTE_ID", note.id)
            intent.putExtra("NOTE_TITLE", note.title)
            intent.putExtra("NOTE_BUDGET", note.budget)
            intent.putExtra("NOTE_DATE", note.date)
            context.startActivity(intent)
        }

        holder.itemView.setOnClickListener {
            val bottomSheet = BottomSheetDialog(context)
            val sheetView = LayoutInflater.from(context).inflate(R.layout.dialog_note_options, null)
            sheetView.findViewById<TextView>(R.id.tvSheetTitle).text = note.title
            
            sheetView.findViewById<View>(R.id.btnOptEdit).setOnClickListener {
                bottomSheet.dismiss()
                showEditDialog(note, position)
            }
            
            sheetView.findViewById<View>(R.id.btnOptDelete).setOnClickListener {
                bottomSheet.dismiss()
                showDeleteDialog(note, position)
            }
            
            bottomSheet.setContentView(sheetView)
            bottomSheet.show()
        }
    }

    private fun showEditDialog(note: NoteData, position: Int) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_note, null)
        val etNama = dialogView.findViewById<EditText>(R.id.etEditJudul).apply { setText(note.title) }
        val etBudget = dialogView.findViewById<EditText>(R.id.etEditBudget).apply {
            addTextChangedListener(com.example.walletnotepsas.NumberTextWatcher(this))
            val formatter = java.text.NumberFormat.getInstance(java.util.Locale("id", "ID"))
            setText(formatter.format(note.budget))
        }
        
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()
            
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<android.widget.Button>(R.id.btnEditBatal).setOnClickListener { dialog.dismiss() }
        dialogView.findViewById<android.widget.Button>(R.id.btnEditSimpan).setOnClickListener {
            val judulBaru = etNama.text.toString().trim()
            val budgetBaru = etBudget.text.toString().replace(".", "").toDoubleOrNull() ?: note.budget
            if (judulBaru.isNotEmpty()) {
                (context as? LifecycleOwner)?.lifecycleScope?.launch {
                    try {
                        val api = RetrofitClient.getInstance(context)
                        val response = api.updateNote(
                            note.id,
                            NoteRequest(title = judulBaru, date = note.date ?: "-", budget = budgetBaru)
                        )
                        if (response.isSuccessful) {
                            onDataChanged()
                            Toast.makeText(context, "Note diperbarui", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        } else {
                            Toast.makeText(context, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Judul tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }
        
        dialog.show()
    }

    private fun showDeleteDialog(note: NoteData, position: Int) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_delete_note, null)
        dialogView.findViewById<TextView>(R.id.tvDeleteMessage).text = 
            "Apakah Anda yakin ingin menghapus catatan '${note.title}'? Semua daftar belanjaan di dalamnya juga akan terhapus."
            
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()
            
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<android.widget.Button>(R.id.btnDeleteBatal).setOnClickListener { dialog.dismiss() }
        dialogView.findViewById<android.widget.Button>(R.id.btnDeleteHapus).setOnClickListener {
            (context as? LifecycleOwner)?.lifecycleScope?.launch {
                try {
                    val api = RetrofitClient.getInstance(context)
                    val response = api.deleteNote(note.id)
                    if (response.isSuccessful) {
                        noteList.removeAt(position)
                        notifyItemRemoved(position)
                        onDataChanged()
                        Toast.makeText(context, "Note berhasil dihapus", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Gagal hapus: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        dialog.show()
    }

    override fun getItemCount() = noteList.size
}