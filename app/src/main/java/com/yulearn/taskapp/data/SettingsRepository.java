package com.yulearn.taskapp.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.yulearn.taskapp.model.Task;

public final class SettingsRepository {
    private static final String PREFS_NAME = "task_settings";
    private static final String KEY_REMINDER_ENABLED = "reminder_enabled";
    private static final String KEY_REMINDER_MINUTE = "reminder_minute";
    private static final String KEY_DEFAULT_PRIORITY = "default_priority";
    private static final String KEY_DEFAULT_SORT = "default_sort";

    public static final int SORT_DEADLINE = 0;
    public static final int SORT_PRIORITY = 1;
    public static final int SORT_RECENT = 2;

    private SettingsRepository() {
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isReminderEnabled(Context context) {
        return preferences(context).getBoolean(KEY_REMINDER_ENABLED, false);
    }

    public static int getReminderMinute(Context context) {
        return preferences(context).getInt(KEY_REMINDER_MINUTE, 19 * 60);
    }

    public static int getDefaultPriority(Context context) {
        return preferences(context).getInt(
                KEY_DEFAULT_PRIORITY,
                Task.PRIORITY_MEDIUM
        );
    }

    public static int getDefaultSort(Context context) {
        int sort = preferences(context).getInt(KEY_DEFAULT_SORT, SORT_DEADLINE);
        if (sort == SORT_PRIORITY || sort == SORT_RECENT) {
            return sort;
        }
        return SORT_DEADLINE;
    }

    public static void save(
            Context context,
            boolean reminderEnabled,
            int reminderMinute,
            int defaultPriority,
            int defaultSort
    ) {
        preferences(context)
                .edit()
                .putBoolean(KEY_REMINDER_ENABLED, reminderEnabled)
                .putInt(KEY_REMINDER_MINUTE, reminderMinute)
                .putInt(KEY_DEFAULT_PRIORITY, defaultPriority)
                .putInt(KEY_DEFAULT_SORT, defaultSort)
                .apply();
    }
}
