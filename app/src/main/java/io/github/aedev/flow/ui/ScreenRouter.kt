package io.github.aedev.flow.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import io.github.aedev.flow.AppScreen
import io.github.aedev.flow.MainActivity

/** Moves a page that has its own Activity there, and closes a screen Activity whose pages are all gone. */
@Composable
internal fun ScreenActivityRouter(
    navController: NavController,
    activity: ComponentActivity,
) {
    val own = (activity as? MainActivity)?.screen ?: return
    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { entry ->
            val pattern = entry.destination.route ?: return@collect
            val target = AppScreen.of(pattern) ?: return@collect
            if (target == own || navController.previousBackStackEntry == null) return@collect
            // Without arguments of its own the screen's start page is already the right one.
            val hasArguments = entry.arguments?.let { args -> entry.destination.arguments.keys.any { args.getString(it) != null } } == true
            val route = filledRoute(pattern, entry.arguments).takeIf { hasArguments }
            navController.popBackStack()
            activity.startActivity(
                Intent(activity, target.activity)
                    .putExtra(MainActivity.EXTRA_SCREEN_ROUTE, route)
                    // NO_USER_ACTION keeps a playing video from entering picture-in-picture.
                    .addFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_NO_USER_ACTION,
                    ),
            )
        }
    }
    if (own != AppScreen.HOME) {
        LaunchedEffect(navController) {
            var opened = false
            navController.currentBackStack.collect { stack ->
                val hasPage = stack.any { it.destination.route != null }
                if (opened && !hasPage) activity.finish()
                opened = opened || hasPage
            }
        }
    }
}

/** [pattern] with its arguments filled in again; query arguments without a value are left out. */
@Suppress("DEPRECATION")
private fun filledRoute(
    pattern: String,
    args: Bundle?,
): String {
    val placeholder = Regex("\\{(\\w+)\\}")

    fun value(name: String) = args?.get(name)?.toString()
    val path = placeholder.replace(pattern.substringBefore('?')) { Uri.encode(value(it.groupValues[1]).orEmpty()) }
    val query =
        pattern
            .substringAfter('?', "")
            .split('&')
            .mapNotNull { pair ->
                val name = placeholder.find(pair)?.groupValues?.get(1) ?: return@mapNotNull null
                value(name)?.let { "${pair.substringBefore('=')}=${Uri.encode(it)}" }
            }.joinToString("&")
    return if (query.isEmpty()) path else "$path?$query"
}
