package com.reminder.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        if (!Reminder.prefs(c).getBoolean("running", false)) return;

        // خارج ساعات الهدوء فقط يظهر الإشعار
        if (!Reminder.isQuietNow(c)) {
            Reminder.showNotification(c);
        }
        // نعيد الجدولة دائماً ليستمر التذكير بعد انتهاء ساعات الهدوء
        Reminder.schedule(c);
    }
}
