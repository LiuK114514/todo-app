# Android 待办事项应用设计文档

**创建日期**: 2026-06-26
**技术栈**: Jetpack Compose + Kotlin
**目标用户**: 个人使用

---

## 一、项目概述

### 1.1 项目目标
构建一个简洁高效的 Android 待办事项管理应用，帮助用户管理日常任务，支持截止日期提醒和智能筛选。

### 1.2 核心功能
- ✅ **基础任务管理**：添加、编辑、删除、标记完成
- ✅ **提醒与截止日期**：支持设置任务截止日期和系统通知提醒
- ✅ **搜索与筛选**：按关键词、日期、优先级、完成状态筛选
- ✅ **科技风界面**：深色主题 + 霓虹色调 + 流畅动效

### 1.3 非功能需求
- **性能**：应用启动时间 < 1秒，列表滑动流畅（60fps）
- **存储**：仅本地存储，保护隐私，无需网络权限
- **兼容性**：支持 Android 8.0+ (API 26+)

---

## 二、架构设计

### 2.1 整体架构
采用 **MVVM + Clean Architecture** 分层架构：

```
┌─────────────────────────────────────────────────────┐
│  Presentation Layer (UI)                            │
│  ├── MainActivity (单 Activity)                     │
│  ├── Composable Screens                            │
│  │   ├── TaskListScreen                            │
│  │   ├── AddEditTaskScreen                         │
│  │   └── Components                                │
│  └── ViewModels                                    │
│      ├── TaskListViewModel                         │
│      └── AddEditTaskViewModel                      │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│  Domain Layer (Business Logic)                      │
│  ├── Use Cases                                      │
│  │   ├── GetTasksUseCase                           │
│  │   ├── AddTaskUseCase                            │
│  │   ├── UpdateTaskUseCase                         │
│  │   ├── DeleteTaskUseCase                         │
│  │   ├── SearchTasksUseCase                        │
│  │   └── ScheduleReminderUseCase                   │
│  └── Domain Models                                  │
│      └── Task                                      │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│  Data Layer (Persistence)                           │
│  ├── Repository Implementation                      │
│  │   └── TaskRepositoryImpl                        │
│  ├── Room Database                                  │
│  │   ├── TaskDao                                   │
│  │   └── AppDatabase                               │
│  └── AlarmManager (Notifications)                   │
└─────────────────────────────────────────────────────┘
```

### 2.2 导航设计
使用 **Jetpack Navigation Compose**，单 Activity 多 Screen：

```
NavHost(startDestination = "task_list") {
    composable("task_list") {
        TaskListScreen(
            onAddTask = { navController.navigate("add_task") },
            onEditTask = { taskId -> navController.navigate("edit_task/$taskId") }
        )
    }
    composable(
        route = "edit_task/{taskId}",
        arguments = listOf(navArgument("taskId") { type = NavType.LongType })
    ) {
        AddEditTaskScreen(onSave = { navController.popBackStack() })
    }
    composable("add_task") {
        AddEditTaskScreen(onSave = { navController.popBackStack() })
    }
}
```

---

## 三、数据设计

### 3.1 核心实体

#### Task（任务）
```kotlin
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,                    // 任务标题（必填）
    val description: String? = null,      // 任务描述（可选）
    val isCompleted: Boolean = false,     // 完成状态
    val priority: Priority = Priority.NORMAL, // 优先级
    val dueDate: Long? = null,            // 截止日期（时间戳，毫秒）
    val reminderTime: Long? = null,       // 提醒时间（时间戳，毫秒）
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class Priority {
    LOW,      // 低优先级
    NORMAL,   // 普通
    HIGH,     // 高优先级
    URGENT    // 紧急
}
```

### 3.2 数据库设计
使用 **Room Database** 进行本地持久化：

```kotlin
@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Long): Task?

    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchTasks(query: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE dueDate BETWEEN :startTime AND :endTime")
    fun getTasksByDateRange(startTime: Long, endTime: Long): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)
}
```

---

## 四、界面设计

### 4.1 设计风格
**科技风 (Tech Style)**
- **主题**: 深色模式为主
- **主色调**: 深蓝 (#0A1929) / 深灰 (#1A1A2E)
- **强调色**: 霓虹蓝 (#00D4FF) / 青色 (#00FFCC)
- **字体**: Roboto，标题加粗，正文常规
- **圆角**: 12dp 统一圆角
- **阴影**: 轻微阴影，层次分明

### 4.2 主要界面

#### 主界面 (TaskListScreen)
```
┌─────────────────────────────────────┐
│  ┌─────────────────────────────┐   │
│  │ 🔍 搜索任务...              │   │ ← 搜索框
│  └─────────────────────────────┘   │
│                                     │
│  [全部] [今日] [已完成]            │ ← 筛选标签
│                                     │
│  ┌─────────────────────────────┐   │
│  │ 📌 完成项目报告             │   │
│  │    高优先级 • 今天 18:00    │   │
│  └─────────────────────────────┘   │
│  ┌─────────────────────────────┐   │
│  │ 📅 准备会议材料             │   │
│  │    普通优先级 • 明天 10:00  │   │
│  └─────────────────────────────┘   │
│                                     │
│                    ┌─────────┐     │
│                    │    +    │     │ ← FAB 添加按钮
│                    └─────────┘     │
└─────────────────────────────────────┘
```

#### 添加/编辑任务界面 (AddEditTaskScreen)
```
┌─────────────────────────────────────┐
│  ← 添加任务               [保存]   │
│                                     │
│  ┌─────────────────────────────┐   │
│  │ 任务标题                    │   │
│  └─────────────────────────────┘   │
│                                     │
│  ┌─────────────────────────────┐   │
│  │ 任务描述（可选）            │   │
│  └─────────────────────────────┘   │
│                                     │
│  优先级:                            │
│  [低] [普通] [高] [紧急]           │
│                                     │
│  ┌─────────────────────────────┐   │
│  │ 截止日期: 2026-06-26        │   │
│  └─────────────────────────────┘   │
│                                     │
│  ┌─────────────────────────────┐   │
│  │ 提醒时间: 18:00             │   │
│  └─────────────────────────────┘   │
│                                     │
│           [取消]  [保存]           │
└─────────────────────────────────────┘
```

### 4.3 组件设计

#### TaskItem 组件
- 卡片式设计，12dp 圆角
- 左侧优先级指示条（颜色区分优先级）
- 标题、描述、时间信息
- 右侧复选框（完成状态）

#### FilterChip 组件
- 胶囊形状
- 选中状态：强调色背景
- 未选中：半透明背景

---

## 五、核心功能实现

### 5.1 任务管理

#### 添加任务流程
```
用户输入 → AddEditTaskViewModel
         → AddTaskUseCase
         → TaskRepository.insertTask()
         → Room Database 插入
         → ScheduleReminderUseCase (如果设置了提醒)
         → AlarmManager 设置定时通知
```

#### 更新任务流程
```
用户修改 → AddEditTaskViewModel
         → UpdateTaskUseCase
         → TaskRepository.updateTask()
         → Room Database 更新
         → 重新调度提醒（如有变更）
```

#### 删除任务流程
```
用户点击删除 → TaskListViewModel
            → DeleteTaskUseCase
            → TaskRepository.deleteTask()
            → Room Database 删除
            → 取消相关提醒
```

### 5.2 搜索与筛选

#### 搜索实现
```kotlin
@Composable
fun TaskListScreen(viewModel: TaskListViewModel) {
    var searchQuery by remember { mutableStateOf("") }

    val tasks by viewModel.searchTasks(searchQuery)
        .collectAsState(initial = emptyList())

    Column {
        SearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it }
        )
        TaskList(tasks)
    }
}
```

#### 筛选逻辑
```kotlin
sealed class TaskFilter {
    object All : TaskFilter()
    object Today : TaskFilter()
    object Completed : TaskFilter()
    object Upcoming : TaskFilter()
}

fun applyFilter(tasks: List<Task>, filter: TaskFilter): List<Task> {
    return when (filter) {
        is TaskFilter.All -> tasks
        is TaskFilter.Today -> tasks.filter {
            isToday(it.dueDate)
        }
        is TaskFilter.Completed -> tasks.filter { it.isCompleted }
        is TaskFilter.Upcoming -> tasks.filter {
            it.dueDate != null && it.dueDate > System.currentTimeMillis()
        }
    }
}
```

### 5.3 提醒功能

#### 使用 AlarmManager 实现通知
```kotlin
class ReminderScheduler @Inject constructor(
    private val context: Context
) {
    fun scheduleReminder(taskId: Long, reminderTime: Long, title: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("taskId", taskId)
            putExtra("title", title)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            reminderTime,
            pendingIntent
        )
    }
}
```

#### 通知显示
```kotlin
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "任务提醒"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText("您有一个任务需要处理")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context)
            .notify(intent.getLongExtra("taskId", 0).toInt(), notification)
    }
}
```

---

## 六、技术选型

### 6.1 核心依赖

```gradle
dependencies {
    // Jetpack Compose
    implementation "androidx.compose.ui:ui:1.5.4"
    implementation "androidx.compose.material3:material3:1.1.2"
    implementation "androidx.compose.ui:ui-tooling-preview:1.5.4"
    implementation "androidx.activity:activity-compose:1.8.2"

    // Navigation
    implementation "androidx.navigation:navigation-compose:2.7.6"

    // Room Database
    implementation "androidx.room:room-runtime:2.6.1"
    implementation "androidx.room:room-ktx:2.6.1"
    ksp "androidx.room:room-compiler:2.6.1"

    // ViewModel
    implementation "androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2"

    // Coroutines
    implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3"

    // Hilt (Dependency Injection)
    implementation "com.google.dagger:hilt-android:2.48"
    kapt "com.google.dagger:hilt-compiler:2.48"

    // DataStore (Preferences)
    implementation "androidx.datastore:datastore-preferences:1.0.0"
}
```

### 6.2 开发工具
- **IDE**: Android Studio Hedgehog 或更高版本
- **语言**: Kotlin 1.9+
- **JDK**: JDK 17
- **最低 SDK**: API 26 (Android 8.0)
- **目标 SDK**: API 34 (Android 14)

---

## 七、项目结构

```
app/
├── src/main/java/com/example/todoapp/
│   ├── MainActivity.kt                    # 主 Activity
│   ├── TodoApplication.kt                 # Application 类
│   │
│   ├── ui/                                # 表现层
│   │   ├── theme/                         # 主题配置
│   │   │   ├── Color.kt
│   │   │   ├── Theme.kt
│   │   │   └── Type.kt
│   │   ├── screens/                       # 界面
│   │   │   ├── TaskListScreen.kt
│   │   │   └── AddEditTaskScreen.kt
│   │   ├── components/                    # 可复用组件
│   │   │   ├── TaskItem.kt
│   │   │   ├── SearchBar.kt
│   │   │   └── FilterChip.kt
│   │   └── viewmodels/                    # ViewModel
│   │       ├── TaskListViewModel.kt
│   │       └── AddEditTaskViewModel.kt
│   │
│   ├── domain/                            # 领域层
│   │   ├── model/                         # 领域模型
│   │   │   └── Task.kt
│   │   ├── usecase/                       # 用例
│   │   │   ├── GetTasksUseCase.kt
│   │   │   ├── AddTaskUseCase.kt
│   │   │   ├── UpdateTaskUseCase.kt
│   │   │   ├── DeleteTaskUseCase.kt
│   │   │   ├── SearchTasksUseCase.kt
│   │   │   └── ScheduleReminderUseCase.kt
│   │   └── repository/                    # Repository 接口
│   │       └── TaskRepository.kt
│   │
│   ├── data/                              # 数据层
│   │   ├── repository/                    # Repository 实现
│   │   │   └── TaskRepositoryImpl.kt
│   │   ├── local/                         # 本地存储
│   │   │   ├── TaskDao.kt
│   │   │   ├── AppDatabase.kt
│   │   │   └── TaskEntity.kt
│   │   └── reminder/                      # 提醒功能
│   │       ├── ReminderScheduler.kt
│   │       └── ReminderReceiver.kt
│   │
│   └── di/                                # 依赖注入
│       ├── DatabaseModule.kt
│       └── RepositoryModule.kt
│
├── src/main/res/
│   ├── values/
│   │   ├── strings.xml
│   │   └── themes.xml
│   └── drawable/
│       ├── ic_launcher_foreground.xml
│       └── ic_notification.xml
│
└── build.gradle.kts                       # 构建配置
```

---

## 八、开发计划

### 8.1 开发阶段

#### 阶段一：基础框架搭建（1-2天）
- [ ] 创建 Android 项目
- [ ] 配置 Gradle 依赖
- [ ] 设置 Hilt 依赖注入
- [ ] 创建基础目录结构
- [ ] 实现 MainActivity 和导航

#### 阶段二：数据层实现（2-3天）
- [ ] 实现 Room Database
- [ ] 创建 TaskDao 和 TaskEntity
- [ ] 实现 TaskRepository
- [ ] 编写单元测试

#### 阶段三：核心功能开发（3-4天）
- [ ] 实现 TaskListScreen 和 TaskListViewModel
- [ ] 实现 AddEditTaskScreen 和 AddEditTaskViewModel
- [ ] 实现任务 CRUD 功能
- [ ] 实现搜索和筛选功能

#### 阶段四：提醒功能（1-2天）
- [ ] 实现 AlarmManager 调度
- [ ] 创建通知渠道
- [ ] 实现 ReminderReceiver
- [ ] 测试提醒功能

#### 阶段五：UI 优化与测试（2-3天）
- [ ] 优化科技风界面
- [ ] 添加过渡动画
- [ ] 性能优化
- [ ] 端到端测试

### 8.2 验收标准
- ✅ 所有核心功能正常运行
- ✅ 界面流畅，无明显卡顿
- ✅ 提醒功能准时触发
- ✅ 应用无崩溃
- ✅ 代码符合 Kotlin 编码规范

---

## 九、风险与限制

### 9.1 已知限制
1. **仅本地存储**：无法跨设备同步
2. **提醒限制**：部分厂商 ROM 可能限制后台提醒
3. **Android 版本兼容性**：需测试不同 Android 版本

### 9.2 潜在风险
| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| AlarmManager 在低电量模式下失效 | 提醒不触发 | 使用 setExactAndAllowWhileIdle() |
| Room 数据库迁移 | 数据丢失 | 实现正确的迁移策略 |
| Compose 性能问题 | 列表卡顿 | 使用 LazyColumn key() 优化 |

---

## 十、未来扩展

### 10.1 可能的功能扩展
- 📊 任务统计与可视化
- 🏷️ 自定义标签和分类
- 📅 日历视图
- 🔄 云端同步（需新增后端）
- 🌙 桌面小部件
- 🎨 更多主题选项

### 10.2 性能优化方向
- 使用 Paging 3 处理大量任务
- 实现任务列表懒加载
- 添加任务缓存机制

---

**设计者**: Claude Code
**审核状态**: 待用户审核
**下一步**: 用户审核 → 编写实施计划 → 开始开发
