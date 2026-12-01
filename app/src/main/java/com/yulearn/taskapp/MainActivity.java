package com.yulearn.taskapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.data.TaskRepository;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.ui.TaskAdapter;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private TaskRepository taskRepository;
    private TaskAdapter taskAdapter;
    private RecyclerView taskList;
    private View emptyState;
    private TextView taskCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskRepository = TaskRepository.getInstance(this);
        taskList = findViewById(R.id.taskList);
        emptyState = findViewById(R.id.emptyState);
        taskCount = findViewById(R.id.taskCount);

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
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderTasks();
    }

    private void renderTasks() {
        int sortMode = SettingsRepository.getDefaultSort(this);
        List<Task> tasks = taskRepository.getAll(sortMode);
        taskAdapter.submitList(tasks);
        taskCount.setText(getString(
                R.string.task_count,
                taskRepository.countIncomplete()
        ));

        boolean isEmpty = tasks.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        taskList.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void openTaskDetail(Task task) {
        startActivity(TaskDetailActivity.createIntent(this, task));
    }
}
