package com.yulearn.taskapp;

import android.content.Context;
import android.content.Intent;

public final class TaskBroadcastContract {
    public static final String ACTION_TASK_DATA_CHANGED =
            "com.yulearn.taskapp.action.TASK_DATA_CHANGED";
    public static final String EXTRA_OPERATION = "extra_operation";
    public static final String EXTRA_TASK_ID = "extra_task_id";

    public static final String OPERATION_ADDED = "added";
    public static final String OPERATION_UPDATED = "updated";
    public static final String OPERATION_COMPLETED = "completed";
    public static final String OPERATION_DELETED = "deleted";

    private TaskBroadcastContract() {
    }

    public static void sendTaskChanged(
            Context context,
            String operation,
            long taskId
    ) {
        Intent intent = new Intent(ACTION_TASK_DATA_CHANGED)
                .setPackage(context.getPackageName())
                .putExtra(EXTRA_OPERATION, operation)
                .putExtra(EXTRA_TASK_ID, taskId);
        context.sendBroadcast(intent);
    }
}
