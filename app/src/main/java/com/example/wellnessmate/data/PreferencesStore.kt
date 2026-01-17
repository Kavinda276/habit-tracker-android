package com.example.wellnessmate.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Habit(val id: String, val title: String)
data class MoodEntry(val id: String, val timestamp: Long, val emoji: String, val note: String?)

class PreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences("wellness_prefs", Context.MODE_PRIVATE)

    fun getHabits(): List<Habit> {
        val json = prefs.getString("habits", "[]") ?: "[]"
        val arr = JSONArray(json)
        val list = mutableListOf<Habit>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(Habit(o.getString("id"), o.getString("title")))
        }
        return list
    }

    fun saveHabits(habits: List<Habit>) {
        val arr = JSONArray()
        habits.forEach { h ->
            val o = JSONObject()
            o.put("id", h.id)
            o.put("title", h.title)
            arr.put(o)
        }
        prefs.edit().putString("habits", arr.toString()).apply()
    }

    fun getTodayKey(): String = java.time.LocalDate.now().toString()

    fun getCompletionForDate(dateKey: String = getTodayKey()): MutableSet<String> {
        return prefs.getStringSet("complete_$dateKey", emptySet())?.toMutableSet() ?: mutableSetOf()
    }

    fun setCompletionForDate(completedIds: Set<String>, dateKey: String = getTodayKey()) {
        prefs.edit().putStringSet("complete_$dateKey", completedIds.toSet()).apply()
    }

    fun getMoods(): List<MoodEntry> {
        val json = prefs.getString("moods", "[]") ?: "[]"
        val arr = JSONArray(json)
        val list = mutableListOf<MoodEntry>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                MoodEntry(
                    id = o.getString("id"),
                    timestamp = o.getLong("timestamp"),
                    emoji = o.getString("emoji"),
                    note = if (o.has("note")) o.optString("note") else null
                )
            )
        }
        return list.sortedByDescending { it.timestamp }
    }

    fun saveMoods(moods: List<MoodEntry>) {
        val arr = JSONArray()
        moods.forEach { m ->
            val o = JSONObject()
            o.put("id", m.id)
            o.put("timestamp", m.timestamp)
            o.put("emoji", m.emoji)
            if (m.note != null) o.put("note", m.note)
            arr.put(o)
        }
        prefs.edit().putString("moods", arr.toString()).apply()
    }

    // Settings
    fun isHydrationEnabled(): Boolean = prefs.getBoolean("hydration_enabled", false)
    fun setHydrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("hydration_enabled", enabled).apply()
    }

    // interval in minutes
    fun getHydrationIntervalMinutes(): Int = prefs.getInt("hydration_interval_min", 120)
    fun setHydrationIntervalMinutes(minutes: Int) {
        prefs.edit().putInt("hydration_interval_min", minutes).apply()
    }

    fun resetAllData() {
        // Clears habits, completions, moods and settings
        prefs.edit().clear().apply()
    }
    
    // Step counting methods
    fun getTodayStepCount(): Int = prefs.getInt("steps_${getTodayKey()}", 0)
    fun setTodayStepCount(count: Int) {
        prefs.edit().putInt("steps_${getTodayKey()}", count).apply()
    }
    
    fun getStepGoal(): Int = prefs.getInt("step_goal", 10000) // Default 10,000 steps
    fun setStepGoal(goal: Int) {
        prefs.edit().putInt("step_goal", goal).apply()
    }
}


