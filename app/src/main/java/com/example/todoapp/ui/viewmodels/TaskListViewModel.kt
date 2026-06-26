package com.example.todoapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.domain.model.Task
import com.example.todoapp.domain.model.TaskFilter
import com.example.todoapp.domain.model.applyFilter
import com.example.todoapp.domain.usecase.DeleteTaskUseCase
import com.example.todoapp.domain.usecase.GetTasksUseCase
import com.example.todoapp.domain.usecase.SearchTasksUseCase
import com.example.todoapp.domain.usecase.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 任务列表 ViewModel
 * 管理任务列表状态
 */
@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val searchTasksUseCase: SearchTasksUseCase
) : ViewModel() {

    // 搜索查询
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // 筛选条件
    private val _selectedFilter = MutableStateFlow<TaskFilter>(TaskFilter.All)
    val selectedFilter: StateFlow<TaskFilter> = _selectedFilter.asStateFlow()

    // 任务列表
    private val _tasks = getTasksUseCase()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // 过滤后的任务列表
    val filteredTasks: StateFlow<List<Task>> = combine(
        _tasks,
        _searchQuery,
        _selectedFilter
    ) { tasks, query, filter ->
        var result = tasks

        // 应用搜索
        if (query.isNotBlank()) {
            result = result.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.description?.contains(query, ignoreCase = true) == true
            }
        }

        // 应用筛选
        result = applyFilter(result, filter)

        result
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /**
     * 更新搜索查询
     */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    /**
     * 更新筛选条件
     */
    fun onFilterSelected(filter: TaskFilter) {
        _selectedFilter.value = filter
    }

    /**
     * 切换任务完成状态
     */
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            updateTaskUseCase(task.toggleCompletion())
        }
    }

    /**
     * 删除任务
     */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            deleteTaskUseCase(task)
        }
    }
}
