
package com.example.a211116_drnorizal_project2.data

data class Assignment(
    val id: Int,
    val title: String,
    val subject: String,
    val dueDate: String,
    val description: String,
    val isCompleted: Boolean = false
)
