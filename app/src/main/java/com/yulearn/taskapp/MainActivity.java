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
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.service.TaskService;
import com.yulearn.taskapp.ui.TaskAdapter;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BoundTaskActivity {
    private static final int FILTER_ALL = 0;
    private static final int FILTER_PENDING = 1;
    private static final int FILTER_COMPLETED = 2;

    private TaskAdapter taskAdapter;
    private RecyclerView taskList;
    private View emptyState;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private TextView taskCount;
    private TextView syncStatus;
    private ChipGroup taskFilterGroup;
    private int filterMode = FILTER_ALL;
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
        emptyTitle = findViewById(R.id.emptyTitle);
        emptyMessage = findViewById(R.id.emptyMessage);
        taskCount = findViewById(R.id.taskCount);
        syncStatus = findViewById(R.id.syncStatus);
        taskFilterGroup = findViewById(R.id.taskFilterGroup);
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

        taskFilterGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty()
                    ? R.id.filterAll
                    : checkedIds.get(0);
            if (checkedId == R.id.filterPending) {
                filterMode = FILTER_PENDING;
            } else if (checkedId == R.id.filterCompleted) {
                filterMode = FILTER_COMPLETED;
            } else {
                filterMode = FILTER_ALL;
            }
            renderTasks();
        });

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
        List<Task> visibleTasks = filterTasks(tasks);
        taskAdapter.submitList(visibleTasks);
        taskCount.setText(getString(
                R.string.task_count,
                binder.countIncompleteTasks()
        ));

        boolean isEmpty = visibleTasks.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        taskList.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        updateEmptyStateText();
    }

    private void openTaskDetail(Task task) {
        startActivity(TaskDetailActivity.createIntent(this, task));
    }

    private List<Task> filterTasks(List<Task> tasks) {
        if (filterMode == FILTER_ALL) {
            return tasks;
        }
        List<Task> filtered = new ArrayList<>();
        for (Task task : tasks) {
            if (filterMode == FILTER_PENDING && !task.isCompleted()) {
                filtered.add(task);
            } else if (filterMode == FILTER_COMPLETED && task.isCompleted()) {
                filtered.add(task);
            }
        }
        return filtered;
    }

    private void updateEmptyStateText() {
        if (filterMode == FILTER_PENDING) {
            emptyTitle.setText(R.string.empty_pending_title);
            emptyMessage.setText(R.string.empty_pending_message);
        } else if (filterMode == FILTER_COMPLETED) {
            emptyTitle.setText(R.string.empty_completed_title);
            emptyMessage.setText(R.string.empty_completed_message);
        } else {
            emptyTitle.setText(R.string.empty_title);
            emptyMessage.setText(R.string.empty_message);
        }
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
