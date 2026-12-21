
package com.example.a211116_drnorizal_project2.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    totalAssignments: Int,
    completedAssignments: Int,
    pendingAssignments: Int,
    completionPercentage: Int,
    onAddAssignmentClick: () -> Unit,
    onStudyPlannerClick: () -> Unit,
    onProgressClick: () -> Unit,
    onScanMaterialsClick: () -> Unit,
    onLearningResourcesClick: () -> Unit,
    onFirebaseSyncClick: () -> Unit,
    syncStatus: String
) {

    var isExpanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Let's Learn",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your personal academic organiser",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Matric No: A211116",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "My Academic Overview",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Expandable Total Assignments Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    isExpanded = !isExpanded
                }
                .animateContentSize(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Total Assignments",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = totalAssignments.toString(),
                    style = MaterialTheme.typography.headlineLarge
                )

                if (isExpanded) {

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Completed: $completedAssignments")
                    Text("Pending: $pendingAssignments")
                    Text("Completion: $completionPercentage%")

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Tap again to collapse",
                        style = MaterialTheme.typography.bodySmall
                    )

                } else {

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Tap to view more details",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Add Assignment Button
        Button(
            onClick = onAddAssignmentClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Assignment")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Study Planner Button
        Button(
            onClick = onStudyPlannerClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Study Planner")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Progress Summary Button
        Button(
            onClick = onProgressClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Progress Summary")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Scan Materials Button
        Button(
            onClick = onScanMaterialsClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Scan Materials")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Learning Resources Button
        Button(
            onClick = onLearningResourcesClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Learning Resources")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Firebase Sync Button
        Button(
            onClick = onFirebaseSyncClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sync with Firebase")
        }

        // Firebase Sync Status
        if (syncStatus.isNotEmpty()) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = syncStatus,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
