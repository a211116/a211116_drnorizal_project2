
package com.example.a211116_drnorizal_project2.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a211116_drnorizal_project2.data.AppDatabase
import com.example.a211116_drnorizal_project2.data.Assignment
import com.example.a211116_drnorizal_project2.data.AssignmentEntity
import com.example.a211116_drnorizal_project2.repository.FirebaseRepository
import kotlinx.coroutines.launch

class LetsLearnViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val assignmentDao =
        AppDatabase.getDatabase(application).assignmentDao()

    private val firebaseRepository = FirebaseRepository()

    var assignments = mutableStateOf<List<Assignment>>(
        emptyList()
    )
        private set

    var syncStatus = mutableStateOf("")
        private set

    init {
        viewModelScope.launch {
            assignmentDao.getAllAssignments().collect { entities ->

                assignments.value = entities.map { entity ->
                    Assignment(
                        id = entity.id,
                        title = entity.title,
                        subject = entity.subject,
                        dueDate = entity.dueDate,
                        description = entity.description,
                        isCompleted = entity.isCompleted
                    )
                }
            }
        }
    }

    // ASSIGNMENT STATISTICS

    val totalAssignments: Int
        get() = assignments.value.size

    val completedAssignments: Int
        get() = assignments.value.count { it.isCompleted }

    val pendingAssignments: Int
        get() = assignments.value.count { !it.isCompleted }

    val completionPercentage: Int
        get() = if (totalAssignments == 0) {
            0
        } else {
            (completedAssignments * 100) / totalAssignments
        }

    // ADD ASSIGNMENT

    fun addAssignment(
        title: String,
        subject: String,
        dueDate: String,
        description: String
    ) {
        viewModelScope.launch {

            val newEntity = AssignmentEntity(
                title = title,
                subject = subject,
                dueDate = dueDate,
                description = description
            )

            val generatedId =
                assignmentDao.insertAssignment(newEntity)

            val assignment = Assignment(
                id = generatedId.toInt(),
                title = title,
                subject = subject,
                dueDate = dueDate,
                description = description,
                isCompleted = false
            )

            try {
                firebaseRepository.addAssignment(assignment)

                Log.d(
                    "FirebaseSync",
                    "Assignment uploaded successfully"
                )

            } catch (e: Exception) {
                Log.e(
                    "FirebaseSync",
                    "Failed to upload assignment",
                    e
                )
            }
        }
    }

    // GET ASSIGNMENT BY ID

    fun getAssignmentById(id: Int): Assignment? {
        return assignments.value.find { it.id == id }
    }

    // COMPLETE ASSIGNMENT

    fun completeAssignment(id: Int) {
        viewModelScope.launch {

            val entity = assignmentDao.getAssignmentById(id)

            if (entity != null) {

                val updatedEntity =
                    entity.copy(isCompleted = true)

                assignmentDao.updateAssignment(updatedEntity)

                val assignment = Assignment(
                    id = updatedEntity.id,
                    title = updatedEntity.title,
                    subject = updatedEntity.subject,
                    dueDate = updatedEntity.dueDate,
                    description = updatedEntity.description,
                    isCompleted = updatedEntity.isCompleted
                )

                try {
                    firebaseRepository.updateAssignment(assignment)

                    Log.d(
                        "FirebaseSync",
                        "Assignment updated successfully"
                    )

                } catch (e: Exception) {
                    Log.e(
                        "FirebaseSync",
                        "Failed to update assignment",
                        e
                    )
                }
            }
        }
    }

    // DELETE ASSIGNMENT

    fun deleteAssignment(id: Int) {
        viewModelScope.launch {

            val entity = assignmentDao.getAssignmentById(id)

            if (entity != null) {

                assignmentDao.deleteAssignment(entity)

                try {
                    firebaseRepository.deleteAssignment(id)

                    Log.d(
                        "FirebaseSync",
                        "Assignment deleted successfully"
                    )

                } catch (e: Exception) {
                    Log.e(
                        "FirebaseSync",
                        "Failed to delete assignment",
                        e
                    )
                }
            }
        }
    }

    // SYNC ASSIGNMENTS FROM FIREBASE

    fun syncAssignmentsFromFirebase() {

        viewModelScope.launch {

            syncStatus.value = "Syncing with Firebase..."

            try {

                // TEST DIRECT DOCUMENT ACCESS FIRST
                firebaseRepository.testFirebaseDocument()

                // GET ALL FIREBASE ASSIGNMENTS
                val cloudAssignments =
                    firebaseRepository.getAssignments()

                // SAVE FIREBASE DATA INTO ROOM
                cloudAssignments.forEach { assignment ->

                    val existing =
                        assignmentDao.getAssignmentById(assignment.id)

                    val entity = AssignmentEntity(
                        id = assignment.id,
                        title = assignment.title,
                        subject = assignment.subject,
                        dueDate = assignment.dueDate,
                        description = assignment.description,
                        isCompleted = assignment.isCompleted
                    )

                    if (existing == null) {
                        assignmentDao.insertAssignment(entity)
                    } else {
                        assignmentDao.updateAssignment(entity)
                    }
                }

                syncStatus.value =
                    "Sync successful! ${cloudAssignments.size} assignments retrieved."

                Log.d(
                    "FirebaseSync",
                    "Successfully retrieved ${cloudAssignments.size} assignments"
                )

            } catch (e: Exception) {

                syncStatus.value =
                    "Sync failed: ${e.message ?: "Unknown error"}"

                Log.e(
                    "FirebaseSync",
                    "Failed to download Firebase data",
                    e
                )
            }
        }
    }
}
