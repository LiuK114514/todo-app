package com.example.todoapp.domain.model

/**
 * 任务筛选条件
 * 使用密封类确保类型安全的状态管理
 */
sealed class TaskFilter {
    /**
     * 显示所有任务
     */
    object All : TaskFilter()

    /**
     * 显示今日到期任务
     */
    object Today : TaskFilter()

    /**
     * 显示已完成任务
     */
    object Completed : TaskFilter()

    /**
     * 显示即将到期任务（未来7天）
     */
    object Upcoming : TaskFilter()
}

/**
 * 应用筛选条件到任务列表
 */
fun applyFilter(tasks: List<Task>, filter: TaskFilter): List<Task> {
    return when (filter) {
        is TaskFilter.All -> tasks
        is TaskFilter.Today -> tasks.filter { it.isDueToday() }
        is TaskFilter.Completed -> tasks.filter { it.isCompleted }
        is TaskFilter.Upcoming -> {
            val now = System.currentTimeMillis()
            val sevenDaysLater = now + 7 * 24 * 60 * 60 * 1000L
            tasks.filter { task ->
                task.dueDate != null &&
                task.dueDate in now..sevenDaysLater &&
                !task.isCompleted
            }
        }
    }
}
