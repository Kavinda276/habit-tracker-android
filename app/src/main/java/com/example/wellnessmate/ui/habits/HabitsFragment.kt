package com.example.wellnessmate.ui.habits

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessmate.R
import com.example.wellnessmate.data.Habit
import com.example.wellnessmate.data.PreferencesStore
import com.example.wellnessmate.widget.HabitsWidgetProvider
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import android.widget.EditText
import java.util.UUID
import com.google.android.material.progressindicator.CircularProgressIndicator
import android.widget.TextView

class HabitsFragment : Fragment() {
    private lateinit var recycler: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var store: PreferencesStore
    private lateinit var adapter: HabitsAdapter
    private lateinit var progressText: TextView
    private lateinit var circularIndicator: CircularProgressIndicator
    private lateinit var linearIndicator: com.google.android.material.progressindicator.LinearProgressIndicator

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        store = PreferencesStore(requireContext())
        recycler = view.findViewById(R.id.recyclerHabits)
        fab = view.findViewById(R.id.fabAddHabit)
        progressText = view.findViewById(R.id.textProgress)
        circularIndicator = view.findViewById(R.id.circularProgress)
        linearIndicator = view.findViewById(R.id.linearProgress)

        recycler.layoutManager = LinearLayoutManager(requireContext())
        adapter = HabitsAdapter(
            items = store.getHabits().toMutableList(),
            isCompleted = { id -> store.getCompletionForDate().contains(id) },
            onToggle = { id, checked ->
                val set = store.getCompletionForDate()
                if (checked) set.add(id) else set.remove(id)
                store.setCompletionForDate(set)
                updateProgress()
            },
            onDelete = { habit ->
                val newList = store.getHabits().filter { it.id != habit.id }
                store.saveHabits(newList)
                adapter.update(newList)
                val set = store.getCompletionForDate()
                set.remove(habit.id)
                store.setCompletionForDate(set)
                updateProgress()
            }
        )
        recycler.adapter = adapter

        adapter.onEdit = { habit -> showEditHabitDialog(habit) }

        fab.setOnClickListener { showAddHabitDialog() }
        updateProgress()
    }

    override fun onResume() {
        super.onResume()
        // Refresh progress based on today's key; previous days remain separate by key
        adapter.update(store.getHabits())
        updateProgress()
    }

    private fun showAddHabitDialog() {
        val til = TextInputLayout(requireContext())
        val input = TextInputEditText(til.context)
        til.hint = "Habit name"
        til.addView(input)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Habit")
            .setView(til)
            .setPositiveButton("Add") { dialog, _ ->
                val title = input.text?.toString()?.trim().orEmpty()
                if (title.isNotEmpty()) {
                    val newList = store.getHabits().toMutableList()
                    newList.add(Habit(UUID.randomUUID().toString(), title))
                    store.saveHabits(newList)
                    adapter.update(newList)
                    updateProgress()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val til = TextInputLayout(requireContext())
        val input = TextInputEditText(til.context)
        til.hint = "Habit name"
        input.setText(habit.title)
        til.addView(input)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Habit")
            .setView(til)
            .setPositiveButton("Save") { dialog, _ ->
                val title = input.text?.toString()?.trim().orEmpty()
                if (title.isNotEmpty()) {
                    val newList = store.getHabits().map { if (it.id == habit.id) habit.copy(title = title) else it }
                    store.saveHabits(newList)
                    adapter.update(newList)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun updateProgress() {
        val habits = store.getHabits()
        val completed = store.getCompletionForDate().size
        val total = habits.size
        progressText.text = "$completed of $total completed"
        val pct = if (total == 0) 0 else (completed * 100 / total)
        circularIndicator.progress = pct
        linearIndicator.progress = pct
        
        // Update home-screen widget
        updateWidget()
    }
    
    private fun updateWidget() {
        val context = requireContext()
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val widgetComponent = ComponentName(context, HabitsWidgetProvider::class.java)
        val widgetIds = appWidgetManager.getAppWidgetIds(widgetComponent)
        
        if (widgetIds.isNotEmpty()) {
            val updateIntent = Intent(context, HabitsWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
            }
            context.sendBroadcast(updateIntent)
        }
    }
}



