package com.example.todoapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.domain.model.Priority
import com.example.todoapp.domain.model.Task
import com.example.todoapp.domain.usecase.AddTaskUseCase
import com.example.todoapp.domain.usecase.GetTasksUseCase
import com.example.todoapp.domain.usecase.ScheduleReminderUseCase
import com.example.todoapp.domain.usecase.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 添加/编辑任务 ViewModel
 */
@HiltViewModel
class AddEditTaskViewModel @Inject constructor(
    private val addTaskUseCase: AddTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val scheduleReminderUseCase: ScheduleReminderUseCase,
    private val getTasksUseCase: GetTasksUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // 任务 ID（编辑模式）
    private val taskId: Long? = savedStateHandle.get<Long>("taskId")

    // 是否为编辑模式
    val isEditMode: Boolean = taskId != null && taskId > 0

    // 任务标题
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    // 任务描述
    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    // 优先级
    private val _priority = MutableStateFlow(Priority.NORMAL)
    val priority: StateFlow<Priority> = _priority.asStateFlow()

    // 截止日期
    private val _dueDate = MutableStateFlow<Long?>(null)
    val dueDate: StateFlow<Long?> = _dueDate.asStateFlow()

    // 提醒时间
    private val _reminderTime = MutableStateFlow<Long?>(null)
    val reminderTime: StateFlow<Long?> = _reminderTime.asStateFlow()

    // 初始化（编辑模式加载现有任务）
    init {
        if (isEditMode && taskId != null) {
            viewModelScope.launch {
                getTasksUseCase().collect { tasks ->
                    val task = tasks.find { it.id == taskId }
                    if (task != null) {
                        _title.value = task.title
                        _description.value = task.description ?: ""
                        _priority.value = task.priority
                        _dueDate.value = task.dueDate
                        _reminderTime.value = task.reminderTime
                    }
                }
            }
        }
    }

    /**
     * 更新标题
     */
    fun onTitleChange(newTitle: String) {
        _title.value = newTitle
    }

    /**
     * 更新描述
     */
    fun onDescriptionChange(newDescription: String) {
        _description.value = newDescription
    }

    /**
     * 更新优先级
     */
    fun onPriorityChange(newPriority: Priority) {
        _priority.value = newPriority
    }

    /**
     * 更新截止日期
     */
    fun onDueDateChange(newDueDate: Long?) {
        _dueDate.value = newDueDate
    }

    /**
     * 更新提醒时间
     */
    fun onReminderTimeChange(newReminderTime: Long?) {
        _reminderTime.value = newReminderTime
    }

    /**
     * 保存任务
     */
    fun saveTask(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val task = Task(
                id = taskId ?: 0,
                title = _title.value,
                description = _description.value.ifBlank { null },
                priority = _priority.value,
                dueDate = _dueDate.value,
                reminderTime = _reminderTime.value
            )

            if (isEditMode) {
                updateTaskUseCase(task)
            } else {
                val newTaskId = addTaskUseCase(task)
                val newTask = task.copy(id = newTaskId)
                scheduleReminderUseCase(newTask)
            }

            onSuccess()
        }
    }

    /**
     * 验证输入是否有效
     */
    fun isValid(): Boolean {
        return _title.value.isNotBlank()
    }
}