package com.example.wellnessmate.interfaces

/**
 * Interface for communication between fragments and MainActivity
 * Allows fragments to request tab navigation changes
 */
interface NavigationInterface {
    fun navigateToTab(tabId: Int)
}
