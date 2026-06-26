package com.example.todoapp.domain.repository

import com.example.todoapp.domain.model.Task
import kotlinx.coroutines.flow.Flow

/**
 * 任务仓库接口
 * 定义数据访问的抽象接口，供领域层使用
 */
interface TaskRepository {

    /**
     * 获取所有任务
     */
    fun getAllTasks(): Flow<List<Task>>

    /**
     * 根据 ID 获取任务
     */
    suspend fun getTaskById(taskId: Long): Task?

    /**
     * 搜索任务
     */
    fun searchTasks(query: String): Flow<List<Task>>

    /**
     * 获取指定日期范围内的任务
     */
    fun getTasksByDateRange(startTime: Long, endTime: Long): Flow<List<Task>>

    /**
     * 获取已完成任务
     */
    fun getCompletedTasks(): Flow<List<Task>>

    /**
     * 获取未完成任务
     */
    fun getPendingTasks(): Flow<List<Task>>

    /**
     * 添加任务
     * @return 插入后的任务 ID
     */
    suspend fun insertTask(task: Task): Long

    /**
     * 更新任务
     */
    suspend fun updateTask(task: Task)

    /**
     * 删除任务
     */
    suspend fun deleteTask(task: Task)

    /**
     * 根据 ID 删除任务
     */
    suspend fun deleteTaskById(taskId: Long)

    /**
     * 删除所有已完成任务
     */
    suspend fun deleteCompletedTasks()
}
