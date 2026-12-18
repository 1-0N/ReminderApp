package com.reminder.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        SharedPreferences p = Reminder.prefs(c);
        if (!p.getBoolean("running", false)) return;

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            if (p.getBoolean("autoBoot", true)) {
                Reminder.schedule(c);
            } else {
                p.edit().putBoolean("running", false).apply();
            }
        } else if (Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            Reminder.schedule(c);
        }
    }
}
