package com.yulearn.taskapp.model;

import android.os.Parcel;
import android.os.Parcelable;

public final class Task implements Parcelable {
    public static final int PRIORITY_LOW = 0;
    public static final int PRIORITY_MEDIUM = 1;
    public static final int PRIORITY_HIGH = 2;

    private final long id;
    private final String title;
    private final String description;
    private final int priority;
    private final long deadlineAt;
    private final boolean completed;
    private final boolean reminderEnabled;
    private final long createdAt;
    private final long updatedAt;

    public Task(
            long id,
            String title,
            String description,
            int priority,
            long deadlineAt,
            boolean completed,
            boolean reminderEnabled,
            long createdAt,
            long updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.deadlineAt = deadlineAt;
        this.completed = completed;
        this.reminderEnabled = reminderEnabled;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    protected Task(Parcel in) {
        id = in.readLong();
        title = in.readString();
        description = in.readString();
        priority = in.readInt();
        deadlineAt = in.readLong();
        completed = in.readByte() != 0;
        reminderEnabled = in.readByte() != 0;
        createdAt = in.readLong();
        updatedAt = in.readLong();
    }

    public static final Creator<Task> CREATOR = new Creator<>() {
        @Override
        public Task createFromParcel(Parcel in) {
            return new Task(in);
        }

        @Override
        public Task[] newArray(int size) {
            return new Task[size];
        }
    };

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    public long getDeadlineAt() {
        return deadlineAt;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isReminderEnabled() {
        return reminderEnabled;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeInt(priority);
        dest.writeLong(deadlineAt);
        dest.writeByte((byte) (completed ? 1 : 0));
        dest.writeByte((byte) (reminderEnabled ? 1 : 0));
        dest.writeLong(createdAt);
        dest.writeLong(updatedAt);
    }
}
