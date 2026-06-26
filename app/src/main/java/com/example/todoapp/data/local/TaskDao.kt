package com.example.todoapp.data.local

import androidx.room.*
import com.example.todoapp.domain.model.Priority
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO 接口
 * 定义任务数据访问方法
 */
@Dao
interface TaskDao {

    /**
     * 获取所有任务，按创建时间降序排列
     * 返回 Flow 以支持响应式更新
     */
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    /**
     * 根据 ID 获取单个任务
     */
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Long): TaskEntity?

    /**
     * 搜索任务（标题或描述包含查询关键词）
     */
    @Query("""
        SELECT * FROM tasks
        WHERE title LIKE '%' || :query || '%'
        OR description LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
    """)
    fun searchTasks(query: String): Flow<List<TaskEntity>>

    /**
     * 获取指定日期范围内的任务
     */
    @Query("""
        SELECT * FROM tasks
        WHERE dueDate BETWEEN :startTime AND :endTime
        ORDER BY dueDate ASC
    """)
    fun getTasksByDateRange(startTime: Long, endTime: Long): Flow<List<TaskEntity>>

    /**
     * 获取已完成任务
     */
    @Query("SELECT * FROM tasks WHERE isCompleted = 1 ORDER BY updatedAt DESC")
    fun getCompletedTasks(): Flow<List<TaskEntity>>

    /**
     * 获取未完成任务
     */
    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY priority DESC, dueDate ASC")
    fun getPendingTasks(): Flow<List<TaskEntity>>

    /**
     * 根据优先级获取任务
     */
    @Query("SELECT * FROM tasks WHERE priority = :priority ORDER BY createdAt DESC")
    fun getTasksByPriority(priority: Priority): Flow<List<TaskEntity>>

    /**
     * 插入新任务
     * 返回插入后的行 ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    /**
     * 批量插入任务
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    /**
     * 更新任务
     */
    @Update
    suspend fun updateTask(task: TaskEntity)

    /**
     * 删除任务
     */
    @Delete
    suspend fun deleteTask(task: TaskEntity)

    /**
     * 根据 ID 删除任务
     */
    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    /**
     * 删除所有已完成任务
     */
    @Query("DELETE FROM tasks WHERE isCompleted = 1")
    suspend fun deleteCompletedTasks()

    /**
     * 获取任务总数
     */
    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getTaskCount(): Int
}
