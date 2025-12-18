package com.example.willmate;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FileUtils {

    private static String getTodayFileName() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date()) + ".txt";
    }

    public static void saveLog(Context context, String text) {
        try {
            File dir = new File(context.getFilesDir(), "logs");
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, getTodayFileName());

            FileWriter fw = new FileWriter(file, true);
            String time = new SimpleDateFormat("HH:mm", Locale.getDefault())
                    .format(new Date());

            fw.append(time).append(" - ").append(text).append("\n");
            fw.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String readTodayLog(Context context) {
        try {
            File dir = new File(context.getFilesDir(), "logs");
            File file = new File(dir, getTodayFileName());

            if (!file.exists()) return "(No entries yet)";

            BufferedReader br = new BufferedReader(new FileReader(file));
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }

            br.close();
            return sb.toString();

        } catch (Exception e) {
            return "(Error reading log)";
        }
    }

    public static boolean deleteTodayLog(Context context) {
        File dir = new File(context.getFilesDir(), "logs");
        File file = new File(dir, getTodayFileName());
        return file.exists() && file.delete();
    }
}
