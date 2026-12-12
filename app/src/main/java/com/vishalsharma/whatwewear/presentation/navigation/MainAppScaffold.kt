package com.vishalsharma.whatwewear.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.vishalsharma.whatwewear.presentation.components.OfflineBanner
import com.vishalsharma.whatwewear.presentation.navigation.components.BottomNavigationBar
import com.vishalsharma.whatwewear.ui.theme.AppColors

@Composable
fun MainAppScaffold(
    navController: NavHostController,
    onAddClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = AppColors.Background,
        // Each screen adds the status-bar space itself, once. Not here too.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            BottomNavigationBar(
                currentRoute = currentRoute,
                onItemClick = { route ->
                    if (currentRoute != route) {
                        if (route == NavRoutes.Home) {
                            val reachedHome = navController.popBackStack(
                                route = NavRoutes.Home,
                                inclusive = false
                            )
                            if (!reachedHome) {
                                navController.navigate(NavRoutes.Home) { launchSingleTop = true }
                            }
                        } else {
                            navController.navigate(route) {
                                launchSingleTop = true
                                popUpTo(NavRoutes.Home) { inclusive = false }
                            }
                        }
                    }
                },
                onAddClick = onAddClick
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            OfflineBanner()
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
        }
    }
}