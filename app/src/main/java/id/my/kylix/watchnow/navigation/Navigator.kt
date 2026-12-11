package id.my.kylix.watchnow.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

class Navigator(
    private val mutableBackStack: MutableList<NavKey>,
) {
    val backStack: List<NavKey>
        get() = mutableBackStack

    val currentRoute: NavKey?
        get() = mutableBackStack.lastOrNull()

    fun navigate(route: NavKey) {
        mutableBackStack.add(route)
    }

    fun goBack(): Boolean {
        if (mutableBackStack.size <= 1) return false
        mutableBackStack.removeAt(mutableBackStack.lastIndex)
        return true
    }

    fun replace(route: NavKey) {
        if (mutableBackStack.isNotEmpty()) {
            mutableBackStack[mutableBackStack.lastIndex] = route
        } else {
            mutableBackStack.add(route)
        }
    }
}

@Composable
fun rememberWatchNowNavigator(
    startRoute: NavKey = AppRoute.Home,
): Navigator {
    val backStack = rememberNavBackStack(startRoute)
    return remember(backStack) {
        Navigator(backStack)
    }
}
