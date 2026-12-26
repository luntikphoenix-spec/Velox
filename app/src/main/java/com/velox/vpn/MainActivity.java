
package com.velox.vpn;

import android.app.Activity;
import android.content.Intent;
import android.net.VpnService;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final int VPN_REQUEST = 1001;
    private static final int FILE_REQUEST = 1002;

    private static final int BG = Color.rgb(5, 5, 7);
    private static final int RED = Color.rgb(255, 20, 35);
    private static final int WHITE = Color.WHITE;
    private static final int GRAY = Color.rgb(145, 145, 150);

    private TextView status;
    private TextView timer;
    private TextView connectButton;
    private TextView disconnectButton;
    private TextView configStatus;

    private VeloxVpn vpn;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private boolean connected = false;
    private boolean busy = false;

    private long connectionStart;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!connected) return;

            long seconds =
                    (SystemClock.elapsedRealtime()
                    - connectionStart) / 1000;

            long hours = seconds / 3600;
            long minutes = (seconds % 3600) / 60;
            long secs = seconds % 60;

            timer.setText(String.format(
                    java.util.Locale.US,
                    "%02d:%02d:%02d",
                    hours, minutes, secs));

            handler.postDelayed(this, 1000);
        }
    };

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density
                + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        vpn = new VeloxVpn(this);

        buildHome();
        updateConfigStatus();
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

    private TextView makeText(
            String value, int size, int color) {

        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create(
                "sans-serif-medium", Typeface.NORMAL));

        return t;
    }

    private void space(LinearLayout parent, int height) {
        android.view.View v = new android.view.View(this);

        parent.addView(v,
                new LinearLayout.LayoutParams(1, dp(height)));
    }

    private TextView makeButton(
            String label, boolean filled) {

        TextView b = makeText(label, 17, WHITE);

        b.setPadding(dp(12), dp(15), dp(12), dp(15));

        b.setBackground(shape(
                filled ? RED : BG, 2, RED, 12));

        return b;
    }

    private void buildHome() {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(25), dp(20), dp(25));
        page.setBackgroundColor(BG);

        // LOGO

        TextView logo = makeText("⟪V⟫  VELOX VPN", 29, RED);
        logo.setTypeface(Typeface.DEFAULT_BOLD);

        page.addView(logo);
        space(page, 8);

        TextView subtitle = makeText(
                "FAST  •  SECURE  •  PRIVATE", 11, GRAY);

        page.addView(subtitle);
        space(page, 40);

        // CONNECTION STATUS

        LinearLayout circle = new LinearLayout(this);
        circle.setOrientation(LinearLayout.VERTICAL);
        circle.setGravity(Gravity.CENTER);

        circle.setBackground(shape(BG, 3, RED, 180));

        TextView shield = makeText("♧", 58, RED);
        status = makeText("DISCONNECTED", 19, WHITE);
        status.setTypeface(Typeface.DEFAULT_BOLD);

        timer = makeText("00:00:00", 22, RED);

        TextView hint = makeText(
                "Your connection is protected", 12, GRAY);

        circle.addView(shield);
        space(circle, 10);
        circle.addView(status);
        space(circle, 12);
        circle.addView(timer);
        space(circle, 8);
        circle.addView(hint);

        LinearLayout.LayoutParams circleParams =
                new LinearLayout.LayoutParams(
                        dp(255), dp(255));

        circleParams.gravity = Gravity.CENTER;

        page.addView(circle, circleParams);
        space(page, 30);

        // CONNECT

        connectButton = makeButton("⚡  CONNECT", true);

        page.addView(connectButton,
                new LinearLayout.LayoutParams(-1, dp(60)));

        connectButton.setOnClickListener(v -> connectVpn());

        space(page, 12);

        // DISCONNECT

        disconnectButton =
                makeButton("⊘  DISCONNECT", false);

        page.addView(disconnectButton,
                new LinearLayout.LayoutParams(-1, dp(55)));

        disconnectButton.setOnClickListener(v -> disconnectVpn());

        space(page, 20);

        // IMPORT CONFIGURATION

        TextView importButton =
                makeButton("＋  IMPORT CONFIGURATION", false);

        page.addView(importButton,
                new LinearLayout.LayoutParams(-1, dp(55)));

        importButton.setOnClickListener(v -> openFilePicker());

        configStatus = makeText(
                "Configuration not imported", 12, GRAY);

        page.addView(configStatus);
        space(page, 25);

        // SERVER

        LinearLayout serverBox = new LinearLayout(this);
        serverBox.setOrientation(LinearLayout.VERTICAL);
        serverBox.setPadding(dp(12), dp(15), dp(12), dp(15));
        serverBox.setBackground(shape(BG, 2, RED, 12));

        TextView serverTitle =
                makeText("▤  YOUR SERVER", 16, RED);

        serverBox.addView(serverTitle);

        space(serverBox, 12);

        TextView serverName =
                makeText("🇩🇪  GERMANY", 18, WHITE);

        serverBox.addView(serverName);

        page.addView(serverBox);

        space(page, 25);

        TextView footer =
                makeText("VELOX VPN  •  WIREGUARD", 11, GRAY);

        page.addView(footer);

        scroll.addView(page);
        setContentView(scroll);
    }

    // FILE IMPORT

    private void openFilePicker() {

        Intent intent = new Intent(
                Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(intent, FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(
                requestCode, resultCode, data);

        if (requestCode == FILE_REQUEST
                && resultCode == RESULT_OK
                && data != null) {

            Uri uri = data.getData();

            try (InputStream input =
                         getContentResolver().openInputStream(uri);
                 ByteArrayOutputStream output =
                         new ByteArrayOutputStream()) {

                if (input == null) {
                    throw new Exception("Cannot open file");
                }

                byte[] buffer = new byte[4096];
                int count;

                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }

                String config = new String(
                        output.toByteArray(),
                        StandardCharsets.UTF_8);

                ConfigManager.save(this, config);

                updateConfigStatus();

                Toast.makeText(this,
                        "Configuration imported",
                        Toast.LENGTH_LONG).show();

            } catch (Exception e) {
                Toast.makeText(this,
                        "Import failed: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        }

        if (requestCode == VPN_REQUEST) {

            if (resultCode == RESULT_OK) {
                startConnection();
            } else {
                setStatus("VPN PERMISSION DENIED");
                setBusy(false);
            }
        }
    }

    private void updateConfigStatus() {

        if (ConfigManager.exists(this)) {
            configStatus.setText(
                    "✓  Configuration imported");

            configStatus.setTextColor(
                    Color.rgb(60, 220, 120));

        } else {
            configStatus.setText(
                    "Configuration not imported");

            configStatus.setTextColor(GRAY);
        }
    }

    // CONNECT

    private void connectVpn() {

        if (connected || busy) return;

        if (!ConfigManager.exists(this)) {

            Toast.makeText(this,
                    "Import WireGuard configuration first",
                    Toast.LENGTH_LONG).show();

            return;
        }

        try {

            Intent intent = VpnService.prepare(this);

            if (intent != null) {
                startActivityForResult(intent, VPN_REQUEST);
            } else {
                startConnection();
            }

        } catch (Exception e) {
            setStatus("VPN ERROR");
            setBusy(false);
        }
    }

    private void startConnection() {

        if (busy || connected) return;

        setBusy(true);
        setStatus("CONNECTING...");

        executor.execute(() -> {

            try {

                String config = ConfigManager.load(this);

                vpn.connect(config);

                runOnUiThread(() -> {

                    connected = true;
                    setBusy(false);

                    connectionStart =
                            SystemClock.elapsedRealtime();

                    setStatus("CONNECTED");

                    handler.removeCallbacks(timerRunnable);
                    handler.post(timerRunnable);

                    Toast.makeText(this,
                            "Velox VPN connected",
                            Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    connected = false;
                    setBusy(false);
                    setStatus("CONNECTION FAILED");

                    Toast.makeText(this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    // DISCONNECT

    private void disconnectVpn() {

        if (busy) return;

        if (!connected) {
            Toast.makeText(this,
                    "VPN is not connected",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        setBusy(true);
        setStatus("DISCONNECTING...");

        executor.execute(() -> {

            try {

                vpn.disconnect();

                runOnUiThread(() -> {

                    connected = false;
                    setBusy(false);

                    handler.removeCallbacks(timerRunnable);
                    timer.setText("00:00:00");

                    setStatus("DISCONNECTED");

                    Toast.makeText(this,
                            "VPN disconnected",
                            Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    setBusy(false);
                    setStatus("DISCONNECT FAILED");

                    Toast.makeText(this,
                            e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void setStatus(String value) {
        status.setText(value);
    }

    private void setBusy(boolean value) {

        busy = value;

        connectButton.setAlpha(value ? 0.5f : 1f);
        disconnectButton.setAlpha(value ? 0.5f : 1f);

        connectButton.setEnabled(!value && !connected);
        disconnectButton.setEnabled(!value && connected);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(timerRunnable);
        super.onDestroy();
    }
}
