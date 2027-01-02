package app.kamy.saatApp.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import app.kamy.saatApp.R

enum class RootTab(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val selectedIconRes: Int,
    @DrawableRes val unselectedIconRes: Int
) {
    Today(
        route = "today",
        labelRes = R.string.nav_home,
        selectedIconRes = R.drawable.saat_nav_art_home,
        unselectedIconRes = R.drawable.saat_nav_art_home
    ),
    Quran(
        route = "quran",
        labelRes = R.string.nav_quran,
        selectedIconRes = R.drawable.saat_nav_art_quran,
        unselectedIconRes = R.drawable.saat_nav_art_quran
    ),
    Tools(
        route = "tools",
        labelRes = R.string.nav_spiritual,
        selectedIconRes = R.drawable.saat_nav_art_tools,
        unselectedIconRes = R.drawable.saat_nav_art_tools
    ),
    Account(
        route = "account",
        labelRes = R.string.nav_setting,
        selectedIconRes = R.drawable.saat_nav_art_settings,
        unselectedIconRes = R.drawable.saat_nav_art_settings
    );

    companion object {
        val Default = Today

        val mainTabs: List<RootTab> = listOf(Today, Quran, Tools, Account)
    }
}
