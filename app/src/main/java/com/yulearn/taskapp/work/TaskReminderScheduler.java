package com.yulearn.taskapp.work;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.notification.TaskNotificationHelper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public final class TaskReminderScheduler {
    private static final String WORK_NAME_PREFIX = "task-reminder-";
    private static final String DAILY_SYNC_WORK_NAME = "daily-reminder-sync";
    private static final String TEST_REMINDER_WORK_NAME = "test-task-reminder";
    private static final String PREFS_NAME = "reminder_scheduler";
    private static final String KEY_SYNCED_TASK_IDS = "synced_task_ids";
    public static final String REMINDER_WORK_TAG = "task-reminder";
    public static final String DAILY_SYNC_WORK_TAG = "daily-reminder-sync";

    private TaskReminderScheduler() {
    }

    public static void schedule(Context context, Task task) {
        if (task == null || !shouldSchedule(context, task)) {
            if (task != null) {
                cancel(context, task.getId());
            }
            return;
        }
        long delay = Math.max(0L, task.getDeadlineAt() - System.currentTimeMillis());
        Data input = new Data.Builder()
                .putLong(TaskReminderWorker.INPUT_TASK_ID, task.getId())
                .build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(
                TaskReminderWorker.class
        )
                .setInputData(input)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .addTag(REMINDER_WORK_TAG)
                .build();
        WorkManager.getInstance(context).enqueueUniqueWork(
                workName(task.getId()),
                ExistingWorkPolicy.REPLACE,
                request
        );
    }

    public static void cancel(Context context, long taskId) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(taskId));
    }

    public static boolean scheduleTestReminder(Context context, Task task) {
        if (task == null || !TaskNotificationHelper.canPostNotifications(context)) {
            return false;
        }
        Data input = new Data.Builder()
                .putLong(TaskReminderWorker.INPUT_TASK_ID, task.getId())
                .putBoolean(TaskReminderWorker.INPUT_TEST_MODE, true)
                .build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(
                TaskReminderWorker.class
        )
                .setInputData(input)
                .setInitialDelay(5, TimeUnit.SECONDS)
                .build();
        WorkManager.getInstance(context).enqueueUniqueWork(
                TEST_REMINDER_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
        );
        return true;
    }

    public static void rescheduleAll(Context context, List<Task> tasks) {
        if (!SettingsRepository.isReminderEnabled(context)
                || !TaskNotificationHelper.canPostNotifications(context)) {
            cancelAll(context);
            return;
        }
        scheduleDailySync(context);
        syncTaskWork(context, tasks);
    }

    public static void syncTaskWork(Context context, List<Task> tasks) {
        if (!SettingsRepository.isReminderEnabled(context)
                || !TaskNotificationHelper.canPostNotifications(context)) {
            cancelAll(context);
            return;
        }
        WorkManager workManager = WorkManager.getInstance(context);
        Set<String> currentTaskIds = new HashSet<>();
        for (Task task : tasks) {
            currentTaskIds.add(String.valueOf(task.getId()));
        }
        Set<String> previousTaskIds = new HashSet<>(
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .getStringSet(KEY_SYNCED_TASK_IDS, Set.of())
        );
        for (String taskId : previousTaskIds) {
            if (!currentTaskIds.contains(taskId)) {
                try {
                    workManager.cancelUniqueWork(workName(Long.parseLong(taskId)));
                } catch (NumberFormatException ignored) {
                    // Ignore a corrupt preference entry and continue syncing valid work.
                }
            }
        }
        for (Task task : tasks) {
            schedule(context, task);
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putStringSet(KEY_SYNCED_TASK_IDS, currentTaskIds)
                .apply();
    }

    public static void cancelAll(Context context) {
        WorkManager workManager = WorkManager.getInstance(context);
        workManager.cancelAllWorkByTag(REMINDER_WORK_TAG);
        workManager.cancelAllWorkByTag(DAILY_SYNC_WORK_TAG);
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_SYNCED_TASK_IDS)
                .apply();
    }

    private static void scheduleDailySync(Context context) {
        int reminderMinute = SettingsRepository.getReminderMinute(context);
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, reminderMinute / 60);
        next.set(Calendar.MINUTE, reminderMinute % 60);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) {
            next.add(Calendar.DAY_OF_MONTH, 1);
        }
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                ReminderSyncWorker.class,
                1,
                TimeUnit.DAYS
        )
                .setInitialDelay(
                        next.getTimeInMillis() - System.currentTimeMillis(),
                        TimeUnit.MILLISECONDS
                )
                .addTag(DAILY_SYNC_WORK_TAG)
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                DAILY_SYNC_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
        );
    }

    private static boolean shouldSchedule(Context context, Task task) {
        return SettingsRepository.isReminderEnabled(context)
                && TaskNotificationHelper.canPostNotifications(context)
                && task.getDeadlineAt() > System.currentTimeMillis()
                && !task.isCompleted()
                && task.isReminderEnabled();
    }

    private static String workName(long taskId) {
        return WORK_NAME_PREFIX + taskId;
    }
}
