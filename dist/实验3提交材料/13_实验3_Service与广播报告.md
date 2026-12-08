# 实验 3：Service（Binder 绑定服务）与广播机制

## 1. 实验目标

本实验在实验 2 的 SQLite 任务 CRUD 基础上，把任务数据访问封装到独立绑定服务中。页面不再直接创建或调用 TaskRepository、TaskDao，而是通过 TaskService 暴露的 TaskBinder 完成查询、新增、修改和删除。

任务写入成功后，应用发送一个仅限本应用接收的自定义广播。首页的 BroadcastReceiver 收到广播后，通过 Binder 重新读取数据库、更新待完成数量和 RecyclerView。通知开关同时接入 Android 13 及以上的 POST_NOTIFICATIONS 动态权限。

## 2. 分层结构

```text
MainActivity / AddTaskActivity / TaskDetailActivity
                    |
             BoundTaskActivity
        bindService / ServiceConnection
                    |
              IBinder -> TaskBinder
                    |
               TaskService
                    |
             TaskRepository
                    |
                 TaskDao
                    |
            SQLite yulearn_tasks.db
```

BoundTaskActivity 统一管理绑定生命周期：

1. onStart 使用显式 Intent 和 BIND_AUTO_CREATE 调用 bindService。
2. onServiceConnected 从 IBinder 取得 TaskBinder，再交给具体 Activity。
3. 页面执行任务操作时只调用 TaskBinder 的公开方法。
4. onStop 调用 unbindService，并把 Binder 和待执行操作清空。

这种设计避免每个 Activity 重复编写 ServiceConnection，也不会让 Activity 在后台继续持有 Service 引用。

## 3. Binder 通信原理

![Binder 绑定服务通信图](experiment3/binder-communication.png)

Activity 先使用显式 Intent 请求绑定 TaskService。系统创建或复用 Service 后调用 onBind，TaskService 返回内部 TaskBinder 实例。Activity 在 ServiceConnection.onServiceConnected 中接收 IBinder，并转换为 TaskBinder。

本实验使用同一个应用进程内的 Local Binder。TaskBinder 的方法同步调用 TaskRepository，再由 TaskDao 执行 SQLite 操作。业务页面没有跨进程直接操作数据库，也没有绕过 Service 创建 DAO。

TaskBinder 对外提供：

- getAllTasks：按设置页排序方式查询列表。
- findTaskById：按主键查询任务。
- countIncompleteTasks：统计未完成任务。
- addTask：新增任务。
- updateTask：编辑任务或更新完成状态。
- deleteTask：删除任务。

## 4. 自定义广播刷新流程

![自定义广播刷新流程图](experiment3/broadcast-refresh-flow.png)

新增、修改、完成和删除操作成功后，应用发送以下显式广播：

```text
action: com.yulearn.taskapp.action.TASK_DATA_CHANGED
package: com.yulearn.taskapp
extras: operation、taskId
```

广播通过 Intent.setPackage 限定在应用包内。MainActivity 在 onCreate 中注册动态 Receiver，并使用 RECEIVER_NOT_EXPORTED 防止其他应用发送同名广播。Activity 销毁时在 onDestroy 注销 Receiver。

Receiver 只表示“任务数据已经发生变化”，不在 Intent 中传递完整任务对象。收到广播后，首页通过 TaskBinder 重新调用 getAllTasks 和 countIncompleteTasks，保证列表来自数据库最新状态。

## 5. 动态权限

AndroidManifest.xml 声明 POST_NOTIFICATIONS。在 Android 13 及以上系统中，用户首次打开“开启学习提醒”开关时，SettingActivity 使用 ActivityCompat.requestPermissions 发起系统权限请求：

- 用户允许后，提醒开关保持开启。
- 用户拒绝后，开关恢复关闭，不会显示为可提醒状态。
- Android 12 及以下不要求运行时通知权限，沿用系统通知开关。

当前实验没有实现真实定时通知发送，WorkManager 仍作为后续提醒调度的预留能力。

## 6. 关键代码

- `app/src/main/java/com/yulearn/taskapp/service/TaskService.java`
- `app/src/main/java/com/yulearn/taskapp/BoundTaskActivity.java`
- `app/src/main/java/com/yulearn/taskapp/TaskBroadcastContract.java`
- `app/src/main/java/com/yulearn/taskapp/MainActivity.java`
- `app/src/main/java/com/yulearn/taskapp/AddTaskActivity.java`
- `app/src/main/java/com/yulearn/taskapp/TaskDetailActivity.java`
- `app/src/main/java/com/yulearn/taskapp/SettingActivity.java`
- `app/src/main/AndroidManifest.xml`

## 7. 运行验收

测试环境：

- 模拟器：YuLearn_API_35
- Android API：35
- 版本：3.0（versionCode 3）
- minSdk：24
- targetSdk：34

验收结果：

1. 首页状态显示“Binder 服务已连接”，任务列表和待完成数量由 TaskBinder 返回。
2. 新增任务 BinderTask 后，首页收到广播，待完成数量从 3 变为 4。
3. 首页显示“广播已接收 · 列表已刷新”，新任务立即出现在列表中。
4. 将 BinderTask 标记完成后，待完成数量从 4 变为 3。
5. 删除 BinderTask 后，数据库恢复为原来的三条示例任务。
6. Activity 进入后台后调用 unbindService，系统服务记录中不再存在 TaskService 绑定。
7. Android 13 及以上首次开启提醒时，系统 POST_NOTIFICATIONS 权限弹窗正常出现。

## 8. 结论

本实验完成了 BoundService、Binder、ServiceConnection、生命周期解绑、自定义广播、动态广播接收器和通知权限适配。任务数据访问入口已经从 Activity 层移到 Service 层，页面之间通过“Binder 写数据库 + 广播通知刷新”的方式保持一致。
