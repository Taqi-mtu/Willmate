package com.example.willmate;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class PlanUtils {

    // Reads saved plans and returns the task that matches current time
    public static String getCurrentPlannedTask(Context context) {

        SharedPreferences prefs =
                context.getSharedPreferences("plans", Context.MODE_PRIVATE);

        Map<String, ?> allPlans = prefs.getAll();
        if (allPlans.isEmpty()) return null;

        // Keep times sorted
        TreeMap<String, String> sortedPlans = new TreeMap<>();

        for (Map.Entry<String, ?> entry : allPlans.entrySet()) {
            sortedPlans.put(entry.getKey(), entry.getValue().toString());
        }

        // Current time HH:mm
        String now = new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(Calendar.getInstance().getTime());

        String lastTask = null;

        for (String time : sortedPlans.keySet()) {
            if (time.compareTo(now) <= 0) {
                lastTask = sortedPlans.get(time);
            } else {
                break;
            }
        }

        return lastTask;
    }
}
