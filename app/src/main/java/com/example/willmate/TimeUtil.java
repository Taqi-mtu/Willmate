package com.example.willmate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TimeUtil {

    public static String getCurrentTimeHHMM() {
        return new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(new Date());
    }
}
