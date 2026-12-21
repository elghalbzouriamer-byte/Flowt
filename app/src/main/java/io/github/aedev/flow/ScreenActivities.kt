package io.github.aedev.flow

import io.github.aedev.flow.ui.SHORTS_ROUTE_PATTERN
import io.github.aedev.flow.ui.screens.history.HISTORY_ROUTE_PATTERN
import io.github.aedev.flow.ui.screens.search.SEARCH_ROUTE_PATTERN

/** Each screen with its own Activity; [startRoute] is the graph pattern it opens on. */
internal enum class AppScreen(
    val key: String,
    val activity: Class<out MainActivity>,
    val startRoute: String,
) {
    HOME("home", MainActivity::class.java, "home"),
    SEARCH("search", SearchActivity::class.java, SEARCH_ROUTE_PATTERN),
    SETTINGS("settings", SettingsActivity::class.java, "settings?target={target}"),
    SHORTS("shorts", ShortsActivity::class.java, SHORTS_ROUTE_PATTERN),
    MUSIC("music", MusicActivity::class.java, "music"),
    SUBSCRIPTIONS("subscriptions", SubscriptionsActivity::class.java, "subscriptions"),
    LIBRARY("library", LibraryActivity::class.java, "library"),
    HISTORY("history", HistoryActivity::class.java, HISTORY_ROUTE_PATTERN),
    ;

    companion object {
        /** The screen owning [route], or null for pages that open inside the current Activity. */
        fun of(route: String?): AppScreen? {
            val base = route?.substringBefore('?') ?: return null
            return entries.firstOrNull { it.key == base }
        }
    }
}

class SearchActivity : MainActivity() {
    override val screen get() = AppScreen.SEARCH
}

class SettingsActivity : MainActivity() {
    override val screen get() = AppScreen.SETTINGS
}

class ShortsActivity : MainActivity() {
    override val screen get() = AppScreen.SHORTS
}

class MusicActivity : MainActivity() {
    override val screen get() = AppScreen.MUSIC
}

class SubscriptionsActivity : MainActivity() {
    override val screen get() = AppScreen.SUBSCRIPTIONS
}

class LibraryActivity : MainActivity() {
    override val screen get() = AppScreen.LIBRARY
}

class HistoryActivity : MainActivity() {
    override val screen get() = AppScreen.HISTORY
}
