package com.yulearn.taskapp.work;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.data.TaskRepository;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.notification.TaskNotificationHelper;

public final class TaskReminderWorker extends Worker {
    public static final String INPUT_TASK_ID = "input_task_id";
    private static final long DEADLINE_WINDOW_MS = 60_000L;

    public TaskReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters workerParams
    ) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        long taskId = getInputData().getLong(INPUT_TASK_ID, -1L);
        if (taskId <= 0L) {
            return Result.success();
        }
        Context context = getApplicationContext();
        Task task = TaskRepository.getInstance(context).findById(taskId);
        if (!shouldNotify(context, task)) {
            return Result.success();
        }
        long now = System.currentTimeMillis();
        if (now < task.getDeadlineAt()
                || now > task.getDeadlineAt() + DEADLINE_WINDOW_MS) {
            return Result.success();
        }
        TaskNotificationHelper.showTaskReminder(context, task);
        return Result.success();
    }

    private boolean shouldNotify(Context context, Task task) {
        return task != null
                && !task.isCompleted()
                && task.isReminderEnabled()
                && SettingsRepository.isReminderEnabled(context)
                && TaskNotificationHelper.canPostNotifications(context);
    }
}
