package com.yulearn.taskapp.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class TaskDateUtils {
    private TaskDateUtils() {
    }

    public static String format(long timestamp) {
        if (timestamp <= 0L) {
            return "";
        }
        SimpleDateFormat formatter =
                new SimpleDateFormat("M月d日 HH:mm", Locale.CHINA);
        return formatter.format(new Date(timestamp));
    }
}
