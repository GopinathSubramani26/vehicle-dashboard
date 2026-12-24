package com.vehicledashboard.core.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Test
import kotlin.test.assertEquals

class NavigatorTest {

    private val backStack = mutableListOf<NavKey>(ListKey)
    private val navigator = Navigator(backStack)

    @Test
    fun navigate_twiceToSameKey_opensItOnce() {
        navigator.navigate(DetailsKey("1"))
        navigator.navigate(DetailsKey("1"))

        assertEquals(listOf(ListKey, DetailsKey("1")), backStack)
    }

    @Test
    fun goBack_keepsFirstScreen() {
        navigator.navigate(DetailsKey("1"))

        navigator.goBack()
        navigator.goBack()

        assertEquals(listOf<NavKey>(ListKey), backStack)
    }
}

private data object ListKey : NavKey

private data class DetailsKey(val id: String) : NavKey
