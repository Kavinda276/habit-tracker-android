package com.example.wellnessmate.ui.mood

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessmate.R
import com.example.wellnessmate.data.MoodEntry
import com.example.wellnessmate.data.PreferencesStore
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MoodFragment : Fragment() {

    private lateinit var store: PreferencesStore
    private lateinit var adapter: MoodAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var moodCountTextView: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        store = PreferencesStore(requireContext())
        recyclerView = view.findViewById(R.id.recyclerMoods)
        emptyStateLayout = view.findViewById(R.id.layoutEmptyState)
        moodCountTextView = view.findViewById(R.id.tvMoodCount)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val moods = store.getMoods().toMutableList()
        adapter = MoodAdapter(moods, ::onEditMood, ::onDeleteMood)
        recyclerView.adapter = adapter

        // Update UI based on mood list
        updateEmptyState()
        updateMoodCount()

        val fab = view.findViewById<FloatingActionButton>(R.id.fabAddMood)
        fab.setOnClickListener { openAddMoodDialog() }
    }

    /**
     * Shows/hides empty state based on whether moods list is empty
     */
    private fun updateEmptyState() {
        val moods = store.getMoods()
        if (moods.isEmpty()) {
            // No moods - show empty state
            emptyStateLayout.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            // Has moods - show list
            emptyStateLayout.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    /**
     * Updates the mood count badge
     */
    private fun updateMoodCount() {
        val count = store.getMoods().size
        moodCountTextView.text = count.toString()
    }

    private fun openAddMoodDialog() {
        val emojis = listOf("😃","🙂","😐","😞","😢","🤩","😴","😡")
        var selectedEmoji: String? = null

        val container = layoutInflater.inflate(R.layout.dialog_add_mood, null)
        val noteInput = container.findViewById<TextInputEditText>(R.id.inputNote)
        val grid = container.findViewById<android.widget.GridLayout>(R.id.gridEmojis)

        emojis.forEach { emoji ->
            val tv = android.widget.TextView(requireContext()).apply {
                text = emoji
                textSize = 28f
                setPadding(12, 12, 12, 12)
                setOnClickListener {
                    selectedEmoji = emoji
                    // simple visual feedback
                    for (i in 0 until grid.childCount) {
                        val child = grid.getChildAt(i)
                        child.alpha = 0.5f
                    }
                    this.alpha = 1f
                }
                alpha = 0.5f
            }
            grid.addView(tv)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Add Mood")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val chosen = selectedEmoji ?: emojis.first()
                val note = noteInput.text?.toString()?.trim()
                saveMood(chosen, if (note.isNullOrEmpty()) null else note)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveMood(emoji: String, note: String?) {
        val newMood = MoodEntry(
            id = UUID.randomUUID().toString(),
            timestamp = Date().time,
            emoji = emoji,
            note = note
        )

        val currentMoods = store.getMoods().toMutableList()
        currentMoods.add(0, newMood)
        store.saveMoods(currentMoods)
        adapter.update(currentMoods)
        recyclerView.scrollToPosition(0)

        // Update UI after adding mood
        updateEmptyState()
        updateMoodCount()
    }

    private fun onEditMood(mood: MoodEntry) {
        val input = EditText(requireContext()).apply {
            setText(mood.note ?: "")
            hint = "How are you feeling? (optional)"
            setSingleLine(false)
            maxLines = 3
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Mood")
            .setMessage("Edit your note for ${mood.emoji}:")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val note = input.text.toString().trim()
                val updatedMood = mood.copy(note = if (note.isEmpty()) null else note)

                val allMoods = store.getMoods().toMutableList()
                val index = allMoods.indexOfFirst { it.id == mood.id }
                if (index != -1) {
                    allMoods[index] = updatedMood
                    store.saveMoods(allMoods)
                    adapter.update(allMoods)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun onDeleteMood(mood: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                val allMoods = store.getMoods().toMutableList()
                allMoods.removeAll { it.id == mood.id }
                store.saveMoods(allMoods)
                adapter.update(allMoods)

                // Update UI after deleting mood
                updateEmptyState()
                updateMoodCount()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}