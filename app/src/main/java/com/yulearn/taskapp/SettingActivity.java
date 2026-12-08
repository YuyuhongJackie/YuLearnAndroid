package com.yulearn.taskapp;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.service.TaskService;
import com.yulearn.taskapp.util.TaskTextExporter;
import com.yulearn.taskapp.work.TaskReminderScheduler;

import java.util.List;
import java.util.Locale;

public class SettingActivity extends BoundTaskActivity {
    private static final int REQUEST_NOTIFICATION_PERMISSION = 1001;

    private SwitchCompat reminderSwitch;
    private TextView reminderTimeValue;
    private android.widget.RadioGroup defaultPriorityGroup;
    private android.widget.RadioGroup defaultSortGroup;
    private int reminderMinute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        reminderSwitch = findViewById(R.id.reminderSwitch);
        reminderTimeValue = findViewById(R.id.reminderTimeValue);
        defaultPriorityGroup = findViewById(R.id.defaultPriorityGroup);
        defaultSortGroup = findViewById(R.id.defaultSortGroup);

        reminderSwitch.setChecked(
                SettingsRepository.isReminderEnabled(this)
                        && canSendNotifications()
        );
        reminderSwitch.setOnCheckedChangeListener((button, checked) -> {
            if (checked && !canSendNotifications()) {
                requestNotificationPermission();
            }
        });
        reminderMinute = SettingsRepository.getReminderMinute(this);
        defaultPriorityGroup.check(priorityId(
                SettingsRepository.getDefaultPriority(this)
        ));
        defaultSortGroup.check(sortId(SettingsRepository.getDefaultSort(this)));
        renderReminderTime();

        MaterialButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(view -> finish());

        MaterialButton chooseReminderButton = findViewById(R.id.chooseReminderButton);
        chooseReminderButton.setOnClickListener(view -> showTimePicker());

        MaterialButton saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(view -> saveSettings());

        MaterialButton exportTasksButton = findViewById(R.id.exportTasksButton);
        exportTasksButton.setOnClickListener(view -> exportTasks());

        MaterialButton testReminderButton = findViewById(R.id.testReminderButton);
        testReminderButton.setOnClickListener(view -> testBackgroundReminder());
    }

    @Override
    protected void onTaskServiceConnected(TaskService.TaskBinder binder) {
        // The service is used for schedule refresh and text export.
    }

    private void showTimePicker() {
        int hour = reminderMinute / 60;
        int minute = reminderMinute % 60;

        new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {
                    reminderMinute = selectedHour * 60 + selectedMinute;
                    renderReminderTime();
                },
                hour,
                minute,
                true
        ).show();
    }

    private void renderReminderTime() {
        reminderTimeValue.setText(String.format(
                Locale.CHINA,
                "%02d:%02d",
                reminderMinute / 60,
                reminderMinute % 60
        ));
    }

    private void saveSettings() {
        if (reminderSwitch.isChecked() && !canSendNotifications()) {
            requestNotificationPermission();
            return;
        }
        boolean reminderEnabled = reminderSwitch.isChecked();
        SettingsRepository.save(
                this,
                reminderEnabled,
                reminderMinute,
                selectedPriority(),
                selectedSort()
        );
        runWithTaskService(binder -> {
            binder.refreshReminderSchedules();
            Toast.makeText(
                    this,
                    R.string.settings_saved,
                    Toast.LENGTH_SHORT
            ).show();
            finish();
        });
    }

    private void exportTasks() {
        runWithTaskService(binder -> {
            List<Task> tasks = binder.getAllTasks(
                    SettingsRepository.getDefaultSort(this)
            );
            String exportedText = TaskTextExporter.buildTaskList(this, tasks);
            TextView preview = new TextView(this);
            preview.setText(exportedText);
            preview.setTextIsSelectable(true);
            preview.setTextSize(14);
            preview.setPadding(dp(20), dp(12), dp(20), dp(12));
            preview.setMaxLines(24);

            android.widget.ScrollView scrollView =
                    new android.widget.ScrollView(this);
            scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(360)
            ));
            scrollView.addView(preview);

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.export_preview_title)
                    .setView(scrollView)
                    .setNegativeButton(R.string.close, null)
                    .setPositiveButton(
                            R.string.share,
                            (dialog, which) -> shareTaskText(exportedText)
                    )
                    .show();
        });
    }

    private void shareTaskText(String exportedText) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.export_subject))
                .putExtra(Intent.EXTRA_TEXT, exportedText);
        startActivity(Intent.createChooser(
                shareIntent,
                getString(R.string.export_chooser_title)
        ));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void testBackgroundReminder() {
        if (!canSendNotifications()) {
            requestNotificationPermission();
            return;
        }
        runWithTaskService(binder -> {
            List<Task> tasks = binder.getAllTasks(
                    SettingsRepository.SORT_DEADLINE
            );
            Task testTask = null;
            for (Task task : tasks) {
                if (!task.isCompleted()) {
                    testTask = task;
                    break;
                }
            }
            if (testTask == null) {
                Toast.makeText(
                        this,
                        R.string.test_reminder_no_task,
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            boolean scheduled = TaskReminderScheduler.scheduleTestReminder(
                    this,
                    testTask
            );
            Toast.makeText(
                    this,
                    scheduled
                            ? R.string.test_reminder_scheduled
                            : R.string.test_reminder_failed,
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_NOTIFICATION_PERMISSION) {
            return;
        }
        boolean granted = grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        reminderSwitch.setChecked(granted);
        Toast.makeText(
                this,
                granted
                        ? R.string.notification_permission_granted
                        : R.string.notification_permission_denied,
                Toast.LENGTH_SHORT
        ).show();
    }

    private boolean canSendNotifications() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_NOTIFICATION_PERMISSION
            );
        }
    }

    private int selectedPriority() {
        int checkedId = defaultPriorityGroup.getCheckedRadioButtonId();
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

    private int selectedSort() {
        int checkedId = defaultSortGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.sortPriority) {
            return SettingsRepository.SORT_PRIORITY;
        }
        if (checkedId == R.id.sortRecent) {
            return SettingsRepository.SORT_RECENT;
        }
        return SettingsRepository.SORT_DEADLINE;
    }

    private int sortId(int sortMode) {
        if (sortMode == SettingsRepository.SORT_PRIORITY) {
            return R.id.sortPriority;
        }
        if (sortMode == SettingsRepository.SORT_RECENT) {
            return R.id.sortRecent;
        }
        return R.id.sortDeadline;
    }
}
