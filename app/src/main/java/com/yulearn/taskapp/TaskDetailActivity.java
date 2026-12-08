package com.yulearn.taskapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.service.TaskService;
import com.yulearn.taskapp.util.TaskDateUtils;

import java.util.Calendar;

public class TaskDetailActivity extends BoundTaskActivity {
    private static final String EXTRA_TASK = "extra_task";

    private final Calendar selectedDue = Calendar.getInstance();

    private Task loadedTask;
    private TextInputLayout titleLayout;
    private TextInputEditText titleInput;
    private TextInputEditText descriptionInput;
    private RadioGroup priorityGroup;
    private TextView dueAtValue;
    private SwitchCompat taskCompletedSwitch;
    private SwitchCompat taskReminderSwitch;

    public static Intent createIntent(Context context, Task task) {
        return new Intent(context, TaskDetailActivity.class)
                .putExtra(EXTRA_TASK, task);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        loadedTask = readTaskFromIntent();
        if (loadedTask == null) {
            Toast.makeText(this, R.string.task_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        titleLayout = findViewById(R.id.titleLayout);
        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        priorityGroup = findViewById(R.id.priorityGroup);
        dueAtValue = findViewById(R.id.dueAtValue);
        taskCompletedSwitch = findViewById(R.id.taskCompletedSwitch);
        taskReminderSwitch = findViewById(R.id.taskReminderSwitch);

        loadTaskValues();
        bindActions();
    }

    @Override
    protected void onTaskServiceConnected(TaskService.TaskBinder binder) {
        // The service stays ready for update and delete actions.
    }

    @SuppressWarnings("deprecation")
    private Task readTaskFromIntent() {
        Intent intent = getIntent();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getParcelableExtra(EXTRA_TASK, Task.class);
        }
        return intent.getParcelableExtra(EXTRA_TASK);
    }

    private void loadTaskValues() {
        titleInput.setText(loadedTask.getTitle());
        descriptionInput.setText(loadedTask.getDescription());
        priorityGroup.check(priorityId(loadedTask.getPriority()));
        taskCompletedSwitch.setChecked(loadedTask.isCompleted());
        taskReminderSwitch.setChecked(loadedTask.isReminderEnabled());

        if (loadedTask.getDeadlineAt() > 0L) {
            selectedDue.setTimeInMillis(loadedTask.getDeadlineAt());
        }
        dueAtValue.setText(TaskDateUtils.format(selectedDue.getTimeInMillis()));
    }

    private void bindActions() {
        MaterialButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(view -> finish());

        MaterialButton chooseTimeButton = findViewById(R.id.chooseTimeButton);
        chooseTimeButton.setOnClickListener(view -> showDatePicker());

        MaterialButton saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(view -> saveChanges());

        MaterialButton deleteButton = findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(view -> confirmDelete());
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDue.set(Calendar.YEAR, year);
                    selectedDue.set(Calendar.MONTH, month);
                    selectedDue.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    showTimePicker();
                },
                selectedDue.get(Calendar.YEAR),
                selectedDue.get(Calendar.MONTH),
                selectedDue.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    private void showTimePicker() {
        new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedDue.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDue.set(Calendar.MINUTE, minute);
                    selectedDue.set(Calendar.SECOND, 0);
                    selectedDue.set(Calendar.MILLISECOND, 0);
                    dueAtValue.setText(TaskDateUtils.format(
                            selectedDue.getTimeInMillis()
                    ));
                },
                selectedDue.get(Calendar.HOUR_OF_DAY),
                selectedDue.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void saveChanges() {
        String title = valueOf(titleInput);
        if (title.isEmpty()) {
            titleLayout.setError(getString(R.string.title_required));
            titleInput.requestFocus();
            return;
        }
        titleLayout.setError(null);

        Task task = new Task(
                loadedTask.getId(),
                title,
                valueOf(descriptionInput),
                selectedPriority(),
                selectedDue.getTimeInMillis(),
                taskCompletedSwitch.isChecked(),
                taskReminderSwitch.isChecked(),
                loadedTask.getCreatedAt(),
                loadedTask.getUpdatedAt()
        );
        runWithTaskService(binder -> {
            boolean updated = binder.updateTask(task);
            if (!updated) {
                Toast.makeText(
                        this,
                        R.string.task_update_failed,
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String operation = !loadedTask.isCompleted()
                    && task.isCompleted()
                    ? TaskBroadcastContract.OPERATION_COMPLETED
                    : TaskBroadcastContract.OPERATION_UPDATED;
            TaskBroadcastContract.sendTaskChanged(
                    this,
                    operation,
                    task.getId()
            );
            Toast.makeText(this, R.string.task_updated, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    runWithTaskService(binder -> {
                        boolean deleted = binder.deleteTask(loadedTask.getId());
                        Toast.makeText(
                                this,
                                deleted
                                        ? R.string.task_deleted
                                        : R.string.task_delete_failed,
                                Toast.LENGTH_SHORT
                        ).show();
                        if (!deleted) {
                            return;
                        }
                        TaskBroadcastContract.sendTaskChanged(
                                this,
                                TaskBroadcastContract.OPERATION_DELETED,
                                loadedTask.getId()
                        );
                        finish();
                    });
                })
                .show();
    }

    private int selectedPriority() {
        int checkedId = priorityGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.priorityHigh) {
            return Task.PRIORITY_HIGH;
        }
        if (checkedId == R.id.priorityLow) {
            return Task.PRIORITY_LOW;
        }
        return Task.PRIORITY_MEDIUM;
    }

    private int priorityId(int priority) {
        if (priority == Task.PRIORITY_HIGH) {
            return R.id.priorityHigh;
        }
        if (priority == Task.PRIORITY_LOW) {
            return R.id.priorityLow;
        }
        return R.id.priorityMedium;
    }

    private String valueOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
