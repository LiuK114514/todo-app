package com.example.todoapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.todoapp.domain.model.Priority

/**
 * Room 数据库任务实体
 * 对应数据库表 "tasks"
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String? = null,
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.NORMAL,
    val dueDate: Long? = null,
    val reminderTime: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
