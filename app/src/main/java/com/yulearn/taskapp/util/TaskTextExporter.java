package com.yulearn.taskapp.util;

import android.content.Context;

import com.yulearn.taskapp.R;
import com.yulearn.taskapp.model.Task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class TaskTextExporter {
    private TaskTextExporter() {
    }

    public static String buildTaskList(Context context, List<Task> tasks) {
        if (tasks.isEmpty()) {
            return context.getString(R.string.export_empty);
        }
        StringBuilder output = new StringBuilder();
        output.append(context.getString(R.string.export_title))
                .append('\n')
                .append(context.getString(
                        R.string.export_generated_at,
                        new SimpleDateFormat(
                                "yyyy-MM-dd HH:mm",
                                Locale.CHINA
                        ).format(new Date())
                ))
                .append('\n')
                .append(context.getString(R.string.export_summary, tasks.size()))
                .append("\n\n");

        for (Task task : tasks) {
            output.append(task.isCompleted() ? "[x] " : "[ ] ")
                    .append(task.getTitle())
                    .append('\n')
                    .append(context.getString(
                            R.string.export_priority,
                            context.getString(priorityLabel(task.getPriority()))
                    ))
                    .append('\n')
                    .append(context.getString(
                            R.string.export_deadline,
                            TaskDateUtils.format(task.getDeadlineAt())
                    ))
                    .append('\n');
            if (!task.getDescription().isEmpty()) {
                output.append(context.getString(
                        R.string.export_description,
                        task.getDescription()
                )).append('\n');
            }
            output.append('\n');
        }
        return output.toString().trim();
    }

    private static int priorityLabel(int priority) {
        if (priority == Task.PRIORITY_HIGH) {
            return R.string.priority_high;
        }
        if (priority == Task.PRIORITY_LOW) {
            return R.string.priority_low;
        }
        return R.string.priority_medium;
    }
}
