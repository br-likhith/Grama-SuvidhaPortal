package com.keshava.gramasuvidha.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.keshava.gramasuvidha.presentation.screens.splash.SplashScreen
import com.keshava.gramasuvidha.presentation.screens.splash.RoleSelectionScreen
import com.keshava.gramasuvidha.presentation.screens.auth.LoginScreen
import com.keshava.gramasuvidha.presentation.screens.auth.SignUpScreen
import com.keshava.gramasuvidha.presentation.screens.dashboard.CitizenDashboardScreen
import com.keshava.gramasuvidha.presentation.screens.details.ProjectDetailScreen
import com.keshava.gramasuvidha.presentation.screens.report.ReportIssueScreen
import com.keshava.gramasuvidha.presentation.screens.settings.SettingsScreen
import com.keshava.gramasuvidha.presentation.screens.admin.AdminDashboardScreen
import com.keshava.gramasuvidha.presentation.screens.admin.AdminProjectDetailScreen
import com.keshava.gramasuvidha.presentation.screens.admin.AdminComplaintsScreen
import com.keshava.gramasuvidha.presentation.screens.admin.AddProjectScreen
import com.keshava.gramasuvidha.presentation.screens.dashboard.SavedProjectsScreen
import com.keshava.gramasuvidha.presentation.screens.dashboard.VillageGeoTrackScreen
import com.keshava.gramasuvidha.presentation.screens.settings.NotificationScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(onNavigateToRoleSelection = {
                navController.navigate(Screen.RoleSelection.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(onRoleSelected = { role ->
                navController.navigate(Screen.Login.createRoute(role))
            })
        }
        composable(
            route = Screen.Login.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "CITIZEN"
            LoginScreen(
                role = role,
                onAuthSuccess = {
                    val dest = if (role == "VENDOR") Screen.AdminDashboard.route else Screen.Dashboard.route
                    navController.navigate(dest) {
                        popUpTo(Screen.RoleSelection.route) { inclusive = true }
                    }
                },
                onSignUpClick = {
                    navController.navigate(Screen.SignUp.createRoute(role))
                }
            )
        }
        composable(
            route = Screen.SignUp.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "CITIZEN"
            SignUpScreen(
                role = role,
                onSignUpSuccess = {
                    val dest = if (role == "VENDOR") Screen.AdminDashboard.route else Screen.Dashboard.route
                    navController.navigate(dest) {
                        popUpTo(Screen.RoleSelection.route) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Dashboard.route) {
            CitizenDashboardScreen(
                onNavigateToDetail = { projectId ->
                    navController.navigate(Screen.ProjectDetail.createRoute(projectId))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToReportIssue = {
                    // Navigate to Report Issue with a generic project ID or empty to denote general issue
                    navController.navigate(Screen.ReportIssue.createRoute("general"))
                },
                onNavigateToSaved = {
                    navController.navigate(Screen.SavedProjects.route)
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToGeoTrack = {
                    navController.navigate(Screen.VillageGeoTrack.route)
                }
            )
        }
        composable(
            route = Screen.ProjectDetail.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            ProjectDetailScreen(
                projectId = projectId,
                onBackClick = { navController.popBackStack() },
                onReportIssueClick = {
                    navController.navigate(Screen.ReportIssue.createRoute(projectId))
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                }
            )
        }
        composable(
            route = Screen.ReportIssue.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            ReportIssueScreen(
                projectId = projectId,
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                onNavigateToDetail = { projectId ->
                    navController.navigate(Screen.AdminProjectDetail.createRoute(projectId))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToComplaints = {
                    navController.navigate(Screen.AdminComplaints.route)
                },
                onNavigateToAddProject = {
                    navController.navigate(Screen.AddProject.route)
                },
                onNavigateToGeoTrack = {
                    navController.navigate(Screen.VillageGeoTrack.route)
                }
            )
        }
        composable(
            route = Screen.AdminProjectDetail.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            AdminProjectDetailScreen(
                projectId = projectId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.AdminComplaints.route) {
            AdminComplaintsScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.AddProject.route) {
            AddProjectScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = { navController.popBackStack() }
            )
        }
        composable(Screen.SavedProjects.route) {
            SavedProjectsScreen(
                onBackClick = { navController.popBackStack() },
                onNavigateToDetail = { projectId ->
                    navController.navigate(Screen.ProjectDetail.createRoute(projectId))
                }
            )
        }
        composable(Screen.Notifications.route) {
            NotificationScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.VillageGeoTrack.route) {
            VillageGeoTrackScreen(
                onBackClick = { navController.popBackStack() },
                onProjectClick = { projectId ->
                    navController.navigate(Screen.ProjectDetail.createRoute(projectId))
                }
            )
        }
    }
}
