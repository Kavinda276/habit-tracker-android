package com.example.wellnessmate.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Switch
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.wellnessmate.R
import com.example.wellnessmate.data.PreferencesStore
import com.example.wellnessmate.notifications.HydrationScheduler
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsFragment : Fragment() {
    private lateinit var prefs: PreferencesStore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PreferencesStore(requireContext())

        val switchHydration = view.findViewById<Switch>(R.id.switchHydration)
        val spinner = view.findViewById<Spinner>(R.id.spinnerInterval)
        val btnShareMood = view.findViewById<Button>(R.id.btnShareMood)
        val btnReset = view.findViewById<Button>(R.id.btnResetData)
        val btnTestHydration = view.findViewById<Button>(R.id.btnTestHydration)

        // Set up interval options
        val intervals = listOf(30, 60, 90, 120, 180)
        val labels = intervals.map { "${it} min" }
        spinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, labels)

        // Load settings
        switchHydration.isChecked = prefs.isHydrationEnabled()
        spinner.setSelection(intervals.indexOfFirst { it == prefs.getHydrationIntervalMinutes() }.let { if (it >= 0) it else 3 })
        spinner.isEnabled = switchHydration.isChecked

        // Listeners
        switchHydration.setOnCheckedChangeListener { _, isChecked ->
            prefs.setHydrationEnabled(isChecked)
            spinner.isEnabled = isChecked
            if (isChecked) {
                HydrationScheduler.scheduleRepeating(requireContext(), prefs.getHydrationIntervalMinutes())
            } else {
                HydrationScheduler.cancel(requireContext())
            }
        }

        spinner.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, v: View?, position: Int, id: Long) {
                val minutes = intervals[position]
                prefs.setHydrationIntervalMinutes(minutes)
                if (switchHydration.isChecked) {
                    HydrationScheduler.cancel(requireContext())
                    HydrationScheduler.scheduleRepeating(requireContext(), minutes)
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })

        btnShareMood.setOnClickListener {
            val moods = prefs.getMoods()
            val recent = moods.take(7)
            val summary = if (recent.isEmpty()) getString(R.string.app_name) + ": No recent moods" else recent.joinToString("\n") {
                val date = SimpleDateFormat("EEE, d MMM HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                "$date - ${it.emoji}${if (it.note != null) " - ${it.note}" else ""}"
            }
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_TEXT, summary)
            startActivity(Intent.createChooser(intent, getString(R.string.settings_share_mood)))
        }

        btnTestHydration.setOnClickListener {
            // Test hydration notification immediately
            val intent = Intent(requireContext(), com.example.wellnessmate.notifications.HydrationReceiver::class.java)
            requireContext().sendBroadcast(intent)
            android.widget.Toast.makeText(requireContext(), "Test hydration notification sent!", android.widget.Toast.LENGTH_SHORT).show()
        }

        btnReset.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.settings_reset_data)
                .setMessage(R.string.settings_reset_hint)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    prefs.resetAllData()
                    // Reload UI defaults
                    switchHydration.isChecked = prefs.isHydrationEnabled()
                    spinner.setSelection(intervals.indexOfFirst { it == prefs.getHydrationIntervalMinutes() }.let { if (it >= 0) it else 3 })
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }
}



