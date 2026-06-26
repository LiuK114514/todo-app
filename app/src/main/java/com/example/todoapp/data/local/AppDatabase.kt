package com.example.todoapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Room 数据库实例
 * 包含任务表和类型转换器
 */
@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(PriorityConverter::class)
abstract class AppDatabase : RoomDatabase() {

    /**
     * 获取任务 DAO
     */
    abstract fun taskDao(): TaskDao
}

/**
 * Room 类型转换器
 * 用于将枚举类型转换为数据库基本类型
 */
class PriorityConverter {

    @androidx.room.TypeConverter
    fun fromPriority(priority: com.example.todoapp.domain.model.Priority): String {
        return priority.name
    }

    @androidx.room.TypeConverter
    fun toPriority(value: String): com.example.todoapp.domain.model.Priority {
        return try {
            com.example.todoapp.domain.model.Priority.valueOf(value)
        } catch (e: IllegalArgumentException) {
            com.example.todoapp.domain.model.Priority.NORMAL
        }
    }
}
