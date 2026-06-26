package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todoapp.ui.screens.AddEditTaskScreen
import com.example.todoapp.ui.screens.TaskListScreen
import com.example.todoapp.ui.theme.TodoAppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 主 Activity
 * 应用入口点
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TodoAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "task_list"
                    ) {
                        // 任务列表界面
                        composable("task_list") {
                            TaskListScreen(
                                onAddTask = {
                                    navController.navigate("add_task")
                                },
                                onEditTask = { taskId ->
                                    navController.navigate("edit_task/$taskId")
                                }
                            )
                        }

                        // 添加任务界面
                        composable("add_task") {
                            AddEditTaskScreen(
                                onSave = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 编辑任务界面
                        composable(
                            route = "edit_task/{taskId}",
                            arguments = listOf(
                                navArgument("taskId") {
                                    type = NavType.LongType
                                }
                            )
                        ) {
                            AddEditTaskScreen(
                                onSave = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}