package com.example.walletnotepsas.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.walletnotepsas.R
import java.util.Calendar
import java.util.Date

data class CalendarDay(
    val dayNumber: String,
    val date: Date?,
    val isCurrentMonth: Boolean,
    val isToday: Boolean
)

class CalendarAdapter(
    private val days: List<CalendarDay>,
    private val selectedDate: Date?,
    private val markedDates: Set<String>, // Dates in "yyyy-MM-dd" format
    private val onDayClick: (Date) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder>() {

    inner class CalendarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDayNumber: TextView = itemView.findViewById(R.id.tvDayNumber)
        val viewDayBg: View = itemView.findViewById(R.id.viewDayBg)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_calendar_day, parent, false)
        return CalendarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarViewHolder, position: Int) {
        val day = days[position]
        holder.tvDayNumber.text = day.dayNumber

        // Reset backgrounds and colors
        holder.viewDayBg.setBackgroundResource(0)
        holder.tvDayNumber.setTextColor(Color.BLACK)

        if (!day.isCurrentMonth || day.date == null) {
            holder.tvDayNumber.setTextColor(Color.parseColor("#CCCCCC"))
            holder.itemView.setOnClickListener(null)
            return
        }

        // Format Date to compare and match marking (using standardized yyyy-MM-dd format)
        val standardFormatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val dateString = standardFormatter.format(day.date)

        val isSelected = selectedDate != null && isSameDay(day.date, selectedDate)
        val isMarked = markedDates.contains(dateString)

        when {
            isSelected -> {
                holder.viewDayBg.setBackgroundResource(R.drawable.bg_calendar_selected)
                holder.tvDayNumber.setTextColor(Color.WHITE)
            }
            isMarked -> {
                holder.viewDayBg.setBackgroundResource(R.drawable.bg_calendar_marked)
                holder.tvDayNumber.setTextColor(Color.parseColor("#0369A1"))
            }
            day.isToday -> {
                holder.viewDayBg.setBackgroundResource(R.drawable.bg_calendar_today)
                holder.tvDayNumber.setTextColor(Color.parseColor("#DA6B00"))
            }
            else -> {
                holder.tvDayNumber.setTextColor(Color.BLACK)
            }
        }

        holder.itemView.setOnClickListener {
            onDayClick(day.date)
        }
    }

    override fun getItemCount() = days.size

    private fun isSameDay(d1: Date, d2: Date): Boolean {
        val cal1 = Calendar.getInstance().apply { time = d1 }
        val cal2 = Calendar.getInstance().apply { time = d2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}
