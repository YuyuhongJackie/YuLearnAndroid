package com.yulearn.taskapp.data;

import android.content.Context;

import com.yulearn.taskapp.model.Task;

import java.util.List;

public final class TaskRepository {
    private static volatile TaskRepository instance;

    private final TaskDao taskDao;

    private TaskRepository(Context context) {
        taskDao = new TaskDao(context.getApplicationContext());
    }

    public static TaskRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (TaskRepository.class) {
                if (instance == null) {
                    instance = new TaskRepository(context);
                }
            }
        }
        return instance;
    }

    public long insert(Task task) {
        return taskDao.insert(task);
    }

    public List<Task> getAll(int sortMode) {
        return taskDao.getAll(sortMode);
    }

    public Task findById(long taskId) {
        return taskDao.findById(taskId);
    }

    public int countIncomplete() {
        return taskDao.countIncomplete();
    }

    public boolean update(Task task) {
        return taskDao.update(task);
    }

    public boolean delete(long taskId) {
        return taskDao.delete(taskId);
    }
}
