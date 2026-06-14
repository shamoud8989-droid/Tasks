package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY lastExecution ASC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Int): Task?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: TaskLog)

    @Query("SELECT * FROM task_logs ORDER BY createdAt DESC")
    fun getAllLogs(): Flow<List<TaskLog>>

    @Query("SELECT * FROM task_logs WHERE createdAt >= :startTimestamp ORDER BY createdAt DESC")
    fun getLogsSince(startTimestamp: Long): Flow<List<TaskLog>>
}
