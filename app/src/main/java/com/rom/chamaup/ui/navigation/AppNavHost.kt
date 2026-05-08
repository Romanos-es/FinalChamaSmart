package com.rom.chamaup.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rom.chamaup.ui.screens.*
import com.rom.chamaup.viewmodel.AuthViewModel
import com.rom.chamaup.viewmodel.ChamaViewModel

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel,
    chamaViewModel: ChamaViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ROUTE_SPLASH) {
            SplashScreen(
                onNextScreen = {
                    navController.navigate(ROUTE_LOGIN) {
                        popUpTo(ROUTE_SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(ROUTE_LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(ROUTE_SELECT_CHAMA) {
                        popUpTo(ROUTE_LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(ROUTE_REGISTER)
                }
            )
        }
        composable(ROUTE_REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(ROUTE_SELECT_CHAMA) {
                        popUpTo(ROUTE_REGISTER) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable(ROUTE_SELECT_CHAMA) {
            SelectChamaScreen(
                authViewModel = authViewModel,
                chamaViewModel = chamaViewModel,
                onChamaSelected = {
                    navController.navigate(ROUTE_DASHBOARD)
                },
                onNavigateToRegisterChama = {
                    navController.navigate(ROUTE_REGISTER_CHAMA)
                },
                onLogout = {
                    navController.navigate(ROUTE_LOGIN) {
                        popUpTo(ROUTE_SELECT_CHAMA) { inclusive = true }
                    }
                }
            )
        }
        composable(ROUTE_REGISTER_CHAMA) {
            RegisterChamaScreen(
                authViewModel = authViewModel,
                chamaViewModel = chamaViewModel,
                onChamaRegistered = {
                    navController.navigate(ROUTE_DASHBOARD) {
                        popUpTo(ROUTE_SELECT_CHAMA) { inclusive = false }
                    }
                }
            )
        }
        composable(ROUTE_DASHBOARD) {
            DashboardScreen(
                authViewModel = authViewModel,
                viewModel = chamaViewModel,
                onNavigateToPay = { navController.navigate(ROUTE_CONTRIBUTIONS) },
                onNavigateToMembers = { navController.navigate(ROUTE_MEMBERS) },
                onNavigateToStats = { navController.navigate(ROUTE_ANALYTICS) }
            )
        }
        composable(ROUTE_MEMBERS) {
            MembersScreen(authViewModel, chamaViewModel)
        }
        composable(ROUTE_CONTRIBUTIONS) {
            ContributionsScreen(chamaViewModel)
        }
        composable(ROUTE_ANALYTICS) {
            AnalyticsScreen(authViewModel, chamaViewModel)
        }
    }
}
