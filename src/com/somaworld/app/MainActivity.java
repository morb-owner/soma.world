package com.somaworld.app;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends Activity {

    private static final String PREFS = "soma_world_prefs";
    private static final String KEY_XP = "xp";
    private static final String KEY_LEVEL = "level";
    private static final String KEY_COINS = "coins";
    private static final String KEY_UNLOCKED_SKINS = "unlocked_skins";
    private static final String KEY_CURRENT_SKIN = "current_skin";
    private static final int XP_PER_LEVEL = 100;
    private static final int BIRTH_DAY = 10;
    private static final int BIRTH_MONTH = Calendar.JANUARY;
    private static final int BIRTH_YEAR = 2014;

    private static final int[] SKIN_COLORS = {
            Color.parseColor("#7C4DFF"),
            Color.parseColor("#00E5FF"),
            Color.parseColor("#FF4081"),
            Color.parseColor("#FFD700"),
            Color.parseColor("#00FF88"),
    };

    private static final String[] DEV_MESSAGES = {
            "أنا أحبك جداً يا سوما 🌚♥",
            "أنت أغلى كوكب في قلبي يا سوما ✨",
            "سوما، أنت نجمتي المفضلة 🌟♥",
            "كل مستوى تصل إليه يفخر بي يا سوما 👑",
            "أنا فخور بك يا سوما جداً 🌚♥",
            "أنت نور حياتي يا سوما 🌙♥",
            "سوما، أنت أجمل هدية في حياتي 🎁♥",
    };

    private TextView titleText, countdownLabel, countdownText, ageLabel, ageText,
            birthdayDateText, levelText, coinsText, xpText, devMessageText, statusText;
    private ProgressBar xpBar;
    private Button missionButton, dailyButton, skinButton;
    private FrameLayout gameCard;
    private LinearLayout cardContent, skinsPanel;

    private int xp = 0, level = 1, coins = 0;
    private int currentSkin = 0;
    private boolean[] unlockedSkins = new boolean[SKIN_COLORS.length];

    private final Handler timerHandler = new Handler();
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        titleText = findViewById(R.id.titleText);
        gameCard = findViewById(R.id.gameCard);
        cardContent = findViewById(R.id.cardContent);
        skinsPanel = findViewById(R.id.skinsPanel);
        countdownLabel = findViewById(R.id.countdownLabel);
        countdownText = findViewById(R.id.countdownText);
        ageLabel = findViewById(R.id.ageLabel);
        ageText = findViewById(R.id.ageText);
        birthdayDateText = findViewById(R.id.birthdayDateText);
        levelText = findViewById(R.id.levelText);
        coinsText = findViewById(R.id.coinsText);
        xpText = findViewById(R.id.xpText);
        xpBar = findViewById(R.id.xpBar);
        devMessageText = findViewById(R.id.devMessageText);
        statusText = findViewById(R.id.statusText);
        missionButton = findViewById(R.id.missionButton);
        dailyButton = findViewById(R.id.dailyButton);
        skinButton = findViewById(R.id.skinButton);

        loadData();

        birthdayDateText.setText(String.format(Locale.getDefault(), "تاريخ الميلاد: %d/%d/%d", BIRTH_DAY, BIRTH_MONTH + 1, BIRTH_YEAR));

        applySkin(currentSkin);

        setupCard3DEffect();

        refreshUI();

        startBirthdayCountdown();
        startAgeUpdate();

        missionButton.setOnClickListener(v -> completeMission());
        dailyButton.setOnClickListener(v -> claimDailyReward());
        skinButton.setOnClickListener(v -> toggleSkinsPanel());
    }

    private void loadData() {
        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        xp = prefs.getInt(KEY_XP, 0);
        level = prefs.getInt(KEY_LEVEL, 1);
        coins = prefs.getInt(KEY_COINS, 0);
        currentSkin = prefs.getInt(KEY_CURRENT_SKIN, 0);

        String skinsStr = prefs.getString(KEY_UNLOCKED_SKINS, "10000");
        for (int i = 0; i < SKIN_COLORS.length; i++) {
            unlockedSkins[i] = skinsStr.length() > i && skinsStr.charAt(i) == '1';
        }
        if (level >= 3) unlockedSkins[1] = true;
        if (level >= 5) unlockedSkins[2] = true;
        if (level >= 7) unlockedSkins[3] = true;
        if (level >= 10) unlockedSkins[4] = true;
    }

    private void saveData() {
        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_XP, xp);
        editor.putInt(KEY_LEVEL, level);
        editor.putInt(KEY_COINS, coins);
        editor.putInt(KEY_CURRENT_SKIN, currentSkin);
        StringBuilder sb = new StringBuilder();
        for (boolean b : unlockedSkins) sb.append(b ? '1' : '0');
        editor.putString(KEY_UNLOCKED_SKINS, sb.toString());
        editor.apply();
    }

    private void applySkin(int skinIndex) {
        int color = SKIN_COLORS[skinIndex];
        cardContent.setBackgroundColor(color);
        xpBar.setProgressTintList(ColorStateList.valueOf(color));
        int shadow = adjustAlpha(color, 60);
        View shadowView = findViewById(R.id.cardShadow);
        if (shadowView != null) shadowView.setBackgroundColor(shadow);
    }

    private int adjustAlpha(int color, float alphaFactor) {
        int alpha = Math.round(Color.alpha(color) * alphaFactor / 100f);
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupCard3DEffect() {
        gameCard.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    animateCardRotation(-10, -10);
                    break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    animateCardRotation(0, 0);
                    break;
            }
            return true;
        });
    }

    private void animateCardRotation(float rotX, float rotY) {
        AnimatorSet set = new AnimatorSet();
        ObjectAnimator ox = ObjectAnimator.ofFloat(gameCard, "rotationX", rotX);
        ObjectAnimator oy = ObjectAnimator.ofFloat(gameCard, "rotationY", rotY);
        ox.setDuration(200);
        oy.setDuration(200);
        set.playTogether(ox, oy);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }

    private void startBirthdayCountdown() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo"));
                Calendar nextBirth = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo"));
                nextBirth.set(Calendar.MONTH, BIRTH_MONTH);
                nextBirth.set(Calendar.DAY_OF_MONTH, BIRTH_DAY);
                nextBirth.set(Calendar.HOUR_OF_DAY, 0);
                nextBirth.set(Calendar.MINUTE, 0);
                nextBirth.set(Calendar.SECOND, 0);
                nextBirth.set(Calendar.MILLISECOND, 0);

                if (!nextBirth.after(now)) {
                    nextBirth.add(Calendar.YEAR, 1);
                }

                long diff = nextBirth.getTimeInMillis() - now.getTimeInMillis();
                long totalSeconds = diff / 1000;

                long days = totalSeconds / 86400;
                long hours = (totalSeconds % 86400) / 3600;
                long minutes = (totalSeconds % 3600) / 60;
                long seconds = totalSeconds % 60;

                countdownText.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d:%02d", days, hours, minutes, seconds));
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.post(timerRunnable);
    }

    private void startAgeUpdate() {
        updateAge();
        timerHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                updateAge();
                timerHandler.postDelayed(this, 86400000);
            }
        }, 86400000);
    }

    private void updateAge() {
        Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo"));
        Calendar birth = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo"));
        birth.set(BIRTH_YEAR, BIRTH_MONTH, BIRTH_DAY);

        int years = now.get(Calendar.YEAR) - birth.get(Calendar.YEAR);
        int months = now.get(Calendar.MONTH) - birth.get(Calendar.MONTH);
        int days = now.get(Calendar.DAY_OF_MONTH) - birth.get(Calendar.DAY_OF_MONTH);

        if (days < 0) {
            months--;
            Calendar prev = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo"));
            prev.set(Calendar.MONTH, now.get(Calendar.MONTH));
            prev.set(Calendar.DAY_OF_MONTH, 1);
            prev.add(Calendar.MONTH, -1);
            days += prev.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        if (months < 0) {
            years--;
            months += 12;
        }

        ageText.setText(String.format(Locale.getDefault(), "%d سنة %d شهر %d يوم", years, months, days));
    }

    private void refreshUI() {
        levelText.setText("المستوى " + level);
        coinsText.setText("💰 " + coins);
        int curXP = xp % XP_PER_LEVEL;
        xpText.setText(curXP + " / " + XP_PER_LEVEL + " XP");
        xpBar.setProgress(curXP);

        if (level >= 3) {
            skinsPanel.setVisibility(View.VISIBLE);
        }
    }

    private void completeMission() {
        int xpGain = 50;
        int coinGain = 20;
        xp += xpGain;
        coins += coinGain;

        checkLevelUp();

        saveData();
        refreshUI();
        statusText.setText("أكملت مهمة! +" + xpGain + " XP و +" + coinGain + " فلوس 🎁");
        statusText.setVisibility(View.VISIBLE);

        android.os.Vibrator vibrator = (android.os.Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) vibrator.vibrate(100);
    }

    private void claimDailyReward() {
        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long lastDaily = prefs.getLong("last_daily", 0);
        long now = System.currentTimeMillis();
        long diffDays = (now - lastDaily) / (24 * 60 * 60 * 1000);

        if (diffDays >= 1 || lastDaily == 0) {
            int xpGain = 100;
            int coinGain = 50;
            xp += xpGain;
            coins += coinGain;
            checkLevelUp();

            prefs.edit().putLong("last_daily", now).apply();
            saveData();
            refreshUI();
            statusText.setText("مكافأة يومية! +" + xpGain + " XP و +" + coinGain + " فلوس 🎉");
            statusText.setVisibility(View.VISIBLE);
        } else {
            statusText.setText("لقد حصلت على المكافأة اليومية بالفعل! عُد غداً ☀️");
            statusText.setVisibility(View.VISIBLE);
        }
    }

    private void checkLevelUp() {
        int newLevel = 1 + xp / XP_PER_LEVEL;
        if (newLevel > level) {
            level = newLevel;

            int levelUpCoins = level * 10;
            coins += levelUpCoins;

            if (level >= 3) unlockedSkins[1] = true;
            if (level >= 5) unlockedSkins[2] = true;
            if (level >= 7) unlockedSkins[3] = true;
            if (level >= 10) unlockedSkins[4] = true;

            showDevMessage();

            statusText.setText("🎉 مستوى جديد! المستوى " + level + " — + " + levelUpCoins + " فلوس هدية");
        }
    }

    private void showDevMessage() {
        int msgIndex = (level - 1) % DEV_MESSAGES.length;
        devMessageText.setText(DEV_MESSAGES[msgIndex]);
        devMessageText.setVisibility(View.VISIBLE);

        timerHandler.postDelayed(() -> devMessageText.setVisibility(View.GONE), 5000);
    }

    private void toggleSkinsPanel() {
        if (skinsPanel.getVisibility() == View.VISIBLE) {
            skinsPanel.removeAllViews();
            skinsPanel.setVisibility(View.GONE);
            return;
        }

        skinsPanel.removeAllViews();
        skinsPanel.setVisibility(View.VISIBLE);

        TextView label = new TextView(this);
        label.setText("الأسكنات المتاحة:");
        label.setTextColor(Color.parseColor("#B0B0D0"));
        label.setTextSize(14);
        label.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(12);
        skinsPanel.addView(label, lp);

        for (int i = 0; i < SKIN_COLORS.length; i++) {
            Button skinBtn = new Button(this);
            skinBtn.setText("skin " + (i + 1));
            skinBtn.setTextSize(12);
            skinBtn.setTextColor(Color.parseColor("#FFFFFF"));
            skinBtn.setBackgroundTintList(ColorStateList.valueOf(
                    unlockedSkins[i] ? SKIN_COLORS[i] : Color.parseColor("#4A4A6A")));
            skinBtn.setEnabled(unlockedSkins[i]);
            final int index = i;
            skinBtn.setOnClickListener(v -> {
                if (unlockedSkins[index]) {
                    currentSkin = index;
                    applySkin(currentSkin);
                    saveData();
                    statusText.setText("تم تفعيل السكين " + (index + 1) + " ✨");
                    statusText.setVisibility(View.VISIBLE);
                    toggleSkinsPanel();
                }
            });

            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    120, 120);
            btnParams.setMargins(8, 0, 8, 0);
            skinsPanel.addView(skinBtn, btnParams);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacks(timerRunnable);
    }
}
