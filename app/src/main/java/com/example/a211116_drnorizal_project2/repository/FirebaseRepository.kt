
package com.example.a211116_drnorizal_project2.repository

import android.util.Log
import com.example.a211116_drnorizal_project2.data.Assignment
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val assignmentsCollection =
        firestore.collection("assignments")

    // ADD ASSIGNMENT TO FIREBASE
    suspend fun addAssignment(assignment: Assignment) {
        assignmentsCollection
            .document(assignment.id.toString())
            .set(assignment)
            .await()

        Log.d(
            "FirebaseSync",
            "Assignment uploaded: ${assignment.title}"
        )
    }

    // TEST DIRECT DOCUMENT ACCESS
    suspend fun testFirebaseDocument() {
        try {
            Log.d(
                "FirebaseSync",
                "Testing direct document access..."
            )

            val document = assignmentsCollection
                .document("1")
                .get(Source.SERVER)
                .await()

            Log.d(
                "FirebaseSync",
                "Direct document exists: ${document.exists()}"
            )

            Log.d(
                "FirebaseSync",
                "Direct document data: ${document.data}"
            )

        } catch (e: Exception) {
            Log.e(
                "FirebaseSync",
                "Direct document test failed",
                e
            )
        }
    }

    // GET ASSIGNMENTS FROM FIREBASE
    suspend fun getAssignments(): List<Assignment> {

        Log.d(
            "FirebaseSync",
            "Connected project: ${
                FirebaseApp.getInstance().options.projectId
            }"
        )

        Log.d(
            "FirebaseSync",
            "Collection: ${assignmentsCollection.path}"
        )

        val snapshot = assignmentsCollection
            .get(Source.SERVER)
            .await()

        Log.d(
            "FirebaseSync",
            "Documents found: ${snapshot.size()}"
        )

        Log.d(
            "FirebaseSync",
            "Document IDs: ${
                snapshot.documents.map { it.id }
            }"
        )

        return snapshot.documents.mapNotNull { document ->

            try {
                val id = document.getLong("id")?.toInt()
                    ?: document.id.toIntOrNull()
                    ?: return@mapNotNull null

                val title = document.getString("title")
                    ?: return@mapNotNull null

                val subject =
                    document.getString("subject") ?: ""

                val dueDate =
                    document.getString("dueDate") ?: ""

                val description =
                    document.getString("description") ?: ""

                val isCompleted =
                    document.getBoolean("isCompleted") ?: false

                val assignment = Assignment(
                    id = id,
                    title = title,
                    subject = subject,
                    dueDate = dueDate,
                    description = description,
                    isCompleted = isCompleted
                )

                Log.d(
                    "FirebaseSync",
                    "Assignment retrieved: ${assignment.title}"
                )

                assignment

            } catch (e: Exception) {
                Log.e(
                    "FirebaseSync",
                    "Error reading document ${document.id}",
                    e
                )

                null
            }
        }
    }

    // UPDATE ASSIGNMENT IN FIREBASE
    suspend fun updateAssignment(assignment: Assignment) {
        assignmentsCollection
            .document(assignment.id.toString())
            .set(assignment)
            .await()

        Log.d(
            "FirebaseSync",
            "Assignment updated: ${assignment.title}"
        )
    }

    // DELETE ASSIGNMENT FROM FIREBASE
    suspend fun deleteAssignment(id: Int) {
        assignmentsCollection
            .document(id.toString())
            .delete()
            .await()

        Log.d(
            "FirebaseSync",
            "Assignment deleted: $id"
        )
    }
}
