package com.somaworld.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.app.Activity;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Calendar;
import java.util.TimeZone;

public class MainActivity extends Activity {
    private static final String PREFS = "soma_prefs";
    private static final String KEY_XP = "xp";
    private static final String KEY_M1 = "m1";
    private static final String KEY_M2 = "m2";
    private static final String KEY_M3 = "m3";
    private static final int XP_PER_LEVEL = 100;

    private int xp = 0;
    private int level = 1;
    private boolean m1, m2, m3;

    private TextView message, levelText, xpText, birthdayText, unlockText;
    private ProgressBar xpBar;
    private Button start, mission1, mission2, mission3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        message = findViewById(R.id.messageText);
        levelText = findViewById(R.id.levelText);
        xpText = findViewById(R.id.xpText);
        xpBar = findViewById(R.id.xpBar);
        birthdayText = findViewById(R.id.birthdayText);
        unlockText = findViewById(R.id.unlockText);
        start = findViewById(R.id.startButton);
        mission1 = findViewById(R.id.mission1);
        mission2 = findViewById(R.id.mission2);
        mission3 = findViewById(R.id.mission3);

        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        xp = prefs.getInt(KEY_XP, 0);
        m1 = prefs.getBoolean(KEY_M1, false);
        m2 = prefs.getBoolean(KEY_M2, false);
        m3 = prefs.getBoolean(KEY_M3, false);
        level = 1 + xp / XP_PER_LEVEL;



        start.setOnClickListener(v -> addXp(50, prefs));

        mission1.setOnClickListener(v -> { if (!m1) { m1 = true; prefs.edit().putBoolean(KEY_M1, true).apply(); addXp(20, prefs); } });
        mission2.setOnClickListener(v -> { if (!m2) { m2 = true; prefs.edit().putBoolean(KEY_M2, true).apply(); addXp(30, prefs); } });
        mission3.setOnClickListener(v -> { if (!m3) { m3 = true; prefs.edit().putBoolean(KEY_M3, true).apply(); addXp(50, prefs); } });

        // Birthday countdown (Cairo)
        Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo"));
        Calendar bday = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo"));
        bday.set(Calendar.MONTH, Calendar.DECEMBER);
        bday.set(Calendar.DAY_OF_MONTH, 25);
        bday.set(Calendar.HOUR_OF_DAY, 0);
        bday.set(Calendar.MINUTE, 0);
        bday.set(Calendar.SECOND, 0);
        if (bday.before(now)) bday.add(Calendar.YEAR, 1);
        long diff = bday.getTimeInMillis() - now.getTimeInMillis();
        long days = diff / (1000 * 60 * 60 * 24);
        birthdayText.setText("🎂 عيد ميلاد سوما بعد " + days + " يوم");

        refresh();
    }

    private void save(SharedPreferences prefs) {
        prefs.edit().putInt(KEY_XP, xp).apply();
    }

    private void addXp(int amount, SharedPreferences prefs) {
        xp += amount;
        int newLevel = 1 + xp / XP_PER_LEVEL;
        if (newLevel > level) {
            level = newLevel;
            message.setText("🎉 مستوى جديد! " + level + " — نسياك هنا في عالم سوما 🌌");
        } else {
            message.setText("أحسنت! +" + amount + " XP ✨");
        }
        save(prefs);
        refresh();
    }

    private void refresh() {
        level = 1 + xp / XP_PER_LEVEL;
        levelText.setText("المستوى " + level);
        int cur = xp % XP_PER_LEVEL;
        xpBar.setProgress(cur);
        xpText.setText(cur + " / " + XP_PER_LEVEL + " XP");

        // Unlock messages based on level
        if (level >= 5) {
            unlockText.setText("🔓 فُتح: تجربة كونية (مستوى 5)");
        } else if (level >= 3) {
            unlockText.setText("🔓 فُتح: مهام إضافية (مستوى 3)");
        } else {
            unlockText.setText("🔒 اكمل مستويات لفتح محتوى جديد");
        }

        // disable completed missions visually
        if (m1) mission1.setText("✅ اقرأ رسالة كونية (مكتمل)");
        if (m2) mission2.setText("✅ شارك لحظة (مكتمل)");
        if (m3) mission3.setText("✅ أكمل 100 XP (مكتمل)");
    }
}
