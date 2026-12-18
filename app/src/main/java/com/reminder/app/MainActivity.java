package com.reminder.app;

import android.Manifest;
import android.app.Activity;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private SharedPreferences p;
    private EditText txt, eHours, eMinutes;
    private Switch swQuiet;
    private Button btnQStart, btnQEnd, btnStart, btnStop;
    private CheckBox chkBoot;
    private TextView status;
    private int qStart, qEnd;

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView label(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(16);
        t.setPadding(0, dp(14), 0, dp(4));
        return t;
    }

    private TextView small(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(16);
        t.setPadding(dp(8), 0, dp(8), 0);
        return t;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private EditText numField(int value) {
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2)});
        e.setGravity(Gravity.CENTER);
        e.setText(String.valueOf(value));
        e.setLayoutParams(new LinearLayout.LayoutParams(dp(70), WRAP));
        return e;
    }

    private static String fmt(int minutesOfDay) {
        return String.format(Locale.US, "%02d:%02d", minutesOfDay / 60, minutesOfDay % 60);
    }

    private static int num(EditText e) {
        try {
            return Integer.parseInt(e.getText().toString().trim());
        } catch (Exception ex) {
            return 0;
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("منبّه الإشعارات");
        p = Reminder.prefs(this);
        qStart = p.getInt("qStart", 22 * 60);
        qEnd = p.getInt("qEnd", 7 * 60);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        ScrollView sv = new ScrollView(this);
        sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(16), dp(20), dp(24));
        sv.addView(root, new ViewGroup.LayoutParams(MATCH, WRAP));

        // --- نص الإشعار
        root.addView(label("نص الإشعار:"));
        txt = new EditText(this);
        txt.setMinLines(3);
        txt.setGravity(Gravity.TOP | Gravity.START);
        txt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        txt.setText(p.getString("text", ""));
        root.addView(txt, new LinearLayout.LayoutParams(MATCH, WRAP));

        // --- التكرار
        root.addView(label("التكرار كل:"));
        LinearLayout r1 = row();
        eHours = numField(p.getInt("hours", 0));
        eMinutes = numField(p.getInt("minutes", 30));
        r1.addView(eHours);
        r1.addView(small("ساعة"));
        r1.addView(eMinutes);
        r1.addView(small("دقيقة"));
        root.addView(r1);

        // --- ساعات الهدوء (الميزة الجديدة)
        View sep = new View(this);
        sep.setBackgroundColor(0x33000000);
        LinearLayout.LayoutParams sepLp = new LinearLayout.LayoutParams(MATCH, dp(1));
        sepLp.topMargin = dp(20);
        sepLp.bottomMargin = dp(8);
        root.addView(sep, sepLp);

        swQuiet = new Switch(this);
        swQuiet.setText("ساعات الهدوء (عدم إظهار الإشعارات)");
        swQuiet.setTextSize(16);
        swQuiet.setChecked(p.getBoolean("quietOn", false));
        root.addView(swQuiet, new LinearLayout.LayoutParams(MATCH, WRAP));

        TextView hint = new TextView(this);
        hint.setText("لن يظهر أي إشعار خلال هذه الفترة، ويعود التذكير تلقائياً بعد انتهائها.");
        hint.setTextSize(13);
        hint.setTextColor(0xFF666666);
        hint.setPadding(0, dp(4), 0, dp(8));
        root.addView(hint);

        LinearLayout r2 = row();
        btnQStart = new Button(this);
        btnQEnd = new Button(this);
        r2.addView(small("من"));
        r2.addView(btnQStart);
        r2.addView(small("إلى"));
        r2.addView(btnQEnd);
        root.addView(r2);

        // --- التشغيل مع إقلاع الهاتف
        chkBoot = new CheckBox(this);
        chkBoot.setText("التشغيل مع إقلاع الهاتف");
        chkBoot.setTextSize(16);
        chkBoot.setChecked(p.getBoolean("autoBoot", true));
        LinearLayout.LayoutParams bootLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        bootLp.topMargin = dp(16);
        root.addView(chkBoot, bootLp);

        // --- الأزرار
        LinearLayout r3 = row();
        btnStart = new Button(this);
        btnStart.setText("ابدأ");
        btnStop = new Button(this);
        btnStop.setText("إيقاف");
        r3.addView(btnStart, new LinearLayout.LayoutParams(0, dp(52), 1f));
        r3.addView(btnStop, new LinearLayout.LayoutParams(0, dp(52), 1f));
        LinearLayout.LayoutParams r3Lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        r3Lp.topMargin = dp(12);
        root.addView(r3, r3Lp);

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, dp(16), 0, 0);
        root.addView(status);

        // --- المستمعات (بعد ضبط القيم الأولية)
        swQuiet.setOnCheckedChangeListener((v, on) -> {
            p.edit().putBoolean("quietOn", on).apply();
            refresh();
        });
        btnQStart.setOnClickListener(v -> pickTime(true));
        btnQEnd.setOnClickListener(v -> pickTime(false));
        chkBoot.setOnCheckedChangeListener((v, on) ->
                p.edit().putBoolean("autoBoot", on).apply());
        btnStart.setOnClickListener(v -> start());
        btnStop.setOnClickListener(v -> stop());

        setContentView(sv);
        refresh();
    }

    private void pickTime(boolean isStart) {
        int cur = isStart ? qStart : qEnd;
        new TimePickerDialog(this, (view, h, m) -> {
            int val = h * 60 + m;
            if (isStart) qStart = val; else qEnd = val;
            p.edit().putInt("qStart", qStart).putInt("qEnd", qEnd).apply();
            refresh();
        }, cur / 60, cur % 60, true).show();
    }

    private void start() {
        String t = txt.getText().toString().trim();
        int h = num(eHours);
        int m = num(eMinutes);
        int total = h * 60 + m;
        if (t.isEmpty()) {
            Toast.makeText(this, "اكتب نص الإشعار أولاً", Toast.LENGTH_SHORT).show();
            return;
        }
        if (total < 1) {
            Toast.makeText(this, "اختر مدة دقيقة واحدة على الأقل", Toast.LENGTH_SHORT).show();
            return;
        }
        p.edit()
                .putString("text", t)
                .putInt("hours", h)
                .putInt("minutes", m)
                .putBoolean("running", true)
                .apply();
        Reminder.schedule(this);
        Toast.makeText(this, "تم التشغيل: سيتكرر الإشعار كل " + total + " دقيقة",
                Toast.LENGTH_LONG).show();
        refresh();
    }

    private void stop() {
        p.edit().putBoolean("running", false).apply();
        Reminder.cancel(this);
        refresh();
    }

    private void refresh() {
        boolean running = p.getBoolean("running", false);
        boolean quiet = swQuiet.isChecked();

        btnQStart.setText(fmt(qStart));
        btnQEnd.setText(fmt(qEnd));
        btnQStart.setEnabled(quiet);
        btnQEnd.setEnabled(quiet);

        txt.setEnabled(!running);
        eHours.setEnabled(!running);
        eMinutes.setEnabled(!running);
        btnStart.setEnabled(!running);
        btnStop.setEnabled(running);

        if (running) {
            int total = p.getInt("hours", 0) * 60 + p.getInt("minutes", 30);
            String s = "يعمل: كل " + total + " دقيقة";
            if (quiet) {
                s += "\nلا إشعارات من " + fmt(qStart) + " إلى " + fmt(qEnd);
            }
            status.setText(s);
        } else {
            status.setText("متوقف");
        }
    }
}
