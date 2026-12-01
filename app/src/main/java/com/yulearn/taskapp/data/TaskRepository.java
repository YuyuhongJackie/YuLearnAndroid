package com.yulearn.taskapp.data;

import com.yulearn.taskapp.model.Task;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public final class TaskRepository {
    private static final TaskRepository INSTANCE = new TaskRepository();

    private final List<Task> tasks = new ArrayList<>();
    private long nextId = 4L;

    private TaskRepository() {
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        tomorrow.set(Calendar.HOUR_OF_DAY, 18);
        tomorrow.set(Calendar.MINUTE, 0);

        Calendar dayAfterTomorrow = (Calendar) tomorrow.clone();
        dayAfterTomorrow.add(Calendar.DAY_OF_MONTH, 1);
        dayAfterTomorrow.set(Calendar.HOUR_OF_DAY, 20);

        SimpleDateFormat formatter =
                new SimpleDateFormat("M月d日 HH:mm", Locale.CHINA);

        tasks.add(new Task(
                1L,
                "整理需求分析笔记",
                "提炼目标用户、核心价值和必做功能。",
                Task.PRIORITY_HIGH,
                formatter.format(tomorrow.getTime())
        ));
        tasks.add(new Task(
                2L,
                "完成四个页面 UI",
                "任务首页、新增、详情编辑和设置页。",
                Task.PRIORITY_MEDIUM,
                formatter.format(dayAfterTomorrow.getTime())
        ));
        tasks.add(new Task(
                3L,
                "录制页面跳转视频",
                "演示新增任务、查看详情和修改设置。",
                Task.PRIORITY_LOW,
                "本周五 21:00"
        ));
    }

    public static TaskRepository getInstance() {
        return INSTANCE;
    }

    public synchronized List<Task> getAll() {
        return new ArrayList<>(tasks);
    }

    public synchronized Task findById(long id) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        return null;
    }

    public synchronized void add(Task task) {
        tasks.add(0, task);
    }

    public synchronized long nextId() {
        return nextId++;
    }

    public synchronized boolean update(Task updatedTask) {
        for (int index = 0; index < tasks.size(); index++) {
            if (tasks.get(index).getId() == updatedTask.getId()) {
                tasks.set(index, updatedTask);
                return true;
            }
        }
        return false;
    }

    public synchronized boolean delete(long id) {
        for (int index = 0; index < tasks.size(); index++) {
            if (tasks.get(index).getId() == id) {
                tasks.remove(index);
                return true;
            }
        }
        return false;
    }
}
