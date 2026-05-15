package com.keshava.gramasuvidha.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object RoleSelection : Screen("role_selection")
    object Login : Screen("login/{role}") {
        fun createRoute(role: String) = "login/$role"
    }
    object Dashboard : Screen("dashboard")
    object ProjectDetail : Screen("project_detail/{projectId}") {
        fun createRoute(projectId: String) = "project_detail/$projectId"
    }
    object ReportIssue : Screen("report_issue/{projectId}") {
        fun createRoute(projectId: String) = "report_issue/$projectId"
    }
    object Settings : Screen("settings")
    object AdminDashboard : Screen("admin_dashboard")
    object AdminProjectDetail : Screen("admin_project_detail/{projectId}") {
        fun createRoute(projectId: String) = "admin_project_detail/$projectId"
    }
    object AdminComplaints : Screen("admin_complaints")
    object AddProject : Screen("add_project")
    object SavedProjects : Screen("saved_projects")
    object Notifications : Screen("notifications")
    object VillageGeoTrack : Screen("village_geotrack")
    object SignUp : Screen("signup/{role}") {
        fun createRoute(role: String) = "signup/$role"
    }
}
