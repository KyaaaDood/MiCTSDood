package com.kyaaadood.mictsdood;

import android.app.Activity;
import android.app.job.JobScheduler;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    static final int BG = 0xFF17132B, PANEL = 0xFF241E42, MINT = 0xFF7CF5C4, TEXT = 0xFFF3F0FF, MUTED = 0xFFA9A2C9;
    private TextView status;
    private FixButton button;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(28), dp(48), dp(28), dp(32));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        col.addView(logo, new LinearLayout.LayoutParams(dp(112), dp(112)));
        col.addView(label("MiCTSDood", 32, TEXT), space(16));

        button = new FixButton(this);
        button.setOnClickListener(v -> run());
        col.addView(button, new LinearLayout.LayoutParams(dp(260), dp(260)) {{ topMargin = dp(16); }});

        status = label("", 15, MUTED);
        col.addView(status, space(20));
        col.addView(toggle(getString(R.string.boot), "boot", true, Fixer.BOOT), space(28));
        col.addView(toggle(getString(R.string.daily), "daily", false, Fixer.DAILY), space(10));
        col.addView(label(getString(R.string.hint), 14, MUTED), space(24));

        Button help = new Button(this);
        help.setText(R.string.tutorial);
        help.setAllCaps(false);
        help.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle(R.string.tutorial)
            .setItems(new String[]{getString(R.string.by_phone), getString(R.string.by_usb)}, (d, i) -> tutorial(i == 1))
            .show());
        col.addView(help, space(20));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFitsSystemWindows(true);
        scroll.addView(col);
        setContentView(scroll);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
    }

    @Override protected void onResume() {
        super.onResume();
        String last = Fixer.prefs(this).getString("last", null);
        status.setText(!Fixer.allowed(this) ? getString(R.string.no_perm)
            : last == null ? getString(R.string.ready) : getString(R.string.last, last));
        status.setTextIsSelectable(true);
    }

    private void run() {
        button.start();
        status.setText(R.string.working);
        new Thread(() -> {
            boolean ok = Fixer.fix(getApplicationContext());
            runOnUiThread(() -> button.finish(ok, () -> {
                onResume();
                if (ok) Toast.makeText(this, R.string.fixed, Toast.LENGTH_SHORT).show();
            }));
        }).start();
    }

    private void tutorial(boolean usb) {
        String cmd = (usb ? "adb shell " : "") + "pm grant com.kyaaadood.mictsdood android.permission.WRITE_SECURE_SETTINGS";
        new android.app.AlertDialog.Builder(this)
            .setTitle(usb ? R.string.by_usb : R.string.by_phone)
            .setMessage(usb ? R.string.steps_usb : R.string.steps_phone)
            .setPositiveButton(R.string.copy, (d, i) -> {
                getSystemService(android.content.ClipboardManager.class)
                    .setPrimaryClip(android.content.ClipData.newPlainText("adb", cmd));
                Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(android.R.string.ok, null)
            .show();
    }

    private Switch toggle(String text, String key, boolean def, int job) {
        Switch s = new Switch(this);
        s.setText(text);
        s.setTextColor(TEXT);
        s.setTextSize(16);
        s.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(PANEL);
        bg.setCornerRadius(dp(18));
        s.setBackground(bg);
        s.setChecked(Fixer.prefs(this).getBoolean(key, def));
        s.setOnCheckedChangeListener((v, on) -> {
            Fixer.prefs(this).edit().putBoolean(key, on).apply();
            if (!on) getSystemService(JobScheduler.class).cancel(job);
            else if (job == Fixer.DAILY) Fixer.schedule(this, job);
        });
        return s;
    }

    private TextView label(String text, int size, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private LinearLayout.LayoutParams space(int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(top);
        return p;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
