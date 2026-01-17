package com.example.wellnessmate

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.wellnessmate.ui.home.HomeFragment
import com.example.wellnessmate.ui.habits.HabitsFragment
import com.example.wellnessmate.ui.mood.MoodFragment
import com.example.wellnessmate.ui.settings.SettingsFragment
import com.example.wellnessmate.data.PreferencesStore
import com.example.wellnessmate.interfaces.NavigationInterface
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity(), NavigationInterface {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.nav_host_container, HomeFragment())
                .commit()
        }
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.nav_host_container, HomeFragment())
                        .commit()
                    true
                }
                R.id.nav_habits -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.nav_host_container, HabitsFragment())
                        .commit()
                    true
                }
                R.id.nav_mood -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.nav_host_container, MoodFragment())
                        .commit()
                    true
                }
                R.id.nav_settings -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.nav_host_container, SettingsFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Implementation of NavigationInterface
     * Allows fragments to request tab navigation
     */
    override fun navigateToTab(tabId: Int) {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = tabId
    }
}