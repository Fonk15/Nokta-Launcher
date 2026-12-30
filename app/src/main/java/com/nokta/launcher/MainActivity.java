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

public class MainActivity extends Activity {
    private static final String BRAWL_PACKAGE = "com.supercell.brawlstars";
    private final int bg = Color.rgb(10, 8, 18);
    private final int panel = Color.rgb(25, 20, 39);
    private final int purple = Color.rgb(163, 105, 255);
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        showHome();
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
        l.setPadding(22, 28, 22, 24);
        l.setBackgroundColor(bg);
        return l;
    }

    private void addButton(LinearLayout root, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 12;
        root.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private boolean isInstalled() {
        try {
            getPackageManager().getPackageInfo(BRAWL_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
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
        status = text(installed ? "● BRAWL STARS НАЙДЕНА" : "● BRAWL STARS НЕ НАЙДЕНА", 15,
                installed ? Color.rgb(115, 235, 166) : Color.rgb(255, 135, 135), true);
        status.setBackgroundColor(panel);
        root.addView(status);
        addButton(root, "▶  ЗАПУСТИТЬ BRAWL STARS", this::launchGame);
        addButton(root, "⚙  НАСТРОЙКИ", this::showSettings);
        root.addView(text("Nokta Launcher v1.0", 12, Color.LTGRAY, false));
        root.addView(text("Лаунчер не изменяет файлы игры и не вмешивается в матчи.", 12,
                Color.rgb(170, 165, 185), false));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void launchGame() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(BRAWL_PACKAGE);
        if (launch == null) {
            Toast.makeText(this, "Brawl Stars не установлена или недоступна.", Toast.LENGTH_LONG).show();
            return;
        }
        startActivity(launch);
    }

    private void showSettings() {
        LinearLayout root = page();
        root.addView(text("НАСТРОЙКИ", 28, Color.WHITE, true));
        root.addView(text("Эти переключатели меняют только интерфейс Nokta Launcher.", 13,
                Color.LTGRAY, false));
        addSwitch(root, "Анимации интерфейса", true);
        addSwitch(root, "Подсветка кнопок", true);
        addSwitch(root, "Компактный режим", false);
        addSwitch(root, "Показывать сведения об устройстве", true);

        DisplayMetrics dm = getResources().getDisplayMetrics();
        root.addView(text("Экран: " + dm.widthPixels + " × " + dm.heightPixels + " px", 13,
                Color.WHITE, false));
        root.addView(text("Плотность: " + dm.densityDpi + " dpi", 13, Color.WHITE, false));
        addButton(root, "←  НАЗАД", this::showHome);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void addSwitch(LinearLayout root, String label, boolean checked) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextColor(Color.WHITE);
        s.setChecked(checked);
        s.setPadding(8, 14, 8, 14);
        s.setTextSize(15);
        root.addView(s);
    }
}
