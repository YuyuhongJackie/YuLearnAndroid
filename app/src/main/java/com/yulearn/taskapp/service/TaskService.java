package com.yulearn.taskapp.service;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import androidx.annotation.Nullable;

import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.data.TaskRepository;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.work.TaskReminderScheduler;

import java.util.List;

public final class TaskService extends Service {
    private TaskRepository taskRepository;
    private final TaskBinder taskBinder = new TaskBinder();

    @Override
    public void onCreate() {
        super.onCreate();
        taskRepository = TaskRepository.getInstance(this);
        TaskReminderScheduler.rescheduleAll(
                this,
                taskRepository.getAll(SettingsRepository.SORT_DEADLINE)
        );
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
            long taskId = taskRepository.insert(task);
            if (taskId > 0L) {
                TaskReminderScheduler.schedule(
                        TaskService.this,
                        taskRepository.findById(taskId)
                );
            }
            return taskId;
        }

        public boolean updateTask(Task task) {
            boolean updated = taskRepository.update(task);
            if (updated) {
                TaskReminderScheduler.schedule(TaskService.this, task);
            }
            return updated;
        }

        public boolean deleteTask(long taskId) {
            boolean deleted = taskRepository.delete(taskId);
            if (deleted) {
                TaskReminderScheduler.cancel(TaskService.this, taskId);
            }
            return deleted;
        }

        public void refreshReminderSchedules() {
            TaskReminderScheduler.rescheduleAll(
                    TaskService.this,
                    taskRepository.getAll(SettingsRepository.SORT_DEADLINE)
            );
        }
    }
}
