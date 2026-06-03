package com.example.walletnotepsas.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.walletnotepsas.R
import com.example.walletnotepsas.model.NotifikasiItem

class NotificationAdapter(
    private val context: Context,
    private val list: ArrayList<NotifikasiItem>
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvNotifTitle)
        val tvMessage: TextView = itemView.findViewById(R.id.tvNotifMessage)
        val tvTanggal: TextView = itemView.findViewById(R.id.tvNotifTanggal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.tvTitle.text = item.title
        holder.tvTanggal.text = item.tanggal
        
        if (item.message.isNullOrBlank()) {
            holder.tvMessage.visibility = View.GONE
        } else {
            holder.tvMessage.visibility = View.VISIBLE
            holder.tvMessage.text = item.message
        }
    }

    override fun getItemCount() = list.size
}