package com.example.wellnessmate.ui.home

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.wellnessmate.R
import com.example.wellnessmate.data.MoodEntry
import com.example.wellnessmate.data.PreferencesStore
import com.example.wellnessmate.services.StepCounterService
import com.example.wellnessmate.interfaces.NavigationInterface
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.*

/**
 * Home Fragment - Main dashboard showing step counter, habits progress, and mood summary
 * Implements step counting as advanced feature using accelerometer sensor
 */
class HomeFragment : Fragment() {

    // UI Components
    private lateinit var tvStepCount: android.widget.TextView
    private lateinit var tvStepGoal: android.widget.TextView
    private lateinit var tvStepPercentage: android.widget.TextView
    private lateinit var tvStepStatus: android.widget.TextView
    private lateinit var circularStepProgress: CircularProgressIndicator
    private lateinit var btnResetSteps: MaterialButton
    private lateinit var btnSetGoal: MaterialButton

    private lateinit var tvHabitsCount: android.widget.TextView
    private lateinit var tvHabitsProgress: android.widget.TextView
    private lateinit var tvHabitsSubtext: android.widget.TextView
    private lateinit var circularHabitsProgress: CircularProgressIndicator
    private lateinit var btnViewHabits: MaterialButton

    private lateinit var tvMoodCount: android.widget.TextView
    private lateinit var tvTodayMood: android.widget.TextView
    private lateinit var tvWeekMood: android.widget.TextView
    private lateinit var tvMoodTrend: android.widget.TextView
    private lateinit var btnLogMood: MaterialButton

    // Data and Services
    private lateinit var preferencesStore: PreferencesStore
    private var stepCounterService: StepCounterService? = null
    private var isServiceBound = false
    private var navigationInterface: NavigationInterface? = null

    // Service connection for step counter
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as StepCounterService.StepCounterBinder
            stepCounterService = binder.getService()
            isServiceBound = true
            updateStepDisplay()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isServiceBound = false
            stepCounterService = null
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        preferencesStore = PreferencesStore(requireContext())
        navigationInterface = activity as? NavigationInterface
        initializeViews(view)
        setupClickListeners()
        checkPermissionsAndStartService()
        updateAllDisplays()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews(view: View) {
        // Step counter views
        tvStepCount = view.findViewById(R.id.tvStepCount)
        tvStepGoal = view.findViewById(R.id.tvStepGoal)
        tvStepPercentage = view.findViewById(R.id.tvStepPercentage)
        tvStepStatus = view.findViewById(R.id.tvStepStatus)
        circularStepProgress = view.findViewById(R.id.circularStepProgress)
        btnResetSteps = view.findViewById(R.id.btnResetSteps)
        btnSetGoal = view.findViewById(R.id.btnSetGoal)

        // Habits progress views
        tvHabitsCount = view.findViewById(R.id.tvHabitsCount)
        tvHabitsProgress = view.findViewById(R.id.tvHabitsProgress)
        tvHabitsSubtext = view.findViewById(R.id.tvHabitsSubtext)
        circularHabitsProgress = view.findViewById(R.id.circularHabitsProgress)
        btnViewHabits = view.findViewById(R.id.btnViewHabits)

        // Mood summary views
        tvMoodCount = view.findViewById(R.id.tvMoodCount)
        tvTodayMood = view.findViewById(R.id.tvTodayMood)
        tvWeekMood = view.findViewById(R.id.tvWeekMood)
        tvMoodTrend = view.findViewById(R.id.tvMoodTrend)
        btnLogMood = view.findViewById(R.id.btnLogMood)
    }

    /**
     * Setup click listeners for all buttons
     */
    private fun setupClickListeners() {
        btnResetSteps.setOnClickListener { resetStepCount() }
        btnSetGoal.setOnClickListener { showSetGoalDialog() }
        btnViewHabits.setOnClickListener { navigateToHabits() }
        btnLogMood.setOnClickListener { navigateToMood() }
        
        // Add long press on step count for testing
        tvStepCount.setOnLongClickListener {
            showTestStepDialog()
            true
        }
    }

    /**
     * Check permissions and start step counter service
     */
    private fun checkPermissionsAndStartService() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACTIVITY_RECOGNITION) 
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACTIVITY_RECOGNITION),
                PERMISSION_REQUEST_CODE
            )
        } else {
            startStepCounterService()
        }
    }

    /**
     * Start the step counter service
     */
    private fun startStepCounterService() {
        val intent = Intent(requireContext(), StepCounterService::class.java)
        requireContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        requireContext().startService(intent)
        tvStepStatus.text = "● Active"
        tvStepStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.wm_secondary_green))
    }

    /**
     * Update all displays on the home screen
     */
    private fun updateAllDisplays() {
        updateStepDisplay()
        updateHabitsDisplay()
        updateMoodDisplay()
    }

    /**
     * Update step counter display
     */
    private fun updateStepDisplay() {
        val stepCount = preferencesStore.getTodayStepCount()
        val stepGoal = preferencesStore.getStepGoal()
        val percentage = if (stepGoal > 0) (stepCount * 100) / stepGoal else 0

        tvStepCount.text = formatNumber(stepCount)
        tvStepGoal.text = "of ${formatNumber(stepGoal)} steps"
        tvStepPercentage.text = "${minOf(percentage, 100)}%"
        
        circularStepProgress.progress = minOf(percentage, 100)
    }

    /**
     * Update habits progress display
     */
    private fun updateHabitsDisplay() {
        val habits = preferencesStore.getHabits()
        val completed = preferencesStore.getCompletionForDate().size
        val total = habits.size
        val percentage = if (total > 0) (completed * 100) / total else 0

        tvHabitsCount.text = "$completed/$total"
        tvHabitsProgress.text = "$percentage% Complete"
        tvHabitsSubtext.text = when {
            completed == total && total > 0 -> "All habits completed! 🎉"
            completed > 0 -> "$completed habit${if (completed > 1) "s" else ""} completed"
            else -> "Start your wellness journey!"
        }
        
        circularHabitsProgress.progress = percentage
    }

    /**
     * Update mood summary display
     */
    private fun updateMoodDisplay() {
        val moods = preferencesStore.getMoods()
        tvMoodCount.text = "${moods.size} entries"

        // Today's mood
        val todayMood = getTodayMood(moods)
        tvTodayMood.text = todayMood ?: "😐"

        // Week average mood
        val weekMood = getWeekAverageMood(moods)
        tvWeekMood.text = weekMood

        // Mood trend
        val trend = getMoodTrend(moods)
        tvMoodTrend.text = trend
    }

    /**
     * Get today's mood emoji
     */
    private fun getTodayMood(moods: List<MoodEntry>): String? {
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)
        
        return moods.firstOrNull { 
            Date(it.timestamp).after(today.time) 
        }?.emoji
    }

    /**
     * Get week average mood
     */
    private fun getWeekAverageMood(moods: List<MoodEntry>): String {
        val weekAgo = Calendar.getInstance()
        weekAgo.add(Calendar.DAY_OF_YEAR, -7)
        
        val weekMoods = moods.filter { 
            Date(it.timestamp).after(weekAgo.time) 
        }
        
        if (weekMoods.isEmpty()) return "😐"
        
        // Simple mood scoring (can be enhanced)
        val moodScores = weekMoods.map { mood ->
            when (mood.emoji) {
                "😢" -> 1
                "😞" -> 2
                "😐" -> 3
                "🙂" -> 4
                "😊" -> 5
                "🤩" -> 5
                else -> 3
            }
        }
        
        val average = moodScores.average().toInt()
        return when (average) {
            1 -> "😢"
            2 -> "😞"
            3 -> "😐"
            4 -> "🙂"
            5 -> "😊"
            else -> "😐"
        }
    }

    /**
     * Get mood trend indicator
     */
    private fun getMoodTrend(moods: List<MoodEntry>): String {
        if (moods.size < 2) return "📊"
        
        val recent = moods.take(3)
        val older = moods.drop(3).take(3)
        
        if (older.isEmpty()) return "📊"
        
        val recentAvg = recent.map { 
            when (it.emoji) {
                "😢" -> 1; "😞" -> 2; "😐" -> 3; "🙂" -> 4; "😊" -> 5; "🤩" -> 5
                else -> 3
            }
        }.average()
        
        val olderAvg = older.map { 
            when (it.emoji) {
                "😢" -> 1; "😞" -> 2; "😐" -> 3; "🙂" -> 4; "😊" -> 5; "🤩" -> 5
                else -> 3
            }
        }.average()
        
        return when {
            recentAvg > olderAvg + 0.5 -> "📈"
            recentAvg < olderAvg - 0.5 -> "📉"
            else -> "➡️"
        }
    }

    /**
     * Reset step count for today
     */
    private fun resetStepCount() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Reset Step Count")
            .setMessage("Are you sure you want to reset today's step count?")
            .setPositiveButton("Reset") { _, _ ->
                preferencesStore.setTodayStepCount(0)
                stepCounterService?.resetTodayStepCount()
                updateStepDisplay()
                Toast.makeText(requireContext(), "Step count reset", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Show dialog to set step goal
     */
    private fun showSetGoalDialog() {
        val inputLayout = TextInputLayout(requireContext())
        val input = TextInputEditText(inputLayout.context)
        inputLayout.hint = "Daily step goal"
        input.setText(preferencesStore.getStepGoal().toString())
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        inputLayout.addView(input)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Set Step Goal")
            .setView(inputLayout)
            .setPositiveButton("Set") { _, _ ->
                val goal = input.text?.toString()?.toIntOrNull() ?: 10000
                preferencesStore.setStepGoal(goal)
                updateStepDisplay()
                Toast.makeText(requireContext(), "Goal set to ${formatNumber(goal)} steps", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Navigate to habits tab
     */
    private fun navigateToHabits() {
        navigationInterface?.navigateToTab(R.id.nav_habits)
    }

    /**
     * Navigate to mood tab
     */
    private fun navigateToMood() {
        navigationInterface?.navigateToTab(R.id.nav_mood)
    }

    /**
     * Show dialog to add test steps
     */
    private fun showTestStepDialog() {
        val inputLayout = TextInputLayout(requireContext())
        val input = TextInputEditText(inputLayout.context)
        inputLayout.hint = "Add test steps"
        input.setText("100")
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        inputLayout.addView(input)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Test Step Counter")
            .setMessage("Add test steps to verify functionality")
            .setView(inputLayout)
            .setPositiveButton("Add") { _, _ ->
                val steps = input.text?.toString()?.toIntOrNull() ?: 0
                stepCounterService?.addSteps(steps)
                updateStepDisplay()
                Toast.makeText(requireContext(), "Added $steps test steps", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Format number with commas
     */
    private fun formatNumber(number: Int): String {
        return String.format("%,d", number)
    }

    override fun onResume() {
        super.onResume()
        updateAllDisplays()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isServiceBound) {
            requireContext().unbindService(serviceConnection)
            isServiceBound = false
        }
    }

    companion object {
        private const val PERMISSION_REQUEST_CODE = 1001
    }
}
