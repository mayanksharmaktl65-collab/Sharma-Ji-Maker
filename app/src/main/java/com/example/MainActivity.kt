package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.ContactPage
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ContactPage
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AppLanguage
import com.example.ui.components.StudioTopAppBar
import com.example.ui.screens.BiodataBuilderScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResumeBuilderScreen
import com.example.ui.theme.SharmaJiMakerTheme
import com.example.ui.viewmodel.MakerViewModel

sealed class AppDestination(
    val route: String,
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    data object Home : AppDestination("home", "Home", "होम", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home")
    data object Resume : AppDestination("resume", "Resume", "रिज्यूम", Icons.Rounded.Description, Icons.Outlined.Description, "nav_resume")
    data object Biodata : AppDestination("biodata", "Bio Data", "बायोडाटा", Icons.Rounded.Badge, Icons.Outlined.Badge, "nav_biodata")
    data object Contact : AppDestination("contact", "Contact", "संपर्क", Icons.Rounded.ContactPage, Icons.Outlined.ContactPage, "nav_contact")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SharmaJiMakerApp()
        }
    }
}

@Composable
fun SharmaJiMakerApp(viewModel: MakerViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val destinations = remember {
        listOf(AppDestination.Home, AppDestination.Resume, AppDestination.Biodata, AppDestination.Contact)
    }

    LaunchedEffect(uiState.userMessage) {
        val msg = uiState.userMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    SharmaJiMakerTheme(darkTheme = uiState.isDarkMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    StudioTopAppBar(
                        isDarkMode = uiState.isDarkMode,
                        appLanguage = uiState.appLanguage,
                        onToggleTheme = { viewModel.toggleDarkMode() },
                        onToggleLanguage = { viewModel.toggleAppLanguage() }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        androidx.compose.foundation.layout.Column {
                            com.example.ui.components.RainbowAccentBar(height = 3.dp)
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                destinations.forEach { dest ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                    val label = if (uiState.appLanguage == AppLanguage.HINDI) dest.labelHi else dest.labelEn
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                val label = if (uiState.appLanguage == AppLanguage.HINDI) dest.labelHi else dest.labelEn
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = AppDestination.Home.route,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        composable(AppDestination.Home.route) {
                            HomeScreen(
                                appLanguage = uiState.appLanguage,
                                onNavigateToResume = { navigateTo(AppDestination.Resume.route) },
                                onNavigateToBiodata = { navigateTo(AppDestination.Biodata.route) }
                            )
                        }
                        composable(AppDestination.Resume.route) {
                            ResumeBuilderScreen(
                                resume = uiState.resumeData,
                                canUndo = uiState.canUndoResume,
                                canRedo = uiState.canRedoResume,
                                isExporting = uiState.isExportingPdf,
                                lastPdfResult = uiState.lastPdfResult,
                                viewModel = viewModel
                            )
                        }
                        composable(AppDestination.Biodata.route) {
                            BiodataBuilderScreen(
                                biodata = uiState.biodataData,
                                canUndo = uiState.canUndoBiodata,
                                canRedo = uiState.canRedoBiodata,
                                isExporting = uiState.isExportingPdf,
                                lastPdfResult = uiState.lastPdfResult,
                                viewModel = viewModel
                            )
                        }
                        composable(AppDestination.Contact.route) {
                            ContactScreen(appLanguage = uiState.appLanguage)
                        }
                    }
                }
            }
        }
    }
}
