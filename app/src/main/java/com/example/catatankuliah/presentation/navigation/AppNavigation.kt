
package com.example.catatankuliah.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.catatankuliah.presentation.catatan.CatatanScreen
import com.example.catatankuliah.presentation.dashboard.DashboardScreen
import com.example.catatankuliah.presentation.kategori.KategoriScreen
import com.example.catatankuliah.presentation.settings.SettingsScreen
import com.example.catatankuliah.ui.theme.ThemeMode

private object AppRoute {
    const val DASHBOARD = "dashboard"
    const val CATATAN = "catatan"
    const val KATEGORI = "kategori"
    const val PENGATURAN = "pengaturan"
}

private data class BottomNavigationItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

@Composable
fun AppNavigation(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBackupClick: () -> Unit,
    onRestoreClick: () -> Unit,
    restoreCount: Int,
    onConfirmRestore: () -> Unit,
    onCancelRestore: () -> Unit
) {

    val navController = rememberNavController()

    val items = listOf(
        BottomNavigationItem(
            route = AppRoute.DASHBOARD,
            title = "Beranda",
            icon = Icons.Default.Home
        ),
        BottomNavigationItem(
            route = AppRoute.CATATAN,
            title = "Catatan",
            icon = Icons.AutoMirrored.Filled.MenuBook
        ),
        BottomNavigationItem(
            route = AppRoute.KATEGORI,
            title = "Kategori",
            icon = Icons.Default.Category
        ),
        BottomNavigationItem(
            route = AppRoute.PENGATURAN,
            title = "Pengaturan",
            icon = Icons.Default.Settings
        )
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {

            NavigationBar {

                items.forEach { item ->

                    val selected = currentDestination
                        ?.hierarchy
                        ?.any { destination ->
                            destination.route == item.route
                        } == true

                    NavigationBarItem(
                        selected = selected,

                        onClick = {

                            navController.navigate(item.route) {

                                popUpTo(
                                    navController.graph.findStartDestination().id
                                ) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        },

                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )
                        },

                        label = {
                            Text(item.title)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = AppRoute.DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {

            // HALAMAN BERANDA
            composable(AppRoute.DASHBOARD) {

                DashboardScreen(
                    onNavigateToCatatan = {
                        navController.navigate(AppRoute.CATATAN) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // HALAMAN CATATAN
            composable(AppRoute.CATATAN) {
                CatatanScreen()
            }

            // HALAMAN KATEGORI
            composable(AppRoute.KATEGORI) {
                KategoriScreen()
            }

            // HALAMAN PENGATURAN
            composable(AppRoute.PENGATURAN) {
                SettingsScreen(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    onBackupClick = onBackupClick,
                    onRestoreClick = onRestoreClick,
                    restoreCount = restoreCount,
                    onConfirmRestore = onConfirmRestore,
                    onCancelRestore = onCancelRestore
                )
            }
        }
    }
}

@Composable
private fun KategoriPlaceholderScreen() {

    PlaceholderScreen(
        title = "Kategori",
        description = "Halaman pengelolaan kategori akan dikembangkan pada tahap berikutnya."
    )
}

@Composable
private fun PengaturanPlaceholderScreen() {

    PlaceholderScreen(
        title = "Pengaturan",
        description = "Halaman pengaturan aplikasi akan dikembangkan pada tahap berikutnya."
    )
}

@Composable
private fun PlaceholderScreen(
    title: String,
    description: String
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
