package com.example.wellnessmate.ui.mood

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessmate.R
import com.example.wellnessmate.data.MoodEntry
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodAdapter(
    private var items: MutableList<MoodEntry>,
    private val onEdit: (MoodEntry) -> Unit,
    private val onDelete: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodVH>() {

    class MoodVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emoji: TextView = itemView.findViewById(R.id.textEmoji)
        val note: TextView = itemView.findViewById(R.id.textNote)
        val time: TextView = itemView.findViewById(R.id.textTime)
        val editButton: MaterialButton = itemView.findViewById(R.id.buttonEdit)
        val deleteButton: MaterialButton = itemView.findViewById(R.id.buttonDelete)
    }

    private val timeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodVH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mood, parent, false)
        return MoodVH(view)
    }

    override fun onBindViewHolder(holder: MoodVH, position: Int) {
        val item = items[position]
        holder.emoji.text = item.emoji
        holder.time.text = timeFormat.format(Date(item.timestamp))
        holder.note.text = item.note ?: ""
        holder.note.visibility = if (item.note.isNullOrEmpty()) View.GONE else View.VISIBLE
        
        holder.editButton.setOnClickListener { onEdit(item) }
        holder.deleteButton.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<MoodEntry>) {
        items = newItems.toMutableList()
        notifyDataSetChanged()
    }
}



