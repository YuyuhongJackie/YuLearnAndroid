# YuLearn 任务簿

实验 1“需求分析 + 架构设计 + UI 层开发”的可运行 Android 工程。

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
- Intent 和 `putExtra` 显式传参
- 点击事件、Toast、Material AlertDialog
- RadioGroup 单选
- DatePickerDialog 和 TimePickerDialog
- SharedPreferences 保存设置
- WorkManager 依赖

## 打开和运行

1. 使用 Android Studio 打开本目录。
2. Project SDK 选择 JDK 17。
3. 等待 Gradle Sync 完成。
4. 创建 API 35 模拟器，或连接开启 USB 调试的 Android 手机。
5. 点击 Run，选择 `app`。

本机已经准备好命令行构建环境和可直接安装的 APK：

- 双击 `run-demo.bat` 启动模拟器并安装 APP。
- 双击 `install-on-phone.bat` 安装到已连接的安卓手机。
- 直接安装包：`dist/YuLearnTaskApp-实验1.apk`。
- 录屏步骤：`docs/05_启动与录屏说明.md`。

本工程目标版本：

- `compileSdk 35`
- `targetSdk 34`
- `minSdk 24`

## 实验范围

本实验重点是 UI、Activity、Intent 和基础事件。任务数据暂存在内存中，关闭应用进程后会恢复三条示例任务；设置通过 SharedPreferences 保留。SQLite、真实通知和后台提醒属于后续实验。

## 提交材料

- `docs/01_需求分析与分层设计.md`：可直接整理到课前文档。
- `docs/02_实验报告提交稿.md`：实验报告文字。
- `docs/03_录屏操作清单.md`：四个页面的演示顺序。
