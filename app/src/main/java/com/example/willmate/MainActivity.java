package com.example.willmate;

import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    private static final String NIGHT_PREFS = "night_prefs";
    private static final String KEY_NIGHT_CHOICE = "night_choice";

    TextView logText, todayPlansText;
    EditText planTask;
    Button btnStartTime, btnEndTime, btnAddPlan, btnLogNow, btnDeleteToday;

    String startTime = "";
    String endTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getIntent().getBooleanExtra("FROM_NOTIFICATION", false)) {
            openLogDialog();
        }

        btnStartTime = findViewById(R.id.btnStartTime);
        btnEndTime = findViewById(R.id.btnEndTime);
        planTask = findViewById(R.id.planTask);
        btnAddPlan = findViewById(R.id.btnAddPlan);
        todayPlansText = findViewById(R.id.todayPlansText);
        logText = findViewById(R.id.logText);
        btnLogNow = findViewById(R.id.btnLogNow);
        btnDeleteToday = findViewById(R.id.btnDeleteToday);

        btnStartTime.setOnClickListener(v -> pickTime(true));
        btnEndTime.setOnClickListener(v -> pickTime(false));
        btnAddPlan.setOnClickListener(v -> addPlan());
        btnLogNow.setOnClickListener(v -> openLogDialog());

        btnDeleteToday.setOnClickListener(v -> {
            deleteFile(getTodayFileName());
            logText.setText("(No entries yet)");
            Toast.makeText(this, "Today's log deleted", Toast.LENGTH_SHORT).show();
        });

        loadTodayPlans();
        loadTodayLog();

        scheduleNextReminder(10 * 60 * 1000L); // first reminder
    }

    // ---------- TIME PICKER ----------
    private void pickTime(boolean isStart) {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(
                this,
                (view, hour, minute) -> {
                    String time = String.format("%02d:%02d", hour, minute);
                    if (isStart) {
                        startTime = time;
                        btnStartTime.setText("Start: " + time);
                    } else {
                        endTime = time;
                        btnEndTime.setText("End: " + time);
                    }
                },
                c.get(Calendar.HOUR_OF_DAY),
                c.get(Calendar.MINUTE),
                true
        ).show();
    }

    // ---------- PLANS ----------
    private String getTodayPlanKey() {
        return "plans_" + new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());
    }

    private void addPlan() {
        String task = planTask.getText().toString().trim();
        if (startTime.isEmpty() || endTime.isEmpty() || task.isEmpty()) {
            Toast.makeText(this, "Select start, end time and task", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences(getTodayPlanKey(), MODE_PRIVATE);
        prefs.edit().putString(startTime + "-" + endTime, task).apply();

        startTime = "";
        endTime = "";
        planTask.setText("");
        btnStartTime.setText("Start");
        btnEndTime.setText("End");

        loadTodayPlans();
    }

    private void loadTodayPlans() {
        SharedPreferences prefs = getSharedPreferences(getTodayPlanKey(), MODE_PRIVATE);
        Map<String, ?> all = prefs.getAll();

        if (all.isEmpty()) {
            todayPlansText.setText("No plans for today");
            return;
        }

        List<String> keys = new ArrayList<>(all.keySet());
        Collections.sort(keys);

        StringBuilder sb = new StringBuilder();
        for (String k : keys) {
            sb.append(k.replace("-", "–")).append("  ").append(all.get(k)).append("\n");
        }
        todayPlansText.setText(sb.toString());
    }

    // ---------- LOG ----------
    private void openLogDialog() {
        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle("What are you doing now?");
        EditText input = new EditText(this);
        b.setView(input);

        b.setPositiveButton("Save", (d, w) -> {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) {
                saveLog(text);
                loadTodayLog();
                scheduleNextReminder(10 * 60 * 1000L);
            }
        });

        b.setNegativeButton("Cancel", null);
        b.show();
    }

    private void saveLog(String text) {
        try {
            String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            FileOutputStream fos = openFileOutput(getTodayFileName(), MODE_APPEND);
            fos.write((time + " - " + text + "\n").getBytes());
            fos.close();
        } catch (Exception ignored) {}
    }

    private void loadTodayLog() {
        try {
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(openFileInput(getTodayFileName())));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append("\n");
            logText.setText(sb.toString());
        } catch (Exception e) {
            logText.setText("(No entries yet)");
        }
    }

    private String getTodayFileName() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date()) + ".txt";
    }

    // ---------- REMINDER ----------
    private void scheduleNextReminder(long delayMillis) {
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);

        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (am != null) {
            am.set(
                    AlarmManager.RTC_WAKEUP,
                    System.currentTimeMillis() + delayMillis,
                    pi
            );
        }
    }
}
