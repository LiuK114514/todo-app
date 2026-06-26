package com.example.todoapp.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todoapp.domain.model.TaskFilter
import com.example.todoapp.ui.theme.*

/**
 * 筛选标签组件
 */
@Composable
fun FilterChip(
    filter: TaskFilter,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = when (filter) {
        is TaskFilter.All -> "全部"
        is TaskFilter.Today -> "今日"
        is TaskFilter.Completed -> "已完成"
        is TaskFilter.Upcoming -> "即将到期"
    }

    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        },
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NeonBlue,
            selectedLabelColor = DarkBackground,
            containerColor = DarkSurface,
            labelColor = TextSecondary
        )
    )
}

/**
 * 筛选标签组
 */
@Composable
fun FilterChipGroup(
    selectedFilter: TaskFilter,
    onFilterSelected: (TaskFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf(
        TaskFilter.All,
        TaskFilter.Today,
        TaskFilter.Completed,
        TaskFilter.Upcoming
    )

    androidx.compose.foundation.layout.Row(
        modifier = modifier
    ) {
        filters.forEach { filter ->
            FilterChip(
                filter = filter,
                isSelected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                modifier = Modifier.padding(end = 8.dp)
            )
        }
    }
}