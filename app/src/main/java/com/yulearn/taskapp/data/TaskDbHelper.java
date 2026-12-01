package com.yulearn.taskapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.yulearn.taskapp.model.Task;

import java.util.Calendar;

public final class TaskDbHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "yulearn_tasks.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_TASK = "task";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_PRIORITY = "priority";
    public static final String COLUMN_DEADLINE_AT = "deadline_at";
    public static final String COLUMN_COMPLETED = "completed";
    public static final String COLUMN_REMINDER_ENABLED = "reminder_enabled";
    public static final String COLUMN_CREATED_AT = "created_at";
    public static final String COLUMN_UPDATED_AT = "updated_at";

    private static volatile TaskDbHelper instance;

    private TaskDbHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static TaskDbHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (TaskDbHelper.class) {
                if (instance == null) {
                    instance = new TaskDbHelper(context);
                }
            }
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_TASK + " (" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_TITLE + " TEXT NOT NULL, " +
                        COLUMN_DESCRIPTION + " TEXT NOT NULL DEFAULT '', " +
                        COLUMN_PRIORITY + " INTEGER NOT NULL DEFAULT 1, " +
                        COLUMN_DEADLINE_AT + " INTEGER NOT NULL, " +
                        COLUMN_COMPLETED + " INTEGER NOT NULL DEFAULT 0, " +
                        COLUMN_REMINDER_ENABLED + " INTEGER NOT NULL DEFAULT 1, " +
                        COLUMN_CREATED_AT + " INTEGER NOT NULL, " +
                        COLUMN_UPDATED_AT + " INTEGER NOT NULL" +
                        ")"
        );
        db.execSQL(
                "CREATE INDEX idx_task_completed ON " + TABLE_TASK +
                        "(" + COLUMN_COMPLETED + ")"
        );
        db.execSQL(
                "CREATE INDEX idx_task_deadline ON " + TABLE_TASK +
                        "(" + COLUMN_DEADLINE_AT + ")"
        );
        db.execSQL(
                "CREATE INDEX idx_task_priority ON " + TABLE_TASK +
                        "(" + COLUMN_PRIORITY + ")"
        );
        seedSampleTasks(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the initial schema. Future versions should migrate without data loss.
    }

    private void seedSampleTasks(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        db.beginTransaction();
        try {
            insertSample(
                    db,
                    "整理需求分析笔记",
                    "提炼目标用户、核心价值和必做功能。",
                    Task.PRIORITY_HIGH,
                    deadlineAfterDays(1, 18, 0),
                    now
            );
            insertSample(
                    db,
                    "完成四个页面 UI",
                    "任务首页、新增、详情编辑和设置页。",
                    Task.PRIORITY_MEDIUM,
                    deadlineAfterDays(2, 20, 0),
                    now - 1_000L
            );
            insertSample(
                    db,
                    "录制页面跳转视频",
                    "演示新增任务、查看详情和修改设置。",
                    Task.PRIORITY_LOW,
                    deadlineAfterDays(3, 21, 0),
                    now - 2_000L
            );
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void insertSample(
            SQLiteDatabase db,
            String title,
            String description,
            int priority,
            long deadlineAt,
            long createdAt
    ) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_PRIORITY, priority);
        values.put(COLUMN_DEADLINE_AT, deadlineAt);
        values.put(COLUMN_COMPLETED, 0);
        values.put(COLUMN_REMINDER_ENABLED, 1);
        values.put(COLUMN_CREATED_AT, createdAt);
        values.put(COLUMN_UPDATED_AT, createdAt);
        db.insertOrThrow(TABLE_TASK, null, values);
    }

    private long deadlineAfterDays(int days, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, days);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }
}
