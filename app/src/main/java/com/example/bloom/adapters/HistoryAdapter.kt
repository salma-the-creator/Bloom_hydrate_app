package com.example.bloom.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bloom.R
import com.example.bloom.domain.model.WaterIntake
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(
    private var intakes: List<WaterIntake> = emptyList()
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    inner class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val amountText: TextView = itemView.findViewById(R.id.amount_text)
        val dateText: TextView = itemView.findViewById(R.id.date_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val intake = intakes[position]
        
        holder.amountText.text = "${intake.amount}ml"
        holder.dateText.text = formatTimestamp(intake.timestamp)
    }

    override fun getItemCount(): Int = intakes.size

    fun updateIntakes(newIntakes: List<WaterIntake>) {
        intakes = newIntakes
        notifyDataSetChanged()
    }

    private fun formatTimestamp(timestamp: Long): String {
        val calendar = Calendar.getInstance()
        val now = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        
        val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFormatFull = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        
        return when {
            // Today
            calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            calendar.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR) -> {
                "Aujourd'hui, ${dateFormat.format(calendar.time)}"
            }
            // Yesterday
            calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            calendar.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR) - 1 -> {
                "Hier, ${dateFormat.format(calendar.time)}"
            }
            // Other dates
            else -> dateFormatFull.format(calendar.time)
        }
    }
}

