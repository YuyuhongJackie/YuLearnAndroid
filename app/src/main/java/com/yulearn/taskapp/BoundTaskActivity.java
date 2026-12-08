package com.yulearn.taskapp;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.yulearn.taskapp.service.TaskService;

import java.util.function.Consumer;

public abstract class BoundTaskActivity extends AppCompatActivity {
    private TaskService.TaskBinder taskBinder;
    private boolean serviceBound;
    private Consumer<TaskService.TaskBinder> pendingServiceAction;

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (!serviceBound || !(service instanceof TaskService.TaskBinder)) {
                return;
            }
            taskBinder = (TaskService.TaskBinder) service;
            onTaskServiceConnected(taskBinder);

            Consumer<TaskService.TaskBinder> pendingAction = pendingServiceAction;
            pendingServiceAction = null;
            if (pendingAction != null) {
                pendingAction.accept(taskBinder);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            taskBinder = null;
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        if (serviceBound) {
            return;
        }
        Intent serviceIntent = new Intent(this, TaskService.class);
        serviceBound = bindService(
                serviceIntent,
                serviceConnection,
                Context.BIND_AUTO_CREATE
        );
        if (!serviceBound) {
            Toast.makeText(this, R.string.task_service_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStop() {
        pendingServiceAction = null;
        taskBinder = null;
        if (serviceBound) {
            unbindService(serviceConnection);
            serviceBound = false;
        }
        super.onStop();
    }

    protected final TaskService.TaskBinder getTaskBinder() {
        return taskBinder;
    }

    protected final void runWithTaskService(
            Consumer<TaskService.TaskBinder> serviceAction
    ) {
        if (taskBinder != null) {
            serviceAction.accept(taskBinder);
            return;
        }
        pendingServiceAction = serviceAction;
        Toast.makeText(
                this,
                R.string.task_service_connecting,
                Toast.LENGTH_SHORT
        ).show();
    }

    protected abstract void onTaskServiceConnected(TaskService.TaskBinder binder);
}
