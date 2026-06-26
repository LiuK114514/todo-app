package com.example.todoapp.data.local.mappers

import com.example.todoapp.data.local.TaskEntity
import com.example.todoapp.domain.model.Task

/**
 * 将 Room 实体转换为领域模型
 */
fun TaskEntity.toDomain(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        priority = priority,
        dueDate = dueDate,
        reminderTime = reminderTime,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

/**
 * 将领域模型转换为 Room 实体
 */
fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        priority = priority,
        dueDate = dueDate,
        reminderTime = reminderTime,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

/**
 * 批量转换实体列表为领域模型列表
 */
fun List<TaskEntity>.toDomainList(): List<Task> {
    return map { it.toDomain() }
}
