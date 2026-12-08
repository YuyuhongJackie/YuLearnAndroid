package com.yulearn.taskapp;

import android.app.Application;

import com.yulearn.taskapp.notification.TaskNotificationHelper;

public final class YuLearnApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        TaskNotificationHelper.createNotificationChannel(this);
    }
}
