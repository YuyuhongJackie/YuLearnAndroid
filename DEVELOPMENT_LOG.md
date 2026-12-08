# YuLearn 任务簿开发日志

## 项目概览

- 项目名称：YuLearn 任务簿
- 包名：`com.yulearn.taskapp`
- 定位：面向高校学生的移动端学习任务管理原型
- 当前阶段：实验 1 已完成；实验 2 数据库层待开发
- 最低系统：Android 7.0（API 24）
- 编译目标：compileSdk 35，targetSdk 34

原始 YuLearn 立项方案覆盖课程视频、字幕、课件、笔记和证据型 AI。当前课程实验要求四个任务管理页面，因此工程先实现了 YuLearn 学习场景下的任务管理子集。

## 技术栈

- Java 17
- Android XML 布局
- AndroidX AppCompat
- Material Components
- ConstraintLayout
- RecyclerView、ViewHolder、ListAdapter、DiffUtil
- Activity、显式 Intent、`putExtra`
- SharedPreferences
- WorkManager 依赖
- SQLiteOpenHelper（实验 2 待接入）

## 项目搭建过程

### 1. 需求拆分

根据实验 1 截图，将项目确定为四个 Activity：

```text
MainActivity
├── AddTaskActivity
├── TaskDetailActivity
└── SettingActivity
```

资料来源于：

- `docs/01_需求分析与分层设计.md`
- `docs/02_实验报告提交稿.md`
- `docs/04_提交内容_直接复制.md`

### 2. Android 工程初始化

创建标准单模块 Android 工程：

```text
YuLearnTaskApp/
├── app/
│   ├── src/main/java/
│   ├── src/main/res/layout/
│   ├── src/main/res/values/
│   └── build.gradle
├── gradle/wrapper/
├── build.gradle
├── settings.gradle
├── gradlew
└── gradlew.bat
```

Android Gradle Plugin 使用 `8.7.3`，Gradle 使用 `8.9`，Build-Tools 固定为 `35.0.0`。

### 3. UI 页面实现

#### MainActivity

- 顶部显示应用名称、目标和任务数量。
- RecyclerView 展示任务卡片。
- 点击任务卡片通过显式 Intent 打开详情页。
- 右下角按钮进入新增页。
- 右上角按钮进入设置页。
- `onResume()` 重新读取任务并刷新列表。

#### AddTaskActivity

- 使用 TextInputLayout 和 TextInputEditText 输入标题、描述。
- 使用 RadioGroup 选择高、中、低优先级。
- 使用 DatePickerDialog 和 TimePickerDialog 选择计划完成时间。
- 保存前校验标题不能为空。
- 保存成功显示 Toast 并返回首页。

#### TaskDetailActivity

- 接收首页传入的任务字段。
- 展示并允许编辑标题、描述、优先级和时间。
- 支持保存修改。
- 支持 MaterialAlertDialog 二次确认后删除任务。

#### SettingActivity

- SwitchCompat 控制学习提醒开关。
- TimePickerDialog 设置默认提醒时间。
- RadioGroup 设置新任务默认优先级。
- 设置写入 SharedPreferences。

### 4. RecyclerView 列表

- `TaskAdapter` 继承 `ListAdapter`。
- 使用 `DiffUtil.ItemCallback` 判断任务 ID 和内容变化。
- `item_task.xml` 展示标题、描述、时间、优先级及查看入口。
- 点击卡片时通过回调把任务交给 MainActivity，避免 Adapter 直接操作 Activity。

### 5. Intent 与数据传递

实验 1 暂时逐个传递任务字段：

```text
task_id
task_title
task_description
task_priority
task_due_at
```

实验 2 将改为 `Task implements Parcelable`，通过 Intent 传递完整实体。

### 6. 当前数据层

`TaskRepository` 当前使用内存 `ArrayList`，内置三条示例任务。

`SettingsRepository` 使用 SharedPreferences 保存：

- 提醒开关
- 默认提醒时间
- 新任务默认优先级

当前行为边界：

- APP 进程存活期间，新增、编辑和删除有效。
- 设置关闭 APP 后仍会保留。
- 任务数据在进程被回收后会恢复为三条示例任务。
- SQLite 数据库尚未创建。

## 构建环境

本机工具保存在 `C:\depends\Android`：

- JDK 17.0.21.1
- Gradle 8.9
- Android SDK 35
- Build-Tools 35.0.0
- Platform-Tools / ADB
- Android Emulator 37.4.2
- API 35 默认 x86_64 系统镜像
- AVD：`YuLearn_API_35`（Pixel 6）

Gradle 配置使用国内镜像：

- 华为云 Maven
- 阿里云 Maven
- 腾讯云 Gradle 分发包

Windows Hypervisor Platform 已启用，模拟器加速检测结果为：

```text
accel: 0
WHPX(10.0.22621) is installed and usable.
```

## 构建与验证

执行命令：

```text
gradlew.bat clean assembleDebug lintDebug
```

结果：

- 构建成功
- Lint：0 errors，1 warning
- Warning 为 `targetSdk 34` 非最新目标版本的提示
- APK 通过 APK Signature Scheme v2 签名验证
- APK 通过 `zipalign -c -v 4` 校验

主要产物：

```text
dist/YuLearnTaskApp-实验1.apk
app/build/outputs/apk/debug/app-debug.apk
```

## 开发中修复的问题

1. Android Gradle Plugin 默认寻找 Build-Tools 34.0.0。
   - 修复：在 `app/build.gradle` 中显式指定 Build-Tools 35.0.0。

2. TextInputLayout 和 TextInputEditText 同时设置 hint，导致占位文字重叠。
   - 修复：TextInputLayout 使用字段 hint，`app:placeholderText` 显示输入示例。

3. 模拟器最初无法启动。
   - 原因：Windows Hypervisor Platform 未启用。
   - 修复：启用后确认 WHPX 可用。

4. 页面流程图部分说明文字和线条接近。
   - 修复：调整返回虚线说明、设置跳转说明和 Refresh 卡片宽度，逐张放大检查。

## 实验 1 交付文件

- APK：`dist/YuLearnTaskApp-实验1.apk`
- 源码：`dist/YuLearnTaskApp-实验1-源码.zip`
- 提交图片：`dist/提交图片/`
- 图片压缩包：`dist/实验1提交图片.zip`
- 完整长图：`dist/长图/实验1_完整提交长图.png`
- 白底黑字长图：`dist/长图/实验1_提交内容_白底黑字长图.png`
- 长图压缩包：`dist/实验1长图.zip`
- 录屏口播稿：`docs/07_录屏口播稿.md`

## 实验 2 计划

### Task 实体

计划字段：

```text
id
title
content
deadline
priority
completed
reminderEnabled
createdAt
updatedAt
```

### SQLite 数据层

计划新增：

- `TaskDbHelper extends SQLiteOpenHelper`
- `TaskDao`
- 数据库文件 `yulearn_tasks.db`
- 表 `task`
- `onCreate()` 建表和示例数据
- `onUpgrade()` 版本升级

### CRUD

- 新增任务：`insert`
- 查询列表：`getAll`
- 按 ID 查询：`findById`
- 编辑任务：`update`
- 删除任务：`delete`
- 完成状态：更新 `completed`

### UI 接入

- MainActivity 从 SQLite 获取列表。
- AddTaskActivity 保存到 SQLite。
- TaskDetailActivity 接收 Parcelable Task 并更新或删除。
- TaskAdapter 显示完成状态和提醒状态。
- SettingActivity 增加默认排序持久化。

### 验收

1. 新增任务。
2. 强制停止 APP。
3. 重新打开，任务仍然存在。
4. 编辑任务并重启，修改仍然存在。
5. 标记完成后重启，状态仍然存在。
6. 删除任务并重启，任务仍然不存在。
7. 修改设置并重启，设置仍然保留。

## 2026-12-01 实验 2 实现记录

开发分支：`experiment2-sqlite`

回退点：

```text
tag: experiment1-complete
```

新增或改造的文件：

- `Task.java`：增加 Parcelable、截止时间、完成状态、提醒状态和时间戳。
- `TaskDbHelper.java`：建库、建表、索引、示例数据和版本入口。
- `TaskDao.java`：实现 insert、getAll、findById、update、delete 和未完成数量查询。
- `TaskRepository.java`：从内存仓库改为 SQLite Repository。
- `TaskDateUtils.java`：统一截止时间显示格式。
- `AddTaskActivity.java`：保存任务到 SQLite，支持单任务提醒。
- `TaskDetailActivity.java`：通过 Parcelable 接收实体，支持完成状态、提醒、编辑和删除。
- `SettingActivity.java`：增加默认排序并保存到 SharedPreferences。
- `MainActivity.java`：按默认排序读取 SQLite，统计未完成任务。
- `TaskAdapter.java`：展示完成状态和提醒状态。

验证记录：

- 首次启动自动创建 3 条示例任务。
- 新增测试任务后，待完成数量从 3 变为 4。
- 强制停止并重新启动后，新增任务仍然存在。
- 将测试任务标记完成后，待完成数量从 4 变为 3。
- 读取 APP 私有目录数据库，确认 `task` 表、三个索引和四个任务行存在。
- 删除测试任务并重启，任务不再出现。
- 设置默认排序为优先级，重启后选项仍为优先级。
- Lint：0 errors，仅保留 targetSdk 34 提示。
- 最终 APK 版本：2.0（versionCode 2）。
- 最终 APK SHA-256：`BC458E4219188B9F27CEF414EBABF2785FA8E022A7B374A2EB8E6D0989CB9638`。
- 全局提醒开关的首次安装默认值调整为关闭，避免未确认通知权限时显示可提醒。
- 截止时间和优先级排序补齐 created_at ASC 次级条件，与最终数据库设计一致。

录屏辅助：

- `reset-app-data.bat`：清空 APP 测试数据并恢复 SQLite 示例任务。
- `restart-app.bat`：强制停止并重新打开 APP，用于演示重启持久化。
- `docs/11_实验2_OBS录屏操作.md`：OBS Studio 录制说明。

## 环境复现

运行当前实验 1 APP：

```text
run-demo.bat
```

安装到真实手机：

```text
install-on-phone.bat
```

重新构建：

```text
gradlew.bat clean assembleDebug lintDebug
```

## 2026-12-01 环境与版本存档

### Google Chrome

- 官方安装包：`C:\Software\Chrome\googlechromestandaloneenterprise64.msi`
- 安装包来源：Google Chrome Enterprise 官方离线 MSI
- 安装包大小：175,624,192 bytes
- SHA-256：`AA958C31C82A744EBA52E1354BF2D97AE3B413D5ECD14125BDF7DB1B1F44C99B`
- Authenticode：Valid
- 签名主体：Google LLC
- 安装版本：Google Chrome 158.0.8127.89
- 安装路径：`C:\Program Files\Google\Chrome\Application\chrome.exe`

### Git 本地存档

- Git 仓库：`C:\Study\oxford_brookes_university\Smester\3level\IPD\YuLearnTaskApp`
- 默认分支：`main`
- 首次存档提交：`3e68f6a chore: archive experiment 1 project and documentation`
- Git Bundle：`dist/YuLearnTaskApp-history.bundle`
- 个人演示视频不纳入 Git，避免提交私人录像和大体积媒体。

本地 `main` 分支已完成首次推送。

### GitHub 远程仓库

- 仓库名称：`YuLearnAndroid`
- 可见性：Public
- 网页地址：`https://github.com/YuyuhongJackie/YuLearnAndroid`
- SSH 地址：`git@github.com:YuyuhongJackie/YuLearnAndroid.git`
- 默认分支：`main`
- Deploy Key：`Codex Windows`
- Deploy Key 权限：Read/write
- 私钥位置：`C:\Users\12139\.ssh\yulearnandroid_deploy`
- Gradle 根项目名称同步修改为 `YuLearnAndroid`。

首次推送的两个基础提交：

```text
3e68f6a chore: archive experiment 1 project and documentation
78c730f docs: record Chrome and local archive setup
```

## 2026-12-08 实验 3 备份

开发前备份：

- Git 标签：`experiment2-before-experiment3`
- 完整历史：`dist/YuLearnTaskApp-before-experiment3.bundle`
- 源码快照：`dist/YuLearnAndroid-实验2-实验3前备份.zip`
- 实验 3 分支：`experiment3-service-broadcast`
- 回退基线：`0317bd9`（`experiment2-final`）

## 2026-12-08 实验 3 实现记录

新增或改造：

- `TaskService`：自定义 BoundService，内部持有 TaskRepository。
- `TaskService.TaskBinder`：向 Activity 暴露任务 CRUD 和统计方法。
- `BoundTaskActivity`：统一实现 ServiceConnection、绑定、解绑和待执行操作。
- `TaskBroadcastContract`：定义 TASK_DATA_CHANGED action、操作类型和显式广播发送方法。
- `MainActivity`：通过 Binder 渲染列表，注册非导出动态 Receiver 并处理自动刷新。
- `AddTaskActivity`：通过 Binder 新增任务，成功后发送 added 广播。
- `TaskDetailActivity`：通过 Binder 修改和删除任务，发送 completed、updated 或 deleted 广播。
- `SettingActivity`：Android 13 及以上动态申请 POST_NOTIFICATIONS。
- `AndroidManifest.xml`：声明 TaskService 和通知权限。
- 版本升级：3.0（versionCode 3）。

运行验证：

- API 35 模拟器首页显示“Binder 服务已连接”。
- 新增 BinderTask 后首页收到广播，待完成数量从 3 变为 4。
- 标记完成后待完成数量从 4 变为 3。
- 删除后数据库恢复为三条示例任务。
- APP 进入后台后 `dumpsys activity services` 不再存在 TaskService 绑定。
- Android 13 POST_NOTIFICATIONS 系统权限弹窗正常出现并可授权。
- `assembleDebug` 和 `lintDebug` 成功，Lint 为 0 errors。

实验材料：

- `docs/13_实验3_Service与广播报告.md`
- `docs/14_实验3_验收与提交说明.md`
- `docs/15_实验3_AI交互提示词.md`
- `docs/experiment3/binder-communication.png`
- `docs/experiment3/broadcast-refresh-flow.png`

## 2026-12-08 实验 4 备份

- Git 标签：`experiment3-before-experiment4`
- 完整历史：`dist/YuLearnTaskApp-before-experiment4.bundle`
- 精简源码快照：`dist/YuLearnAndroid-实验3-实验4前备份-精简.zip`
- 实验 4 分支：`experiment4-workmanager-integration`
- Git 基线：`80626bc`

## 2026-12-08 实验 4 实现记录

新增：

- `YuLearnApplication`：创建任务提醒通知渠道。
- `TaskReminderScheduler`：唯一 OneTimeWorkRequest、取消和每日同步。
- `TaskReminderWorker`：重新读取任务、设置和权限，在截止时间后 60 秒窗口内发送通知。
- `ReminderSyncWorker`：每日重新同步任务排程。
- `TaskNotificationHelper`：通知内容、通知 ID 和详情页 PendingIntent。
- MainActivity 任务筛选：全部、待完成、已完成。
- SettingActivity 任务文本导出。
- 单任务提醒默认开启，全局提醒默认关闭。
- 设置页增加“测试后台提醒（5 秒）”，使用真实 WorkManager 和通知链路稳定复现后台通知。
- 任务文本导出增加可滚动预览，录屏和验证时可以直接看到导出内容。
- 演示视频统一转封装为 H.264/AAC、1080 × 2400、固定 30 fps MP4。

集成：

- TaskBinder 新增、修改、删除成功后同步 WorkManager。
- 全局提醒和每日检查时间保存后刷新全部排程。
- 旧任务 ID 同步记录用于取消数据库里已不存在任务的旧排程。
- 版本升级为 4.2（versionCode 6）。

验证：

- API 35 后台通知真实发出，通知点击进入 TaskDetailActivity。
- 三条示例任务生成 3 个 ReminderWorker 和 1 个 ReminderSyncWorker。
- 删除全部任务后 ReminderWorker 数量为 0。
- 逾期任务不创建提醒，也不补发通知。
- 空任务、多页面绑定、通知权限、筛选和文本导出均通过。
- `assembleDebug`、`lintDebug` 成功，Lint 为 0 errors。
