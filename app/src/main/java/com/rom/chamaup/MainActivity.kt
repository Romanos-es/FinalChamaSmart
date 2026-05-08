package com.rom.chamaup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.rom.chamaup.data.local.ChamaDatabase
import com.rom.chamaup.data.repository.ChamaRepository
import com.rom.chamaup.ui.navigation.*
import com.rom.chamaup.ui.theme.ChamaUpTheme
import com.rom.chamaup.viewmodel.AuthViewModel
import com.rom.chamaup.viewmodel.AuthViewModelFactory
import com.rom.chamaup.viewmodel.ChamaViewModel
import com.rom.chamaup.viewmodel.ChamaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = ChamaDatabase.getDatabase(this)
        val repository = ChamaRepository(
            database.userDao(),
            database.memberDao(),
            database.contributionDao(),
            database.loanDao(),
            database.chamaDao()
        )

        enableEdgeToEdge()

        setContent {
            ChamaUpTheme {
                ChamaApp(repository)
            }
        }
    }
}

@Composable
fun ChamaApp(repository: ChamaRepository) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(repository))
    val chamaViewModel: ChamaViewModel = viewModel(factory = ChamaViewModelFactory(repository))

    MainScaffold(navController) {
        AppNavHost(
            authViewModel = authViewModel,
            chamaViewModel = chamaViewModel,
            navController = navController
        )
    }
}

@Composable
fun MainScaffold(
    navController: NavHostController,
    content: @Composable () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    val hideBottomBarRoutes = listOf(
        ROUTE_SPLASH,
        ROUTE_LOGIN,
        ROUTE_REGISTER,
        ROUTE_SELECT_CHAMA,
        ROUTE_REGISTER_CHAMA
    )

    Scaffold(
        bottomBar = {
            if (currentRoute !in hideBottomBarRoutes && currentRoute != null) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            content()
        }
    }
}

@Composable
fun BottomNavigationBar(
    navController: NavHostController
) {
    val items = listOf(
        NavigationItem(
            ROUTE_DASHBOARD,
            Icons.Outlined.Home,
            Icons.Filled.Home,
            "Home"
        ),
        NavigationItem(
            ROUTE_MEMBERS,
            Icons.Outlined.Groups,
            Icons.Filled.Groups,
            "Members"
        ),
        NavigationItem(
            ROUTE_CONTRIBUTIONS,
            Icons.Outlined.Payments,
            Icons.Filled.Payments,
            "Pay"
        ),
        NavigationItem(
            ROUTE_ANALYTICS,
            Icons.Outlined.Analytics,
            Icons.Filled.Analytics,
            "Admin"
        )
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        items.forEach { item ->
            val selected = currentDestination?.hierarchy?.any {
                it.route == item.route
            } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}

data class NavigationItem(
    val route: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
    val label: String
)
