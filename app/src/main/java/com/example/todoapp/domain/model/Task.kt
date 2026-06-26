package com.example.todoapp.domain.model

/**
 * 任务领域模型
 * 表示一个待办事项的核心业务实体
 */
data class Task(
    val id: Long = 0,
    val title: String,
    val description: String? = null,
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.NORMAL,
    val dueDate: Long? = null,          // 截止日期（时间戳，毫秒）
    val reminderTime: Long? = null,     // 提醒时间（时间戳，毫秒）
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * 检查任务是否已过期
     */
    fun isOverdue(): Boolean {
        return dueDate != null && dueDate < System.currentTimeMillis() && !isCompleted
    }

    /**
     * 检查任务是否在今天到期
     */
    fun isDueToday(): Boolean {
        if (dueDate == null) return false
        val today = java.util.Calendar.getInstance()
        val dueDateCal = java.util.Calendar.getInstance()
        dueDateCal.timeInMillis = dueDate

        return today.get(java.util.Calendar.YEAR) == dueDateCal.get(java.util.Calendar.YEAR) &&
               today.get(java.util.Calendar.DAY_OF_YEAR) == dueDateCal.get(java.util.Calendar.DAY_OF_YEAR)
    }

    /**
     * 切换完成状态
     */
    fun toggleCompletion(): Task {
        return copy(
            isCompleted = !isCompleted,
            updatedAt = System.currentTimeMillis()
        )
    }
}
