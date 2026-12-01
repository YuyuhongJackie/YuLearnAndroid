package com.yulearn.taskapp.ui;

import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.yulearn.taskapp.R;
import com.yulearn.taskapp.model.Task;
import com.yulearn.taskapp.util.TaskDateUtils;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {
    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    private final OnTaskClickListener clickListener;

    public TaskAdapter(OnTaskClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
    }

    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull Task oldItem,
                        @NonNull Task newItem
                ) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull Task oldItem,
                        @NonNull Task newItem
                ) {
                    return oldItem.getTitle().equals(newItem.getTitle())
                            && oldItem.getDescription().equals(newItem.getDescription())
                            && oldItem.getPriority() == newItem.getPriority()
                            && oldItem.getDeadlineAt() == newItem.getDeadlineAt()
                            && oldItem.isCompleted() == newItem.isCompleted()
                            && oldItem.isReminderEnabled() == newItem.isReminderEnabled();
                }
            };

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    final class TaskViewHolder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView description;
        private final TextView dueAt;
        private final TextView priority;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.taskTitle);
            description = itemView.findViewById(R.id.taskDescription);
            dueAt = itemView.findViewById(R.id.taskDueAt);
            priority = itemView.findViewById(R.id.taskPriority);
        }

        void bind(Task task) {
            title.setText(task.getTitle());
            description.setText(task.getDescription());
            String deadline = TaskDateUtils.format(task.getDeadlineAt());
            String schedule = dueAt.getContext().getString(
                    task.isCompleted()
                            ? R.string.task_completed_schedule
                            : R.string.task_schedule,
                    deadline
            );
            if (task.isReminderEnabled()) {
                schedule = dueAt.getContext().getString(
                        R.string.task_reminder_suffix,
                        schedule
                );
            }
            dueAt.setText(schedule);
            int currentFlags = title.getPaintFlags();
            if (task.isCompleted()) {
                title.setPaintFlags(currentFlags | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                title.setPaintFlags(currentFlags & ~Paint.STRIKE_THRU_TEXT_FLAG);
            }
            itemView.setAlpha(task.isCompleted() ? 0.68f : 1f);

            int textColor;
            int backgroundColor;
            int priorityText;

            if (task.getPriority() == Task.PRIORITY_HIGH) {
                textColor = R.color.priority_high_text;
                backgroundColor = R.color.priority_high_bg;
                priorityText = R.string.priority_high;
            } else if (task.getPriority() == Task.PRIORITY_LOW) {
                textColor = R.color.priority_low_text;
                backgroundColor = R.color.priority_low_bg;
                priorityText = R.string.priority_low;
            } else {
                textColor = R.color.priority_medium_text;
                backgroundColor = R.color.priority_medium_bg;
                priorityText = R.string.priority_medium;
            }

            priority.setText(priority.getContext().getString(
                    R.string.priority_label,
                    priority.getContext().getString(priorityText)
            ));
            priority.setTextColor(ContextCompat.getColor(priority.getContext(), textColor));
            priority.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(priority.getContext(), backgroundColor)
            ));

            itemView.setOnClickListener(view -> clickListener.onTaskClick(task));
        }
    }
}
