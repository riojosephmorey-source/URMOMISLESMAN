package com.wvrclient.gillamenu;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private static final String GILLA_PACKAGE = "com.playgilla.gilla";
    private LinearLayout root, panel;
    private TextView status, connectionDetails, menuState;
    private boolean menuVisible = true;
    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        buildUi();
        updateConnectionStatus();
    }

    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(dp(8), dp(7), dp(8), dp(7));
        return t;
    }

    private boolean isGillaInstalled() {
        try {
            getPackageManager().getPackageInfo(GILLA_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private void updateConnectionStatus() {
        if (status == null || connectionDetails == null) return;
        if (isGillaInstalled()) {
            status.setText("GILLA STATUS: INSTALLED");
            status.setTextColor(Color.rgb(100, 230, 150));
            connectionDetails.setText("GILLA was detected on this headset. Press CONNECT TO LAUNCH it.");
        } else {
            status.setText("GILLA STATUS: NOT DETECTED");
            status.setTextColor(Color.rgb(255, 180, 90));
            connectionDetails.setText("Install GILLA on this Quest first, then return here and press CONNECT.");
        }
    }

    private void connectToGilla() {
        if (!isGillaInstalled()) {
            status.setText("GILLA STATUS: NOT INSTALLED");
            status.setTextColor(Color.rgb(255, 130, 100));
            connectionDetails.setText("Package not found: " + GILLA_PACKAGE);
            return;
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(GILLA_PACKAGE);
        if (launch == null) {
            status.setText("GILLA FOUND — CANNOT LAUNCH");
            status.setTextColor(Color.rgb(255, 180, 90));
            connectionDetails.setText("GILLA is installed, but Android did not provide a launch activity.");
            return;
        }
        status.setText("GILLA STATUS: LAUNCH REQUEST SENT");
        status.setTextColor(Color.rgb(100, 230, 150));
        connectionDetails.setText("Opening GILLA. This launches the game; it does NOT attach a mod or inject a menu.");
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(launch);
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.rgb(5, 5, 14));
        setContentView(root);

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(22), dp(18), dp(22), dp(18));
        panel.setBackgroundColor(Color.rgb(19, 13, 34));
        root.addView(panel, new LinearLayout.LayoutParams(dp(720), -2));

        panel.addView(label("WVRCLIENT  //  GILLA CONTROL CENTER", 23, Color.rgb(207, 170, 255)));
        panel.addView(label("QUEST 3S  •  V2 CONNECTION PROTOTYPE", 12, Color.LTGRAY));

        status = label("CHECKING FOR GILLA...", 15, Color.WHITE);
        panel.addView(status);
        connectionDetails = label("", 12, Color.LTGRAY);
        panel.addView(connectionDetails);

        addSection("GAME CONNECTION");
        addButton("CONNECT TO GILLA  /  LAUNCH GAME", this::connectToGilla);
        addButton("CHECK AGAIN", this::updateConnectionStatus);

        addSection("MENU CONTROLS");
        menuState = label("MENU: VISIBLE", 14, Color.rgb(100, 205, 255));
        panel.addView(menuState);
        addButton("TOGGLE DEMO MENU", this::toggleMenu);
        addButton("REFRESH MENU", () -> {
            updateConnectionStatus();
            menuState.setText("MENU: " + (menuVisible ? "VISIBLE" : "HIDDEN"));
        });

        addSection("IMPORTANT — IN-GAME INTEGRATION");
        TextView note = label(
            "This app can detect and launch the installed GILLA package. It cannot display over GILLA, read the game process, or activate a real in-game menu yet. The left-controller Y shortcut is only handled while this app has focus. A real in-game Y-button menu requires an authorized GILLA plugin/API or developer source integration.",
            12, Color.LTGRAY);
        panel.addView(note);
        panel.addView(label("PACKAGE: " + GILLA_PACKAGE, 10, Color.rgb(140, 130, 160)));
    }

    private void toggleMenu() {
        menuVisible = !menuVisible;
        panel.setVisibility(menuVisible ? View.VISIBLE : View.GONE);
        if (!menuVisible) {
            // Keep a small restore surface so the standalone demo can be shown again.
            TextView restore = label("WVRCLIENT MENU HIDDEN — TAP TO RESTORE", 14, Color.WHITE);
            restore.setGravity(Gravity.CENTER);
            restore.setBackgroundColor(Color.rgb(50, 25, 80));
            root.removeAllViews();
            root.addView(restore, new LinearLayout.LayoutParams(-1, dp(90)));
            restore.setOnClickListener(v -> {
                root.removeAllViews();
                root.addView(panel, new LinearLayout.LayoutParams(dp(720), -2));
                menuVisible = true;
            });
        } else {
            menuState.setText("MENU: VISIBLE");
        }
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BUTTON_Y) {
            toggleMenu();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override protected void onResume() {
        super.onResume();
        updateConnectionStatus();
    }

    private void addSection(String value) {
        panel.addView(label(value, 14, Color.rgb(90, 205, 255)));
    }

    private void addButton(String value, Runnable action) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(104, 48, 160)));
        b.setOnClickListener(v -> action.run());
        panel.addView(b, new LinearLayout.LayoutParams(-1, dp(50)));
    }
}
