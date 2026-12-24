package com.vehicledashboard.core.navigation

import androidx.navigation3.runtime.NavKey

/**
 * Changes the back stack that decides which screen is shown.
 */
class Navigator(private val backStack: MutableList<NavKey>) {

    /**
     * Opens [key], unless it is already shown, for example after a double tap.
     */
    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) backStack.add(key)
    }

    /**
     * Closes the current screen, but never the first one.
     */
    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}
