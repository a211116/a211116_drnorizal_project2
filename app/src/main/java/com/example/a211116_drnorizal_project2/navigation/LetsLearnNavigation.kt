
package com.example.a211116_drnorizal_project2.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a211116_drnorizal_project2.screens.*
import com.example.a211116_drnorizal_project2.viewmodel.LetsLearnViewModel

@Composable
fun LetsLearnNavigation(
    viewModel: LetsLearnViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {

        // Screen 1: Home Dashboard
        composable(Screen.Home.route) {
            HomeScreen(
                totalAssignments = viewModel.totalAssignments,
                completedAssignments = viewModel.completedAssignments,
                pendingAssignments = viewModel.pendingAssignments,
                completionPercentage = viewModel.completionPercentage,

                onAddAssignmentClick = {
                    navController.navigate(Screen.AddAssignment.route)
                },

                onStudyPlannerClick = {
                    navController.navigate(Screen.StudyPlanner.route)
                },

                onProgressClick = {
                    navController.navigate(Screen.Progress.route)
                },

                onLearningResourcesClick = {
                    navController.navigate(Screen.LearningResources.route)
                },

                onScanMaterialsClick = {
                    navController.navigate(Screen.ScanMaterials.route)
                },

                onFirebaseSyncClick = {
                    viewModel.syncAssignmentsFromFirebase()
                },

                syncStatus = viewModel.syncStatus.value
            )
        }

        // Screen 2: Add Assignment
        composable(Screen.AddAssignment.route) {
            AddAssignmentScreen(
                onSave = { title, subject, dueDate, description ->
                    viewModel.addAssignment(
                        title = title,
                        subject = subject,
                        dueDate = dueDate,
                        description = description
                    )
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Screen 3: Assignment Details
        composable(
            route = "${Screen.AssignmentDetail.route}/{assignmentId}",
            arguments = listOf(
                navArgument("assignmentId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val assignmentId = backStackEntry.arguments
                ?.getInt("assignmentId") ?: -1

            AssignmentDetailScreen(
                assignment = viewModel.getAssignmentById(assignmentId),
                onComplete = {
                    viewModel.completeAssignment(assignmentId)
                },
                onDelete = {
                    viewModel.deleteAssignment(assignmentId)
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Screen 4: Study Planner
        composable(Screen.StudyPlanner.route) {
            StudyPlannerScreen(
                assignments = viewModel.assignments.value,
                onAssignmentClick = { assignmentId ->
                    navController.navigate(
                        "${Screen.AssignmentDetail.route}/$assignmentId"
                    )
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Screen 5: Progress Summary
        composable(Screen.Progress.route) {
            ProgressScreen(
                totalAssignments = viewModel.totalAssignments,
                completedAssignments = viewModel.completedAssignments,
                pendingAssignments = viewModel.pendingAssignments,
                completionPercentage = viewModel.completionPercentage,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Screen 6: Learning Resources
        composable(Screen.LearningResources.route) {
            LearningResourcesScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Screen 7: Scan Materials
        composable(Screen.ScanMaterials.route) {
            ScanMaterialsScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
