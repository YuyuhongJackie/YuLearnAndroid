package com.yulearn.taskapp.work;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.data.TaskRepository;

public final class ReminderSyncWorker extends Worker {
    public ReminderSyncWorker(
            @NonNull Context context,
            @NonNull WorkerParameters workerParams
    ) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        TaskReminderScheduler.syncTaskWork(
                context,
                TaskRepository.getInstance(context)
                        .getAll(SettingsRepository.SORT_DEADLINE)
        );
        return Result.success();
    }
}
