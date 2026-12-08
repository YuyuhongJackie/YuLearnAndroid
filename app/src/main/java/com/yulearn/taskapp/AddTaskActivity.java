package com.yulearn.taskapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.service.TaskService;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends BoundTaskActivity {
    private final Calendar selectedDue = Calendar.getInstance();
    private final SimpleDateFormat formatter =
            new SimpleDateFormat("M月d日 HH:mm", Locale.CHINA);

    private TextInputLayout titleLayout;
    private TextInputEditText titleInput;
    private TextInputEditText descriptionInput;
    private RadioGroup priorityGroup;
    private TextView dueAtValue;
    private SwitchCompat taskReminderSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        selectedDue.add(Calendar.DAY_OF_MONTH, 1);
        selectedDue.set(Calendar.HOUR_OF_DAY, 19);
        selectedDue.set(Calendar.MINUTE, 0);
        selectedDue.set(Calendar.SECOND, 0);
        selectedDue.set(Calendar.MILLISECOND, 0);

        titleLayout = findViewById(R.id.titleLayout);
        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        priorityGroup = findViewById(R.id.priorityGroup);
        dueAtValue = findViewById(R.id.dueAtValue);
        taskReminderSwitch = findViewById(R.id.taskReminderSwitch);

        MaterialButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(view -> finish());

        MaterialButton chooseTimeButton = findViewById(R.id.chooseTimeButton);
        chooseTimeButton.setOnClickListener(view -> showDatePicker());

        MaterialButton cancelButton = findViewById(R.id.cancelButton);
        cancelButton.setOnClickListener(view -> finish());

        MaterialButton saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(view -> saveTask());

        int defaultPriority = SettingsRepository.getDefaultPriority(this);
        priorityGroup.check(priorityId(defaultPriority));
        taskReminderSwitch.setChecked(SettingsRepository.isReminderEnabled(this));
        dueAtValue.setText(formatter.format(selectedDue.getTime()));
    }

    @Override
    protected void onTaskServiceConnected(TaskService.TaskBinder binder) {
        // The service stays ready for the save action.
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
                    dueAtValue.setText(formatter.format(selectedDue.getTime()));
                },
                selectedDue.get(Calendar.HOUR_OF_DAY),
                selectedDue.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void saveTask() {
        String title = valueOf(titleInput);
        if (title.isEmpty()) {
            titleLayout.setError(getString(R.string.title_required));
            titleInput.requestFocus();
            return;
        }
        titleLayout.setError(null);

        Task task = new Task(
                0L,
                title,
                valueOf(descriptionInput),
                selectedPriority(),
                selectedDue.getTimeInMillis(),
                false,
                taskReminderSwitch.isChecked(),
                0L,
                0L
        );
        runWithTaskService(binder -> {
            long insertedId = binder.addTask(task);
            Toast.makeText(
                    this,
                    insertedId > 0L ? R.string.task_saved : R.string.task_save_failed,
                    Toast.LENGTH_SHORT
            ).show();
            if (insertedId <= 0L) {
                return;
            }
            TaskBroadcastContract.sendTaskChanged(
                    this,
                    TaskBroadcastContract.OPERATION_ADDED,
                    insertedId
            );
            finish();
        });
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
