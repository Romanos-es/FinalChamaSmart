package com.rom.chamaup.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen(ROUTE_LOGIN)
    object Register : Screen(ROUTE_REGISTER)
    object Dashboard : Screen(ROUTE_DASHBOARD)
    object Members : Screen(ROUTE_MEMBERS)
    object Contributions : Screen(ROUTE_CONTRIBUTIONS)
    object Analytics : Screen(ROUTE_ANALYTICS)
    object Splash : Screen(ROUTE_SPLASH)
}
