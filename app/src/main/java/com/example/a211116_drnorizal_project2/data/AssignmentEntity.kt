
package com.example.a211116_drnorizal_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val subject: String,
    val dueDate: String,
    val description: String,
    val isCompleted: Boolean = false
)
