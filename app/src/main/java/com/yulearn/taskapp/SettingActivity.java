package com.yulearn.taskapp;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.button.MaterialButton;
import com.yulearn.taskapp.data.SettingsRepository;
import com.yulearn.taskapp.model.Task;

import java.util.Locale;

public class SettingActivity extends AppCompatActivity {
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

        reminderSwitch.setChecked(SettingsRepository.isReminderEnabled(this));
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
        SettingsRepository.save(
                this,
                reminderSwitch.isChecked(),
                reminderMinute,
                selectedPriority(),
                selectedSort()
        );
        Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
        finish();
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
