package com.example.wellnessmate.ui.habits

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessmate.R
import com.example.wellnessmate.data.Habit

class HabitsAdapter(
    private var items: MutableList<Habit>,
    private val isCompleted: (String) -> Boolean,
    private val onToggle: (String, Boolean) -> Unit,
    private val onDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitVH>() {

    class HabitVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val check: CheckBox = itemView.findViewById(R.id.checkComplete)
        val title: TextView = itemView.findViewById(R.id.textTitle)
        val delete: ImageButton = itemView.findViewById(R.id.buttonDelete)
        val edit: ImageButton = itemView.findViewById(R.id.buttonEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return HabitVH(v)
    }

    override fun onBindViewHolder(holder: HabitVH, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        val completed = isCompleted(item.id)
        holder.check.isChecked = completed
        holder.check.setOnCheckedChangeListener(null)
        holder.check.isChecked = completed
        holder.check.setOnCheckedChangeListener { _, isChecked -> onToggle(item.id, isChecked) }
        holder.delete.setOnClickListener { onDelete(item) }
        holder.edit.setOnClickListener { onEdit?.invoke(item) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<Habit>) {
        items = newItems.toMutableList()
        notifyDataSetChanged()
    }
    var onEdit: ((Habit) -> Unit)? = null
}


