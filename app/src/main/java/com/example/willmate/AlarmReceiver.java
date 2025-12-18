package com.example.willmate;

import android.app.*;
import android.content.*;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.text.SimpleDateFormat;
import java.util.*;

public class AlarmReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "willmate_channel";

    @Override
    public void onReceive(Context context, Intent intent) {

        createNotificationChannel(context);

        // 🔴 Cancel existing alarm to prevent stacking
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent cancelPI = PendingIntent.getBroadcast(
                context,
                0,
                new Intent(context, AlarmReceiver.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        if (am != null) {
            am.cancel(cancelPI);
        }

        // 🔹 Open app & auto-open log dialog
        Intent openApp = new Intent(context, MainActivity.class);
        openApp.putExtra("FROM_NOTIFICATION", true);
        openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent openPI = PendingIntent.getActivity(
                context,
                0,
                openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // 🔍 Get current planned task (TODAY only)
        String plannedTask = getCurrentPlannedTask(context);

        String message = (plannedTask != null)
                ? "Planned: " + plannedTask
                : "What are you doing?";

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("Willmate")
                        .setContentText(message)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(openPI);

        NotificationManagerCompat.from(context)
                .notify(1001, builder.build());
    }

    // 🔍 Match CURRENT TIME with TODAY'S planned ranges
    private String getCurrentPlannedTask(Context context) {

        // 🔑 SAME key format as MainActivity
        String todayKey = "plans_" + new SimpleDateFormat(
                "yyyy-MM-dd", Locale.getDefault()
        ).format(new Date());

        SharedPreferences prefs =
                context.getSharedPreferences(todayKey, Context.MODE_PRIVATE);

        Map<String, ?> plans = prefs.getAll();
        if (plans.isEmpty()) return null;

        String nowStr = new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(new Date());

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date now = sdf.parse(nowStr);

            for (String key : plans.keySet()) {
                // key format → HH:mm-HH:mm
                String[] parts = key.split("-");
                if (parts.length != 2) continue;

                Date start = sdf.parse(parts[0]);
                Date end = sdf.parse(parts[1]);

                if (now.equals(start) || (now.after(start) && now.before(end))) {
                    return plans.get(key).toString();
                }
            }
        } catch (Exception ignored) {}

        return null;
    }

    // 🔔 Notification channel
    private void createNotificationChannel(Context context) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Willmate Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Activity reminders");

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
