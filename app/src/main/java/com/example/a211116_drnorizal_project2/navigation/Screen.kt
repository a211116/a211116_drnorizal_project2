
package com.example.a211116_drnorizal_project2.navigation

sealed class Screen(val route: String) {

    object Home : Screen("home")

    object AddAssignment : Screen("add_assignment")

    object AssignmentDetail : Screen("assignment_detail")

    object StudyPlanner : Screen("study_planner")

    object Progress : Screen("progress")

    object LearningResources : Screen("learning_resources")

    object ScanMaterials : Screen("scan_materials")
}
