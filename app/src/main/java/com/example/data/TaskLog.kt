package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_logs")
data class TaskLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskId: Int,
    val taskName: String, // snapshotted task name
    val duration: Int, // snapshotted task duration
    val createdAt: Long // execution timestamp
)
