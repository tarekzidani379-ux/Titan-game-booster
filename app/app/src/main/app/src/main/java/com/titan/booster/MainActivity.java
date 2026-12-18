package com.titan.booster;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int BG_DARK = Color.rgb(12, 15, 23);
    private static final int CARD_BG = Color.rgb(21, 27, 40);
    private static final int CARD_BORDER = Color.rgb(42, 56, 78);
    private static final int ACCENT_CYAN = Color.rgb(0, 220, 190);
    private static final int TEXT_PRIMARY = Color.rgb(235, 242, 250);
    private static final int TEXT_MUTED = Color.rgb(152, 168, 188);

    private TextView statusValue;
    private TextView telemetryValue;
    private TextView shizukuValue;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable cardBg() {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(CARD_BG);
        gd.setCornerRadius(dp(16));
        gd.setStroke(dp(1), CARD_BORDER);
        return gd;
    }

    private LinearLayout makeCard(String header) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBg());
        card.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);

        TextView title = new TextView(this);
        title.setText(header);
        title.setTextSize(12);
        title.setTextColor(ACCENT_CYAN);
        title.setLetterSpacing(0.08f);
        card.addView(title);
        return card;
    }

    private boolean isPackageInstalled(String pkg) {
        try {
            getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private void refreshState() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        String ramText = "RAM: Unavailable";
        if (am != null) {
            ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(info);
            double freeGb = info.availMem / (1024.0 * 1024.0 * 1024.0);
            double totalGb = info.totalMem / (1024.0 * 1024.0 * 1024.0);
            ramText = String.format("RAM: %.2f / %.2f GB free%s",
                freeGb, totalGb, info.lowMemory ? " (Low)" : "");
        }

        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        String batText = "Battery: Unavailable";
        if (battery != null) {
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int tempTenths = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            String pct = (level >= 0 && scale > 0) ? ((level * 100) / scale) + "%" : "N/A";
            String temp = (tempTenths > 0) ? String.format("%.1f C", tempTenths / 10.0) : "N/A";
            batText = "Battery: " + pct + "  •  Temp: " + temp;
        }

        String devText = "Device: " + Build.MODEL + " (Android " + Build.VERSION.RELEASE + ")";
        telemetryValue.setText(devText + "\n" + ramText + "\n" + batText);

        if (isPackageInstalled("moe.shizuku.privileged.api")) {
            shizukuValue.setText("Shizuku: Installed (Service bridge not bound yet)");
            shizukuValue.setTextColor(Color.rgb(255, 204, 102));
        } else {
            shizukuValue.setText("Shizuku: Not detected");
            shizukuValue.setTextColor(TEXT_MUTED);
        }

        statusValue.setText("READY (No-Root Safe Mode) • Profiles: 0 • Monitoring: Standby");
        statusValue.setTextColor(ACCENT_CYAN);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG_DARK);
        getWindow().setNavigationBarColor(BG_DARK);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG_DARK);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("T I T A N");
        title.setTextSize(28);
        title.setTextColor(ACCENT_CYAN);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("GAMING PERFORMANCE ENGINE");
        sub.setTextSize(12);
        sub.setTextColor(TEXT_MUTED);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subLp.bottomMargin = dp(18);
        sub.setLayoutParams(subLp);
        root.addView(sub);

        LinearLayout statusCard = makeCard("SYSTEM STATUS");
        statusValue = new TextView(this);
        statusValue.setTextSize(14);
        statusValue.setPadding(0, dp(8), 0, 0);
        statusCard.addView(statusValue);
        root.addView(statusCard);

        LinearLayout telemetryCard = makeCard("DEVICE OVERVIEW");
        telemetryValue = new TextView(this);
        telemetryValue.setTextSize(14);
        telemetryValue.setTextColor(TEXT_PRIMARY);
        telemetryValue.setLineSpacing(dp(4), 1.0f);
        telemetryValue.setPadding(0, dp(8), 0, 0);
        telemetryCard.addView(telemetryValue);
        root.addView(telemetryCard);

        LinearLayout shizukuCard = makeCard("SHIZUKU BRIDGE");
        shizukuValue = new TextView(this);
        shizukuValue.setTextSize(14);
        shizukuValue.setPadding(0, dp(8), 0, dp(10));
        shizukuCard.addView(shizukuValue);

        Button refreshBtn = new Button(this);
        refreshBtn.setText("REFRESH STATE");
        refreshBtn.setTextColor(BG_DARK);
        refreshBtn.setBackgroundColor(ACCENT_CYAN);
        refreshBtn.setGravity(Gravity.CENTER);
        refreshBtn.setOnClickListener(v -> refreshState());
        shizukuCard.addView(refreshBtn);
        root.addView(shizukuCard);

        refreshState();
        setContentView(scroll);
    }
}
