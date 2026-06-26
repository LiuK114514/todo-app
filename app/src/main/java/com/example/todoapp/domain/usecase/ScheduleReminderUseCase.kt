package com.example.todoapp.domain.usecase

import com.example.todoapp.data.reminder.ReminderScheduler
import com.example.todoapp.domain.model.Task
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleReminderUseCase @Inject constructor(
    private val reminderScheduler: ReminderScheduler
) {
    operator fun invoke(task: Task) {
        if (task.reminderTime != null && task.reminderTime > System.currentTimeMillis()) {
            reminderScheduler.scheduleReminder(
                taskId = task.id,
                reminderTime = task.reminderTime,
                title = task.title
            )
        }
    }

    fun cancel(taskId: Long) {
        reminderScheduler.cancelReminder(taskId)
    }
}
