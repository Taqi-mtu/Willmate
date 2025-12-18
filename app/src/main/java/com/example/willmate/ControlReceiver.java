package com.example.willmate;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class ControlReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        boolean stop = intent.getBooleanExtra("STOP", false);

        SharedPreferences prefs =
                context.getSharedPreferences("prefs", Context.MODE_PRIVATE);

        prefs.edit()
                .putBoolean("enabled", !stop)
                .apply();
    }
}
