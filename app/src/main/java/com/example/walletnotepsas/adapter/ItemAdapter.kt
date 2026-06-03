package com.example.walletnotepsas.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.walletnotepsas.R
import com.example.walletnotepsas.network.model.ItemData
import java.text.NumberFormat
import java.util.Locale

class ItemAdapter(
    private val context: Context,
    private val itemList: ArrayList<ItemData>,
    private val onEdit: (ItemData, Int) -> Unit,
    private val onDelete: (ItemData, Int) -> Unit
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    inner class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvItemName)
        val tvQty: TextView = itemView.findViewById(R.id.tvItemQty)
        val tvHarga: TextView = itemView.findViewById(R.id.tvItemPrice)
        val btnOptions: android.widget.ImageView = itemView.findViewById(R.id.btnItemOptions)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_row, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = itemList[position]
        holder.tvNama.text = item.namaItem
        holder.tvQty.text = "${item.qty}x"
        holder.tvHarga.text = "Rp ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.harga)}"

        val showOptions = {
            val bottomSheet = com.google.android.material.bottomsheet.BottomSheetDialog(context)
            val sheetView = LayoutInflater.from(context).inflate(R.layout.dialog_item_options, null)
            sheetView.findViewById<TextView>(R.id.tvItemSheetTitle).text = item.namaItem
            
            sheetView.findViewById<View>(R.id.btnItemOptEdit).setOnClickListener {
                bottomSheet.dismiss()
                onEdit(item, position)
            }
            
            sheetView.findViewById<View>(R.id.btnItemOptDelete).setOnClickListener {
                bottomSheet.dismiss()
                onDelete(item, position)
            }
            
            bottomSheet.setContentView(sheetView)
            bottomSheet.show()
        }

        holder.itemView.setOnClickListener { showOptions() }
        holder.btnOptions.setOnClickListener { showOptions() }
    }

    override fun getItemCount() = itemList.size
}