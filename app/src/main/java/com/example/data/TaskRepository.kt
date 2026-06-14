package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
    val allLogs: Flow<List<TaskLog>> = taskDao.getAllLogs()

    fun getLogsSince(startTimestamp: Long): Flow<List<TaskLog>> = taskDao.getLogsSince(startTimestamp)

    suspend fun insertTask(task: Task) {
        taskDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTaskById(id: Int) {
        taskDao.deleteTaskById(id)
    }

    suspend fun executeTask(task: Task) {
        val now = System.currentTimeMillis()
        // 1. Log the execution
        val log = TaskLog(
            taskId = task.id,
            taskName = task.name,
            duration = task.duration,
            createdAt = now
        )
        taskDao.insertLog(log)

        // 2. Update the task
        val updatedTask = task.copy(lastExecution = now)
        taskDao.updateTask(updatedTask)
    }
}
