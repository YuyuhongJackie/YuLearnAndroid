package com.yulearn.taskapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.service.TaskService;
import com.yulearn.taskapp.ui.TaskAdapter;

import java.util.List;

public class MainActivity extends BoundTaskActivity {
    private TaskAdapter taskAdapter;
    private RecyclerView taskList;
    private View emptyState;
    private TextView taskCount;
    private TextView syncStatus;
    private boolean receiverRegistered;
    private boolean broadcastRefreshReceived;

    private final BroadcastReceiver taskDataReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!TaskBroadcastContract.ACTION_TASK_DATA_CHANGED.equals(intent.getAction())) {
                return;
            }
            broadcastRefreshReceived = true;
            if (getTaskBinder() != null) {
                renderTasks();
            }
            syncStatus.setText(R.string.broadcast_refresh_received);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskList = findViewById(R.id.taskList);
        emptyState = findViewById(R.id.emptyState);
        taskCount = findViewById(R.id.taskCount);
        syncStatus = findViewById(R.id.syncStatus);
        syncStatus.setText(R.string.binder_service_connecting);

        taskAdapter = new TaskAdapter(this::openTaskDetail);
        taskList.setLayoutManager(new LinearLayoutManager(this));
        taskList.setAdapter(taskAdapter);

        ExtendedFloatingActionButton addTaskButton =
                findViewById(R.id.addTaskButton);
        addTaskButton.setOnClickListener(view ->
                startActivity(new Intent(this, AddTaskActivity.class))
        );

        MaterialButton settingsButton = findViewById(R.id.settingsButton);
        settingsButton.setOnClickListener(view ->
                startActivity(new Intent(this, SettingActivity.class))
        );

        registerTaskDataReceiver();
    }

    @Override
    protected void onDestroy() {
        if (receiverRegistered) {
            unregisterReceiver(taskDataReceiver);
            receiverRegistered = false;
        }
        super.onDestroy();
    }

    @Override
    protected void onTaskServiceConnected(TaskService.TaskBinder binder) {
        renderTasks();
        if (!broadcastRefreshReceived) {
            syncStatus.setText(R.string.binder_service_connected);
        }
    }

    private void renderTasks() {
        TaskService.TaskBinder binder = getTaskBinder();
        if (binder == null) {
            return;
        }
        int sortMode = SettingsRepository.getDefaultSort(this);
        List<Task> tasks = binder.getAllTasks(sortMode);
        taskAdapter.submitList(tasks);
        taskCount.setText(getString(
                R.string.task_count,
                binder.countIncompleteTasks()
        ));

        boolean isEmpty = tasks.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        taskList.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void openTaskDetail(Task task) {
        startActivity(TaskDetailActivity.createIntent(this, task));
    }

    private void registerTaskDataReceiver() {
        IntentFilter filter = new IntentFilter(
                TaskBroadcastContract.ACTION_TASK_DATA_CHANGED
        );
        ContextCompat.registerReceiver(
                this,
                taskDataReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
        );
        receiverRegistered = true;
    }
}
