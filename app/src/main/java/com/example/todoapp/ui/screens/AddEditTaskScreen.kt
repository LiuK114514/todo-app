package com.example.todoapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todoapp.domain.model.Priority
import com.example.todoapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    onSave: () -> Unit,
    viewModel: AddEditTaskViewModel = hiltViewModel()
) {
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val priority by viewModel.priority.collectAsState()
    val isEditMode = viewModel.isEditMode

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "编辑任务" else "添加任务"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onSave) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (viewModel.isValid()) {
                                viewModel.saveTask(onSuccess = onSave)
                            }
                        },
                        enabled = viewModel.isValid()
                    ) {
                        Text("保存")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 标题输入
            OutlinedTextField(
                value = title,
                onValueChange = viewModel::onTitleChange,
                label = { Text("任务标题") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // 描述输入
            OutlinedTextField(
                value = description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("任务描述（可选）") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            // 优先级选择
            Text(
                text = "优先级",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Priority.values().forEach { p ->
                    FilterChip(
                        selected = priority == p,
                        onClick = { viewModel.onPriorityChange(p) },
                        label = {
                            Text(
                                when (p) {
                                    Priority.LOW -> "低"
                                    Priority.NORMAL -> "普通"
                                    Priority.HIGH -> "高"
                                    Priority.URGENT -> "紧急"
                                }
                            )
                        }
                    )
                }
            }

            // 日期选择器（简化版，实际应用应使用 DatePicker）
            Text(
                text = "提示：日期和时间选择器需要单独实现",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}