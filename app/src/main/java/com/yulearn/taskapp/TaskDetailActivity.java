package com.yulearn.taskapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.yulearn.taskapp.data.TaskRepository;
import com.yulearn.taskapp.model.Task;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class TaskDetailActivity extends AppCompatActivity {
    private static final String EXTRA_TASK_ID = "task_id";
    private static final String EXTRA_TASK_TITLE = "task_title";
    private static final String EXTRA_TASK_DESCRIPTION = "task_description";
    private static final String EXTRA_TASK_PRIORITY = "task_priority";
    private static final String EXTRA_TASK_DUE_AT = "task_due_at";

    private final Calendar selectedDue = Calendar.getInstance();
    private final SimpleDateFormat formatter =
            new SimpleDateFormat("M月d日 HH:mm", Locale.CHINA);

    private long taskId;
    private TextInputLayout titleLayout;
    private TextInputEditText titleInput;
    private TextInputEditText descriptionInput;
    private android.widget.RadioGroup priorityGroup;
    private TextView dueAtValue;

    public static Intent createIntent(Context context, Task task) {
        return new Intent(context, TaskDetailActivity.class)
                .putExtra(EXTRA_TASK_ID, task.getId())
                .putExtra(EXTRA_TASK_TITLE, task.getTitle())
                .putExtra(EXTRA_TASK_DESCRIPTION, task.getDescription())
                .putExtra(EXTRA_TASK_PRIORITY, task.getPriority())
                .putExtra(EXTRA_TASK_DUE_AT, task.getDueAt());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        taskId = getIntent().getLongExtra(EXTRA_TASK_ID, -1L);
        if (taskId < 0) {
            Toast.makeText(this, R.string.task_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        titleLayout = findViewById(R.id.titleLayout);
        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        priorityGroup = findViewById(R.id.priorityGroup);
        dueAtValue = findViewById(R.id.dueAtValue);

        loadIntentValues();
        bindActions();
    }

    private void loadIntentValues() {
        Intent intent = getIntent();
        titleInput.setText(intent.getStringExtra(EXTRA_TASK_TITLE));
        descriptionInput.setText(intent.getStringExtra(EXTRA_TASK_DESCRIPTION));
        priorityGroup.check(priorityId(
                intent.getIntExtra(EXTRA_TASK_PRIORITY, Task.PRIORITY_MEDIUM)
        ));

        String dueAt = intent.getStringExtra(EXTRA_TASK_DUE_AT);
        dueAtValue.setText(dueAt);

        try {
            if (dueAt != null) {
                selectedDue.setTime(formatter.parse(dueAt));
            }
        } catch (ParseException ignored) {
            // The text is still shown if a sample task uses a human-readable date.
        }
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
                    dueAtValue.setText(formatter.format(selectedDue.getTime()));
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
                taskId,
                title,
                valueOf(descriptionInput),
                selectedPriority(),
                dueAtValue.getText().toString()
        );
        boolean updated = TaskRepository.getInstance().update(task);
        if (!updated) {
            Toast.makeText(this, R.string.task_missing, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, R.string.task_updated, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    TaskRepository.getInstance().delete(taskId);
                    Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                    finish();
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
