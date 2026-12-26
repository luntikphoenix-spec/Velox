
package com.velox.vpn;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int BG = Color.rgb(5, 5, 7);
    private static final int RED = Color.rgb(255, 20, 35);
    private static final int WHITE = Color.WHITE;
    private static final int GRAY = Color.rgb(145, 145, 150);

    private String currentServer = "Germany";

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        try {
            buildHome();
        } catch (Exception e) {
            showError();
        }
    }

    private void showError() {
        TextView error = new TextView(this);
        error.setText("VELOX VPN\n\nSomething went wrong.");
        error.setTextColor(WHITE);
        error.setTextSize(18);
        error.setGravity(Gravity.CENTER);
        error.setBackgroundColor(BG);
        setContentView(error);
    }

    private GradientDrawable shape(
            int color, int stroke, int strokeColor, int radius) {

        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));

        if (stroke > 0) {
            d.setStroke(dp(stroke), strokeColor);
        }

        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create(
                "sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private void space(LinearLayout parent, int height) {
        View v = new View(this);
        parent.addView(v, new LinearLayout.LayoutParams(
                1, dp(height)));
    }

    private TextView button(String label, boolean filled) {
        TextView b = text(label, 17, WHITE);
        b.setPadding(dp(12), dp(15), dp(12), dp(15));
        b.setBackground(shape(
                filled ? RED : BG, 2, RED, 12));
        return b;
    }

    private void buildHome() {

        LinearLayout page = vertical();
        page.setBackgroundColor(BG);
        page.setPadding(dp(18), dp(16), dp(18), dp(20));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        // LOGO

        LinearLayout logo = horizontal();

        TextView emblem = text("⟪V⟫", 38, RED);

        logo.addView(emblem,
                new LinearLayout.LayoutParams(dp(75), dp(65)));

        LinearLayout brand = vertical();

        TextView name = text("VELOX VPN", 27, WHITE);
        name.setTypeface(Typeface.DEFAULT_BOLD);

        TextView subtitle = text(
                "FAST  •  SECURE  •  ANONYMOUS", 10, GRAY);

        brand.addView(name);
        brand.addView(subtitle);

        logo.addView(brand,
                new LinearLayout.LayoutParams(0, -2, 1));

        TextView settings = text("⚙", 28, RED);

        logo.addView(settings,
                new LinearLayout.LayoutParams(dp(48), dp(55)));

        settings.setOnClickListener(v -> showSettings());

        page.addView(logo);
        space(page, 30);

        // CONNECTION CIRCLE

        LinearLayout circle = vertical();
        circle.setGravity(Gravity.CENTER);
        circle.setBackground(shape(BG, 4, RED, 180));

        TextView shield = text("♧", 58, RED);

        TextView status = text("NOT CONNECTED", 19, WHITE);
        status.setTypeface(Typeface.DEFAULT_BOLD);

        TextView hint = text(
                "Tap CONNECT to start", 14, GRAY);

        circle.addView(shield);
        space(circle, 8);
        circle.addView(status);
        circle.addView(hint);

        LinearLayout.LayoutParams cp =
                new LinearLayout.LayoutParams(dp(250), dp(250));

        cp.gravity = Gravity.CENTER;
        page.addView(circle, cp);

        space(page, 25);

        // CONNECT

        TextView connect = button("⚡  CONNECT", true);

        page.addView(connect,
                new LinearLayout.LayoutParams(-1, dp(60)));

        connect.setOnClickListener(v -> {
            Toast.makeText(this,
                    "WireGuard is not connected yet",
                    Toast.LENGTH_SHORT).show();
        });

        space(page, 12);

        // DISCONNECT

        TextView disconnect = button("⊘  DISCONNECT", false);

        page.addView(disconnect,
                new LinearLayout.LayoutParams(-1, dp(55)));

        disconnect.setOnClickListener(v -> {
            Toast.makeText(this,
                    "VPN is not connected",
                    Toast.LENGTH_SHORT).show();
        });

        space(page, 30);

        // SERVERS

        LinearLayout servers = vertical();
        servers.setPadding(dp(10), dp(8), dp(10), dp(10));
        servers.setBackground(shape(BG, 2, RED, 12));

        heading(servers, "▤  SELECT SERVER");

        addServer(servers, "🇩🇪", "Germany");
        addServer(servers, "🇳🇱", "Netherlands");
        addServer(servers, "🇺🇸", "USA");
        addServer(servers, "🇨🇦", "Canada");
        addServer(servers, "🇫🇷", "France");

        page.addView(servers);
        space(page, 20);

        // SETTINGS

        LinearLayout settingsBox = vertical();

        settingsBox.setPadding(
                dp(10), dp(8), dp(10), dp(10));

        settingsBox.setBackground(shape(BG, 2, RED, 12));

        heading(settingsBox, "☷  SETTINGS");

        addSetting(settingsBox, "Auto Connect");
        addSetting(settingsBox, "Notifications");

        TextView theme = settingRow(
                "◉   Theme", "RED NEON");

        settingsBox.addView(theme);

        TextView config = settingRow(
                "⚙   VPN Configuration", "›");

        settingsBox.addView(config);

        config.setOnClickListener(v -> showSettings());

        page.addView(settingsBox);
        space(page, 25);

        // NAVIGATION

        LinearLayout nav = horizontal();
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, dp(12), 0, dp(12));
        nav.setBackground(shape(BG, 1, RED, 10));

        addNav(nav, "⌂\nHOME");
        addNav(nav, "▤\nSERVERS");
        addNav(nav, "⚙\nSETTINGS");

        page.addView(nav);

        scroll.addView(page);
        setContentView(scroll);
    }

    private void heading(
            LinearLayout parent, String title) {

        TextView t = text(title, 15, RED);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(12), dp(10), dp(12), dp(10));

        parent.addView(t);
    }

    private void addServer(
            LinearLayout parent,
            String flag,
            String country) {

        LinearLayout row = horizontal();

        row.setPadding(dp(10), dp(8), dp(10), dp(8));
        row.setBackground(shape(BG, 1, RED, 8));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, dp(54));

        params.setMargins(0, dp(4), 0, dp(4));

        TextView f = text(flag, 24, WHITE);

        row.addView(f,
                new LinearLayout.LayoutParams(dp(52), -1));

        TextView n = text(country, 16, WHITE);
        n.setGravity(Gravity.CENTER_VERTICAL);

        row.addView(n,
                new LinearLayout.LayoutParams(0, -1, 1));

        TextView arrow = text("›", 28, RED);
        row.addView(arrow);

        row.setOnClickListener(v -> {
            currentServer = country;

            Toast.makeText(this,
                    currentServer + " selected",
                    Toast.LENGTH_SHORT).show();
        });

        parent.addView(row, params);
    }

    private TextView settingRow(
            String left, String right) {

        TextView t = text(
                left + "                         " + right,
                14, WHITE);

        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(12), dp(14), dp(8), dp(14));

        return t;
    }

    private void addSetting(
            LinearLayout parent, String label) {

        LinearLayout row = horizontal();

        TextView name = text("◉   " + label, 15, WHITE);
        name.setGravity(Gravity.CENTER_VERTICAL);

        TextView toggle = text("●", 23, RED);

        final boolean[] enabled = {true};

        row.addView(name,
                new LinearLayout.LayoutParams(0, dp(48), 1));

        row.addView(toggle,
                new LinearLayout.LayoutParams(dp(45), dp(48)));

        row.setOnClickListener(v -> {
            enabled[0] = !enabled[0];

            toggle.setText(enabled[0] ? "●" : "○");

            toggle.setTextColor(
                    enabled[0] ? RED : GRAY);
        });

        parent.addView(row);
    }

    private void addNav(
            LinearLayout parent, String label) {

        TextView item = text(label, 13, RED);

        item.setPadding(dp(18), dp(8), dp(18), dp(8));

        parent.addView(item,
                new LinearLayout.LayoutParams(0, dp(55), 1));

        item.setOnClickListener(v -> {

            if (label.contains("SETTINGS")) {
                showSettings();

            } else if (label.contains("SERVERS")) {

                Toast.makeText(this,
                        "Select a server above",
                        Toast.LENGTH_SHORT).show();

            } else {
                buildHome();
            }
        });
    }

    private void showSettings() {
        Toast.makeText(this,
                "VELOX VPN SETTINGS",
                Toast.LENGTH_SHORT).show();
    }
}
