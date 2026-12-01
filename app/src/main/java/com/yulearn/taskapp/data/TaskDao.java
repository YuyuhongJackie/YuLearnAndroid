package com.yulearn.taskapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.yulearn.taskapp.model.Task;

import java.util.ArrayList;
import java.util.List;

public final class TaskDao {
    private static final String[] TASK_COLUMNS = {
            TaskDbHelper.COLUMN_ID,
            TaskDbHelper.COLUMN_TITLE,
            TaskDbHelper.COLUMN_DESCRIPTION,
            TaskDbHelper.COLUMN_PRIORITY,
            TaskDbHelper.COLUMN_DEADLINE_AT,
            TaskDbHelper.COLUMN_COMPLETED,
            TaskDbHelper.COLUMN_REMINDER_ENABLED,
            TaskDbHelper.COLUMN_CREATED_AT,
            TaskDbHelper.COLUMN_UPDATED_AT
    };

    private final TaskDbHelper dbHelper;

    public TaskDao(Context context) {
        dbHelper = TaskDbHelper.getInstance(context);
    }

    public long insert(Task task) {
        long now = System.currentTimeMillis();
        ContentValues values = toValues(task);
        values.put(
                TaskDbHelper.COLUMN_CREATED_AT,
                task.getCreatedAt() > 0L ? task.getCreatedAt() : now
        );
        values.put(TaskDbHelper.COLUMN_UPDATED_AT, now);
        return dbHelper.getWritableDatabase().insert(
                TaskDbHelper.TABLE_TASK,
                null,
                values
        );
    }

    public boolean update(Task task) {
        ContentValues values = toValues(task);
        values.put(TaskDbHelper.COLUMN_UPDATED_AT, System.currentTimeMillis());
        int rows = dbHelper.getWritableDatabase().update(
                TaskDbHelper.TABLE_TASK,
                values,
                TaskDbHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(task.getId())}
        );
        return rows > 0;
    }

    public boolean delete(long taskId) {
        int rows = dbHelper.getWritableDatabase().delete(
                TaskDbHelper.TABLE_TASK,
                TaskDbHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(taskId)}
        );
        return rows > 0;
    }

    public Task findById(long taskId) {
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                TaskDbHelper.TABLE_TASK,
                TASK_COLUMNS,
                TaskDbHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(taskId)},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return readTask(cursor);
            }
            return null;
        }
    }

    public List<Task> getAll(int sortMode) {
        List<Task> tasks = new ArrayList<>();
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                TaskDbHelper.TABLE_TASK,
                TASK_COLUMNS,
                null,
                null,
                null,
                null,
                orderBy(sortMode)
        )) {
            while (cursor.moveToNext()) {
                tasks.add(readTask(cursor));
            }
        }
        return tasks;
    }

    public int countIncomplete() {
        try (Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TaskDbHelper.TABLE_TASK +
                        " WHERE " + TaskDbHelper.COLUMN_COMPLETED + " = 0",
                null
        )) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private ContentValues toValues(Task task) {
        ContentValues values = new ContentValues();
        values.put(TaskDbHelper.COLUMN_TITLE, task.getTitle());
        values.put(TaskDbHelper.COLUMN_DESCRIPTION, task.getDescription());
        values.put(TaskDbHelper.COLUMN_PRIORITY, task.getPriority());
        values.put(TaskDbHelper.COLUMN_DEADLINE_AT, task.getDeadlineAt());
        values.put(TaskDbHelper.COLUMN_COMPLETED, task.isCompleted() ? 1 : 0);
        values.put(
                TaskDbHelper.COLUMN_REMINDER_ENABLED,
                task.isReminderEnabled() ? 1 : 0
        );
        return values;
    }

    private Task readTask(Cursor cursor) {
        return new Task(
                cursor.getLong(cursor.getColumnIndexOrThrow(TaskDbHelper.COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COLUMN_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TaskDbHelper.COLUMN_DESCRIPTION)),
                cursor.getInt(cursor.getColumnIndexOrThrow(TaskDbHelper.COLUMN_PRIORITY)),
                cursor.getLong(cursor.getColumnIndexOrThrow(TaskDbHelper.COLUMN_DEADLINE_AT)),
                cursor.getInt(cursor.getColumnIndexOrThrow(TaskDbHelper.COLUMN_COMPLETED)) == 1,
                cursor.getInt(
                        cursor.getColumnIndexOrThrow(TaskDbHelper.COLUMN_REMINDER_ENABLED)
                ) == 1,
                cursor.getLong(cursor.getColumnIndexOrThrow(TaskDbHelper.COLUMN_CREATED_AT)),
                cursor.getLong(cursor.getColumnIndexOrThrow(TaskDbHelper.COLUMN_UPDATED_AT))
        );
    }

    private String orderBy(int sortMode) {
        if (sortMode == SettingsRepository.SORT_PRIORITY) {
            return TaskDbHelper.COLUMN_COMPLETED + " ASC, " +
                    TaskDbHelper.COLUMN_PRIORITY + " DESC, " +
                    TaskDbHelper.COLUMN_DEADLINE_AT + " ASC, " +
                    TaskDbHelper.COLUMN_CREATED_AT + " ASC, " +
                    TaskDbHelper.COLUMN_ID + " DESC";
        }
        if (sortMode == SettingsRepository.SORT_RECENT) {
            return TaskDbHelper.COLUMN_COMPLETED + " ASC, " +
                    TaskDbHelper.COLUMN_CREATED_AT + " DESC, " +
                    TaskDbHelper.COLUMN_ID + " DESC";
        }
        return TaskDbHelper.COLUMN_COMPLETED + " ASC, " +
                TaskDbHelper.COLUMN_DEADLINE_AT + " ASC, " +
                TaskDbHelper.COLUMN_CREATED_AT + " ASC, " +
                TaskDbHelper.COLUMN_ID + " DESC";
    }
}
