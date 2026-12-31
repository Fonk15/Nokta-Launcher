package com.nokta.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Switch;
import android.widget.Toast;
import android.util.DisplayMetrics;
import android.provider.Settings;

public class MainActivity extends Activity {
    private static final String BRAWL_PACKAGE = "com.supercell.brawlstars";
    private static final String PREFS = "nokta_settings";
    private static final String PREF_RATIO = "preferred_ratio";
    private final int bg = Color.rgb(10, 8, 18);
    private final int panel = Color.rgb(25, 20, 39);
    private final int purple = Color.rgb(163, 105, 255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        showHome();
    }

    private boolean setting(String key, boolean fallback) {
        return getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(key, fallback);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(8, 10, 8, 10);
        return t;
    }

    private LinearLayout page() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int pad = setting("compact", false) ? 12 : 22;
        l.setPadding(pad, 28, pad, 24);
        l.setBackgroundColor(bg);
        return l;
    }

    private void addButton(LinearLayout root, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        if (setting("highlight", true)) {
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple));
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = setting("compact", false) ? 6 : 12;
        root.addView(b, p);
        b.setOnClickListener(v -> {
            if (setting("animations", true)) {
                b.animate().alpha(0.65f).setDuration(70).withEndAction(() -> {
                    b.setAlpha(1f);
                    action.run();
                }).start();
            } else {
                action.run();
            }
        });
    }

    private boolean isInstalled() {
        try {
            getPackageManager().getPackageInfo(BRAWL_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    @Override protected void onResume() {
        super.onResume();
        // Refresh the home screen status after returning from Android settings.
        if (getWindow().getDecorView().getTag() != null) showHome();
    }

    private void showHome() {
        LinearLayout root = page();
        root.addView(text("NOKTA", 34, Color.WHITE, true));
        root.addView(text("LAUNCHER  •  BRAWL STARS COMPANION", 11, purple, true));
        View line = new View(this);
        line.setBackgroundColor(purple);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 2);
        lp.setMargins(4, 18, 4, 18);
        root.addView(line, lp);

        boolean installed = isInstalled();
        TextView status = text(installed ? "● BRAWL STARS НАЙДЕНА" : "● BRAWL STARS НЕ НАЙДЕНА", 15,
                installed ? Color.rgb(115, 235, 166) : Color.rgb(255, 135, 135), true);
        status.setBackgroundColor(panel);
        root.addView(status);
        addButton(root, "▶  ЗАПУСТИТЬ BRAWL STARS", this::launchGame);
        addButton(root, "⚙  НАСТРОЙКИ", this::showSettings);
        root.addView(text("Nokta Launcher v1.1", 12, Color.LTGRAY, false));
        root.addView(text("Лаунчер обнаруживает и запускает игру. Он не меняет её файлы и не вмешивается в матчи.", 12,
                Color.rgb(170, 165, 185), false));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
        getWindow().getDecorView().setTag(Boolean.TRUE);
    }

    private void launchGame() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(BRAWL_PACKAGE);
        if (launch == null) {
            Toast.makeText(this, "Brawl Stars не найдена. Проверь, установлена ли игра.", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            startActivity(launch);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось запустить Brawl Stars.", Toast.LENGTH_LONG).show();
        }
    }

    private void showSettings() {
        LinearLayout root = page();
        root.addView(text("НАСТРОЙКИ", 28, Color.WHITE, true));
        root.addView(text("Настройки ниже сохраняются на телефоне и влияют на интерфейс Nokta.", 13,
                Color.LTGRAY, false));
        addSwitch(root, "Анимации кнопок", "animations", true);
        addSwitch(root, "Подсветка кнопок", "highlight", true);
        addSwitch(root, "Компактный режим", "compact", false);
        addSwitch(root, "Показывать сведения об устройстве", "device_info", true);

        root.addView(text("ЭКРАН BRAWL STARS", 20, Color.WHITE, true));
        root.addView(text("Выбор формата сохраняется в Nokta, но не меняет пропорции игры автоматически. Для реального растяжения нужна системная функция Realme, если она доступна.", 13,
                Color.rgb(220, 210, 235), false));

        String selected = getSharedPreferences(PREFS, MODE_PRIVATE).getString(PREF_RATIO, "Оригинал");
        addRatioButton(root, "4:3", selected);
        addRatioButton(root, "16:9", selected);
        addRatioButton(root, "16:10", selected);
        addRatioButton(root, "Оригинал", selected);
        addButton(root, "ОТКРЫТЬ НАСТРОЙКИ ЭКРАНА ANDROID", this::openDisplaySettings);

        if (setting("device_info", true)) {
            DisplayMetrics dm = getResources().getDisplayMetrics();
            root.addView(text("ЭКРАН ТЕЛЕФОНА", 16, purple, true));
            root.addView(text("Разрешение: " + dm.widthPixels + " × " + dm.heightPixels + " px", 13, Color.WHITE, false));
            root.addView(text("Плотность: " + dm.densityDpi + " dpi", 13, Color.WHITE, false));
            root.addView(text("Android API: " + android.os.Build.VERSION.SDK_INT, 13, Color.WHITE, false));
        }
        addButton(root, "←  НАЗАД", this::showHome);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void addRatioButton(LinearLayout root, String ratio, String current) {
        String label = ratio.equals(current) ? "✓  " + ratio + "  (выбран)" : ratio;
        addButton(root, label, () -> {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(PREF_RATIO, ratio).apply();
            Toast.makeText(this, "Сохранён выбор " + ratio + ". Само изображение игры пока не изменено.", Toast.LENGTH_LONG).show();
            showSettings();
        });
    }

    private void openDisplaySettings() {
        try {
            startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "Открой настройки экрана через приложение «Настройки» телефона.", Toast.LENGTH_LONG).show();
        }
    }

    private void addSwitch(LinearLayout root, String label, String key, boolean defaultValue) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextColor(Color.WHITE);
        s.setChecked(setting(key, defaultValue));
        s.setPadding(8, 14, 8, 14);
        s.setTextSize(15);
        s.setOnCheckedChangeListener((button, checked) ->
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(key, checked).apply());
        root.addView(s);
    }
}
