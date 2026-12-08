# YuLearnAndroid

包含实验 1 至实验 4 的可运行 Android 工程：UI、SQLite、BoundService、自定义广播和 WorkManager 后台提醒。

## 页面

- `MainActivity`：任务首页和 RecyclerView 任务列表
- `AddTaskActivity`：新增任务
- `TaskDetailActivity`：任务详情与编辑
- `SettingActivity`：提醒和默认优先级设置

页面跳转：

```text
MainActivity
├── AddTaskActivity
├── TaskDetailActivity
└── SettingActivity
```

## 技术点

- Java + XML
- ConstraintLayout、LinearLayout、RecyclerView
- Parcelable Task 实体和 Intent 显式传参
- 点击事件、Toast、Material AlertDialog
- RadioGroup 单选
- DatePickerDialog 和 TimePickerDialog
- SharedPreferences 保存设置
- SQLiteOpenHelper 建库、建表和版本管理
- TaskDao 增、删、改、查
- SQLite 数据持久化
- TaskService 自定义 BoundService 和 Local Binder
- ServiceConnection、IBinder 和绑定生命周期管理
- 应用内自定义广播、动态 Receiver 和列表自动刷新
- Android 13 POST_NOTIFICATIONS 动态权限
- WorkManager OneTimeWorkRequest 后台到期提醒
- PeriodicWorkRequest 每日提醒排程同步
- 通知渠道、PendingIntent 和通知点击进入详情
- 设置页 5 秒测试后台提醒，便于稳定录屏
- 任务全部/待完成/已完成筛选
- 任务文本导出和系统分享

## 打开和运行

1. 使用 Android Studio 打开本目录。
2. Project SDK 选择 JDK 17。
3. 等待 Gradle Sync 完成。
4. 创建 API 35 模拟器，或连接开启 USB 调试的 Android 手机。
5. 点击 Run，选择 `app`。

本机已经准备好命令行构建环境和可直接安装的 APK：

- 双击 `run-demo.bat` 启动模拟器并安装 APP。
- 双击 `install-on-phone.bat` 安装到已连接的安卓手机。
- 双击 `reset-app-data.bat` 清空实验数据并恢复三条示例任务。
- 双击 `restart-app.bat` 强制停止并重新打开 APP，用于验证持久化。
- 实验 2 安装包生成后位于 `dist/YuLearnAndroid-实验2.apk`。
- 录屏步骤：`docs/05_启动与录屏说明.md`。

本工程目标版本：

- `compileSdk 35`
- `targetSdk 34`
- `minSdk 24`

## 实验范围

任务数据保存在 SQLite 数据库 `yulearn_tasks.db`，关闭并重新打开 APP 后仍然存在。Activity 只通过 TaskService 暴露的 TaskBinder 访问任务数据。任务变更后发送应用内显式广播，首页接收并自动刷新。提醒、默认优先级和默认排序通过 SharedPreferences 保存。

WorkManager 会在截止时间附近发送一次任务通知；超过 60 秒执行窗口、任务已完成、提醒关闭或没有通知权限时不补发。

## 提交材料

- `docs/01_需求分析与分层设计.md`：可直接整理到课前文档。
- `docs/02_实验报告提交稿.md`：实验报告文字。
- `docs/03_录屏操作清单.md`：四个页面的演示顺序。
- `docs/08_实验2_SQLite与JDBC对比.md`：实验 2 数据库与 JDBC 对比说明。
- `docs/09_实验2_验收与录屏清单.md`：实验 2 持久化和 CRUD 验收流程。
- `docs/11_实验2_OBS录屏操作.md`：OBS Studio 的场景、声音和录制步骤。
- `docs/13_实验3_Service与广播报告.md`：Binder 与广播实现报告。
- `docs/14_实验3_验收与提交说明.md`：实验 3 截图、解释文字和提交方式。
- `docs/15_实验3_AI交互提示词.md`：实验 3 课前 AI 交互设计记录。
- `docs/17_实验3_两个录屏演示提示.md`：Binder 和广播两段录屏的操作与讲解提示。
- `docs/18_实验4_AI交互提示词.md`：实验 4 后台提醒设计过程。
- `docs/19_APP使用说明.md`：最终 APP 操作说明。
- `docs/20_实验4_后台任务与整体联调报告.md`：最终架构、WorkManager 和联调报告。
- `docs/21_实验4_构建与验收记录.md`：构建、通知和边界测试记录。
- `docs/22_实验4_录屏与提交说明.md`：实验 4 录屏和提交清单。
