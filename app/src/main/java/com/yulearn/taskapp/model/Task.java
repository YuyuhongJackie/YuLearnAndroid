package com.yulearn.taskapp.model;

public final class Task {
    public static final int PRIORITY_LOW = 0;
    public static final int PRIORITY_MEDIUM = 1;
    public static final int PRIORITY_HIGH = 2;

    private final long id;
    private final String title;
    private final String description;
    private final int priority;
    private final String dueAt;

    public Task(long id, String title, String description, int priority, String dueAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueAt = dueAt;
    }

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

    public String getDueAt() {
        return dueAt;
    }
}
