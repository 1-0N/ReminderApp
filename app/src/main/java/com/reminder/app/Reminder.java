package com.reminder.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.Calendar;

/** منطق التذكير: الجدولة، ساعات الهدوء، وإظهار الإشعار. */
public final class Reminder {

    static final String PREFS = "reminder_prefs";
    static final String CHANNEL_ID = "reminder_channel";
    static final String ACTION_ALARM = "com.reminder.app.ALARM";

    private Reminder() {}

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static PendingIntent alarmIntent(Context c) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.setAction(ACTION_ALARM);
        return PendingIntent.getBroadcast(
                c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** يجدول التنبيه القادم بعد المدة المحفوظة. */
    static void schedule(Context c) {
        SharedPreferences p = prefs(c);
        int minutes = p.getInt("hours", 0) * 60 + p.getInt("minutes", 30);
        if (minutes < 1) minutes = 1;
        long at = System.currentTimeMillis() + minutes * 60_000L;

        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = alarmIntent(c);
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            // لا توجد صلاحية المنبّهات الدقيقة: نستخدم جدولة تعمل أثناء وضع توفير الطاقة
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }

    static void cancel(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(alarmIntent(c));
    }

    /** هل الوقت الحالي ضمن ساعات الهدوء؟ (يدعم الفترات التي تعبر منتصف الليل) */
    static boolean isQuietNow(Context c) {
        SharedPreferences p = prefs(c);
        if (!p.getBoolean("quietOn", false)) return false;
        int start = p.getInt("qStart", 22 * 60);
        int end = p.getInt("qEnd", 7 * 60);
        if (start == end) return false;

        Calendar now = Calendar.getInstance();
        int m = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        if (start < end) {
            return m >= start && m < end;
        }
        return m >= start || m < end; // مثال: من 22:00 إلى 07:00
    }

    static void showNotification(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID, "التذكيرات", NotificationManager.IMPORTANCE_HIGH);
        nm.createNotificationChannel(ch);

        String text = prefs(c).getString("text", "");
        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification n = new Notification.Builder(c, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle("تذكير")
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        nm.notify(1, n);
    }
}
