# 实验 2：SQLite 与 JDBC 对比

## 1. Task 数据结构

任务实体 `Task` 包含：

| 字段 | 类型 | 含义 |
|---|---|---|
| id | long | SQLite 自增主键 |
| title | String | 任务标题 |
| description | String | 任务内容 |
| priority | int | 0 低、1 中、2 高 |
| deadlineAt | long | 截止时间毫秒值 |
| completed | boolean | 是否完成 |
| reminderEnabled | boolean | 单任务提醒开关 |
| createdAt | long | 创建时间 |
| updatedAt | long | 最近更新时间 |

## 2. SQLite 表结构

```sql
CREATE TABLE task (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    priority INTEGER NOT NULL DEFAULT 1,
    deadline_at INTEGER NOT NULL,
    completed INTEGER NOT NULL DEFAULT 0,
    reminder_enabled INTEGER NOT NULL DEFAULT 1,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);
```

建立的索引：

- `idx_task_completed`
- `idx_task_deadline`
- `idx_task_priority`

## 3. 四层结构中的 SQLite

```text
UI 层
Activity、Adapter、XML 布局
        ↓
业务层
输入校验、完成状态、排序、删除确认
        ↓
数据层
TaskRepository
        ↓
TaskDao
        ↓
TaskDbHelper
        ↓
SQLite 数据库文件 yulearn_tasks.db
```

服务层目前预留 WorkManager 后台提醒能力，不直接负责任务 CRUD。

## 4. SQLite CRUD

| 业务操作 | 数据方法 |
|---|---|
| 新增任务 | `TaskDao.insert(Task)` |
| 查询全部 | `TaskDao.getAll(sortMode)` |
| 按 ID 查询 | `TaskDao.findById(id)` |
| 编辑任务 | `TaskDao.update(Task)` |
| 删除任务 | `TaskDao.delete(id)` |
| 统计未完成 | `TaskDao.countIncomplete()` |

SQLite 数据文件位于 APP 私有目录：

```text
/data/data/com.yulearn.taskapp/databases/yulearn_tasks.db
```

## 5. SharedPreferences 与 SQLite 的分工

SharedPreferences 保存轻量配置：

- 是否开启提醒
- 默认提醒时间
- 新任务默认优先级
- 任务列表默认排序

SQLite 保存结构化业务数据：

- 任务标题和描述
- 截止时间
- 优先级
- 完成状态
- 单任务提醒状态
- 创建时间和更新时间

## 6. SQLite 与 JDBC 的区别

### SQLite

- Android 系统内置，不需要独立数据库服务器。
- 数据库文件位于 APP 私有目录。
- 使用 `SQLiteOpenHelper` 管理建表和版本升级。
- 使用 `SQLiteDatabase`、`Cursor` 和 `ContentValues` 完成 CRUD。
- 适合本地任务、笔记、缓存和离线数据。
- 不需要网络连接，启动和读取速度快。

### JDBC

- JDBC 是 Java 访问数据库的通用接口。
- 通常需要数据库驱动、数据库地址、账号和密码。
- 适合连接 MySQL、PostgreSQL 等远程数据库。
- 需要管理连接生命周期、连接池、网络异常和线程。
- 客户端直接连接远程数据库会暴露数据库地址和凭据，通常不安全。

## 7. 四层职责对比

### SQLite 方案

- UI 层：调用 Repository。
- 业务层：校验标题、确认删除、处理排序。
- 服务层：后台提醒预留。
- 数据层：Repository、DAO、SQLiteOpenHelper 和本地数据库文件。

### 远程 JDBC 方案

- UI 层：调用 Repository 或网络服务。
- 业务层：执行任务规则。
- 服务层：通过后端 API 或连接池访问数据库。
- 数据层：JDBC 驱动连接远程数据库服务器。

## 8. 结论

本项目需要离线可用的个人学习任务，因此使用 Android 内置 SQLite。它不依赖外部服务器，数据保存在 APP 私有目录，生命周期和三表以内的小型数据操作更可控。

JDBC 更适合由后端服务管理远程数据库，不适合 Android 客户端直接保存个人任务。
