package com.yulearn.taskapp.notification;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.yulearn.taskapp.R;
import com.yulearn.taskapp.TaskDetailActivity;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.util.TaskDateUtils;

public final class TaskNotificationHelper {
    private static final String CHANNEL_ID = "task_reminders";
    private static final int NOTIFICATION_ID_OFFSET = 1000;

    private TaskNotificationHelper() {
    }

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription(
                context.getString(R.string.notification_channel_description)
        );
        NotificationManager manager = context.getSystemService(
                NotificationManager.class
        );
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    public static boolean canPostNotifications(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    public static void showTaskReminder(Context context, Task task) {
        if (!canPostNotifications(context)) {
            return;
        }
        Intent detailIntent = TaskDetailActivity.createIntent(context, task);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                notificationId(task.getId()),
                detailIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        String deadline = TaskDateUtils.format(task.getDeadlineAt());
        String content = context.getString(
                R.string.notification_content,
                task.getTitle(),
                deadline
        );
        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                context,
                CHANNEL_ID
        )
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.brand_primary))
                .setContentTitle(context.getString(R.string.notification_title))
                .setContentText(content)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content))
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat.from(context).notify(
                notificationId(task.getId()),
                builder.build()
        );
    }

    private static int notificationId(long taskId) {
        return NOTIFICATION_ID_OFFSET + (int) (taskId % 1_000_000L);
    }
}
