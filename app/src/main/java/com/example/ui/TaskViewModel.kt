package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Task
import com.example.data.TaskLog
import com.example.data.TaskRepository
import java.util.Calendar
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TaskStatItem(
    val taskId: Int,
    val taskName: String,
    val executionCount: Int,
    val totalMinutes: Int
)

data class StatsSummary(
    val totalExecutions: Int,
    val totalMinutesSpent: Int,
    val groupedStats: List<TaskStatItem>
)

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    val allTasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allTimeStats: StateFlow<StatsSummary> = combine(repository.allTasks, repository.allLogs) { tasks, logs ->
        calculateStatsSummary(tasks, logs)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsSummary(0, 0, emptyList())
    )

    val todayStats: StateFlow<StatsSummary> = combine(repository.allTasks, repository.allLogs) { tasks, logs ->
        val startOfToday = getStartOfTodayTimestamp()
        val todayLogs = logs.filter { it.createdAt >= startOfToday }
        calculateStatsSummary(tasks, todayLogs)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsSummary(0, 0, emptyList())
    )

    fun insertTask(name: String, duration: Int) {
        viewModelScope.launch {
            // initial configuration matches Flutter:
            // "lastExecution" is set to 0 milliseconds (representing never executed)
            val task = Task(name = name, duration = duration, lastExecution = 0L)
            repository.insertTask(task)
        }
    }

    fun updateTask(id: Int, name: String, duration: Int, lastExecution: Long) {
        viewModelScope.launch {
            val task = Task(id = id, name = name, duration = duration, lastExecution = lastExecution)
            repository.updateTask(task)
        }
    }

    fun executeTask(task: Task) {
        viewModelScope.launch {
            repository.executeTask(task)
        }
    }

    fun deleteTaskById(id: Int) {
        viewModelScope.launch {
            repository.deleteTaskById(id)
        }
    }

    private fun calculateStatsSummary(tasks: List<Task>, logs: List<TaskLog>): StatsSummary {
        val tasksMap = tasks.associateBy { it.id }
        var totalMinutes = 0
        val grouped = mutableMapOf<Int, TaskStatItem>()

        for (log in logs) {
            val currentTask = tasksMap[log.taskId]
            // use current task duration if available, fallback to snapshot duration
            val duration = currentTask?.duration ?: log.duration
            val taskId = log.taskId
            val taskName = log.taskName // snapshotted name

            totalMinutes += duration

            val existing = grouped[taskId]
            if (existing == null) {
                grouped[taskId] = TaskStatItem(
                    taskId = taskId,
                    taskName = taskName,
                    executionCount = 1,
                    totalMinutes = duration
                )
            } else {
                grouped[taskId] = existing.copy(
                    executionCount = existing.executionCount + 1,
                    totalMinutes = existing.totalMinutes + duration
                )
            }
        }

        return StatsSummary(
            totalExecutions = logs.size,
            totalMinutesSpent = totalMinutes,
            groupedStats = grouped.values.toList()
        )
    }

    private fun getStartOfTodayTimestamp(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    companion object {
        fun provideFactory(repository: TaskRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TaskViewModel(repository) as T
            }
        }
    }
}
