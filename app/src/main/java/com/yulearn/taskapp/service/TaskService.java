package com.yulearn.taskapp.service;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import androidx.annotation.Nullable;

import com.yulearn.taskapp.data.TaskRepository;
import com.yulearn.taskapp.model.Task;

import java.util.List;

public final class TaskService extends Service {
    private TaskRepository taskRepository;
    private final TaskBinder taskBinder = new TaskBinder();

    @Override
    public void onCreate() {
        super.onCreate();
        taskRepository = TaskRepository.getInstance(this);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return taskBinder;
    }

    public final class TaskBinder extends Binder {
        public List<Task> getAllTasks(int sortMode) {
            return taskRepository.getAll(sortMode);
        }

        public Task findTaskById(long taskId) {
            return taskRepository.findById(taskId);
        }

        public int countIncompleteTasks() {
            return taskRepository.countIncomplete();
        }

        public long addTask(Task task) {
            return taskRepository.insert(task);
        }

        public boolean updateTask(Task task) {
            return taskRepository.update(task);
        }

        public boolean deleteTask(long taskId) {
            return taskRepository.delete(taskId);
        }
    }
}
