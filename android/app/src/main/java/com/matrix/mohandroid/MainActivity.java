package com.matrix.mohandroid;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity implements SensorEventListener {
    private static final int REQUEST_GAME_FOLDER = 4101;
    private static final String PREFS = "moh_android_settings";
    private static final String KEY_GAME_TREE = "game_tree_uri";

    static { System.loadLibrary("moh_android_bridge"); }

    private static native void nativeSetAxes(float moveX, float moveY, float lookX, float lookY);
    private static native void nativeSetGyro(float x, float y, float z);
    private static native void nativeSetAction(int action, boolean pressed);
    private static native String nativeGetStatus();

    private SensorManager sensors;
    private Sensor gyro;
    private SharedPreferences prefs;
    private Uri gameTreeUri;
    private TextView homeStatus;
    private float sensitivity = 1.0f;
    private boolean gyroEnabled = true;

    private final int bg = Color.rgb(10, 14, 19);
    private final int panel = Color.rgb(24, 32, 42);
    private final int panel2 = Color.rgb(34, 45, 58);
    private final int gold = Color.rgb(201, 166, 99);
    private final int white = Color.rgb(239, 242, 245);
    private final int muted = Color.rgb(164, 176, 188);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        sensitivity = prefs.getFloat("sensitivity", 1.0f);
        gyroEnabled = prefs.getBoolean("gyro", true);
        String saved = prefs.getString(KEY_GAME_TREE, null);
        if (saved != null) gameTreeUri = Uri.parse(saved);
        sensors = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        gyro = sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        showHome();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void hideSystemUi() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                5894 | 512 | 1024 | 4096
            );
        }
    }

    private LinearLayout column() {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setPadding(dp(18), dp(18), dp(18), dp(18));
        v.setBackgroundColor(bg);
        return v;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, 1);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private Button button(String label, boolean primary, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(primary ? Color.BLACK : white);
        GradientDrawable shape = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            primary ? new int[]{Color.rgb(224, 190, 121), Color.rgb(139, 101, 48)}
                    : new int[]{Color.rgb(53, 62, 70), Color.rgb(22, 29, 36)});
        shape.setCornerRadius(dp(8));
        shape.setStroke(dp(1), primary ? Color.rgb(238, 210, 154) : Color.rgb(105, 91, 67));
        b.setBackground(shape);
        b.setMinHeight(dp(50));
        b.setElevation(dp(3));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void addGap(LinearLayout root, int height) {
        View gap = new View(this);
        root.addView(gap, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private void addButton(LinearLayout root, String label, boolean primary, Runnable action) {
        Button b = button(label, primary, action);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(52));
        lp.bottomMargin = dp(10);
        root.addView(b, lp);
    }

    private void addCard(LinearLayout root, View child) {
        child.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel));
        child.setBackgroundColor(panel);
        child.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        root.addView(child, lp);
    }

    private void showHome() {
        LinearLayout root = column();
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = column();
        content.setPadding(dp(8), dp(8), dp(8), dp(8));

        TextView eyebrow = text("FIELD OPERATIONS  •  ANDROID EDITION", 12, gold, true);
        eyebrow.setGravity(Gravity.CENTER);
        content.addView(eyebrow);
        addGap(content, 8);

        TextView title = text("MEDAL OF HONOR", 27, white, true);
        title.setGravity(Gravity.CENTER);
        content.addView(title);
        TextView subtitle = text("EUROPEAN ASSAULT", 19, gold, true);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle);
        addGap(content, 18);

        TextView campaign = text("OPERATION  •  EUROPEAN THEATRE", 13, gold, true);
        campaign.setGravity(Gravity.CENTER);
        addCard(content, campaign);

        TextView stats = text("HEALTH  100     AMMO  30 / 90     GRENADES  2\nMISSION STATUS  •  DATA CHECK REQUIRED",
            14, white, true);
        stats.setGravity(Gravity.CENTER);
        addCard(content, stats);

        homeStatus = text(getGameFolderStatus() + "\n\n" + nativeGetStatus(), 12, muted, false);
        addCard(content, homeStatus);

        addButton(content, "▶  MISSION BRIEFING / START CHECK", true, this::checkGameStart);
        addButton(content, "▣  SELECT GAME DATA FOLDER", false, this::chooseGameFolder);
        addButton(content, "◈  TACTICAL HUD & CONTROL LAYOUT", false, this::showControls);
        addButton(content, "⚙  GRAPHICS & DEVICE SETTINGS", false, this::showSettings);
        addButton(content, "✚  CONTROL CALIBRATION", false, this::showControls);

        TextView note = text(
            "Current build: Android app foundation. The original game runtime is not connected yet.",
            12, muted, false);
        note.setGravity(Gravity.CENTER);
        content.addView(note);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        hideSystemUi();
    }

    private String getGameFolderStatus() {
        if (gameTreeUri == null) return "GAME DATA: NOT SELECTED";
        return hasGameFiles(gameTreeUri)
            ? "GAME DATA: DEFAULT.XBE + DATA FOUND"
            : "GAME DATA: FOLDER SELECTED — REQUIRED FILES NOT FOUND";
    }

    private void chooseGameFolder() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_GAME_FOLDER);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_GAME_FOLDER && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                try {
                    getContentResolver().takePersistableUriPermission(
                        uri, data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception ignored) { }
                gameTreeUri = uri;
                prefs.edit().putString(KEY_GAME_TREE, uri.toString()).apply();
                showHome();
                Toast.makeText(this, hasGameFiles(uri)
                    ? "Game folder verified" : "Folder selected; DEFAULT.XBE or DATA was not found",
                    Toast.LENGTH_LONG).show();
            }
        }
    }

    private boolean hasGameFiles(Uri tree) {
        Cursor cursor = null;
        boolean xbe = false, dataDir = false;
        try {
            String rootId = DocumentsContract.getTreeDocumentId(tree);
            Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, rootId);
            cursor = getContentResolver().query(children,
                new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                             DocumentsContract.Document.COLUMN_MIME_TYPE},
                null, null, null);
            if (cursor == null) return false;
            while (cursor.moveToNext()) {
                String name = cursor.getString(0);
                String mime = cursor.getString(1);
                if (name != null && name.equalsIgnoreCase("DEFAULT.XBE")) xbe = true;
                if (name != null && name.equalsIgnoreCase("DATA") &&
                    DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) dataDir = true;
            }
        } catch (Exception ignored) {
            return false;
        } finally {
            if (cursor != null) cursor.close();
        }
        return xbe && dataDir;
    }

    private void checkGameStart() {
        if (gameTreeUri == null || !hasGameFiles(gameTreeUri)) {
            new AlertDialog.Builder(this)
                .setTitle("Game files not ready")
                .setMessage("Select the extracted MOH_FILES folder containing DEFAULT.XBE and DATA.")
                .setPositiveButton("OK", null).show();
            return;
        }
        new AlertDialog.Builder(this)
            .setTitle("Game data detected")
            .setMessage("MISSION DATA VERIFIED. The Android game engine, renderer and audio runtime are still being ported. This build can preview the controls but cannot launch the original mission yet.")
            .setPositiveButton("OK", null).show();
    }

    private void showSettings() {
        LinearLayout root = column();
        addButton(root, "BACK", false, this::showHome);
        root.addView(text("DEVICE & GRAPHICS SETTINGS", 21, white, true));
        addGap(root, 12);

        root.addView(text("Target frame-rate preference", 15, gold, true));
        LinearLayout fpsRow = new LinearLayout(this);
        fpsRow.setOrientation(LinearLayout.HORIZONTAL);
        int selectedFps = prefs.getInt("fps", 60);
        for (int fps : new int[]{30, 60, 120}) {
            Button b = button(fps + " FPS", selectedFps == fps, () -> {
                prefs.edit().putInt("fps", fps).apply();
                showSettings();
            });
            fpsRow.addView(b, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        root.addView(fpsRow);
        addGap(root, 18);

        root.addView(text("Graphics preset (saved for the future renderer)", 15, gold, true));
        String[] presets = {"LOW", "MEDIUM", "HIGH"};
        String current = prefs.getString("quality", "MEDIUM");
        for (String preset : presets) {
            addButton(root, (current.equals(preset) ? "✓ " : "") + preset,
                current.equals(preset), () -> {
                    prefs.edit().putString("quality", preset).apply();
                    showSettings();
                });
        }

        CheckBox gyroBox = new CheckBox(this);
        gyroBox.setText("Enable gyroscope look");
        gyroBox.setTextColor(white);
        gyroBox.setChecked(gyroEnabled);
        gyroBox.setOnCheckedChangeListener((v, checked) -> {
            gyroEnabled = checked;
            prefs.edit().putBoolean("gyro", checked).apply();
        });
        root.addView(gyroBox);
        addGap(root, 8);

        root.addView(text("Touch / gyro sensitivity", 15, gold, true));
        SeekBar seek = new SeekBar(this);
        seek.setMax(200);
        seek.setProgress(Math.max(10, Math.min(200, (int)(sensitivity * 100))));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                sensitivity = Math.max(0.1f, value / 100f);
            }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) {
                prefs.edit().putFloat("sensitivity", sensitivity).apply();
            }
        });
        root.addView(seek);
        addGap(root, 12);
        root.addView(text("These preferences are stored on the device. FPS and quality take effect only after the game renderer is integrated.",
            12, muted, false));
        setContentView(root);
        hideSystemUi();
    }

    private void showControls() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = column();
        addButton(root, "←  BACK TO COMMAND", false, this::showHome);
        TextView heading = text("TACTICAL FIELD HUD", 22, white, true);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading);
        TextView subtitle = text("WWII FIELD EQUIPMENT  •  TOUCH + GYROSCOPE", 11, gold, true);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);
        addGap(root, 8);

        LinearLayout counters = new LinearLayout(this);
        counters.setOrientation(LinearLayout.HORIZONTAL);
        counters.setGravity(Gravity.CENTER);
        String[] labels = {"✚ 100", "▮ 30 / 90", "◉ 2", "★ 0"};
        for (String label : labels) {
            TextView stat = text(label, 14, white, true);
            stat.setGravity(Gravity.CENTER);
            stat.setBackgroundColor(panel2);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1);
            lp.setMargins(dp(3), 0, dp(3), 0);
            counters.addView(stat, lp);
        }
        root.addView(counters);
        addGap(root, 8);

        TextView mission = text("OBJECTIVE  •  REACH THE CHURCH", 13, gold, true);
        mission.setGravity(Gravity.CENTER);
        addCard(root, mission);

        LinearLayout playArea = new LinearLayout(this);
        playArea.setOrientation(LinearLayout.HORIZONTAL);
        playArea.setGravity(Gravity.CENTER);
        View move = makePad("MOVE", false);
        View look = makePad("LOOK / CAMERA", true);
        playArea.addView(move, new LinearLayout.LayoutParams(0, dp(150), 1));
        playArea.addView(look, new LinearLayout.LayoutParams(0, dp(150), 1));
        root.addView(playArea, new LinearLayout.LayoutParams(-1, dp(112)));

        addGap(root, 8);
        addActionRow(root, new String[]{"JUMP", "HEAL", "ADRENALINE", "INTERACT"},
            new int[]{1, 2, 3, 4});
        addActionRow(root, new String[]{"FIRE", "AIM", "RELOAD", "GRENADE"},
            new int[]{5, 6, 7, 10});
        addActionRow(root, new String[]{"CROUCH", "PRONE"},
            new int[]{8, 9});

        TextView disclaimer = text("HUD COUNTERS ARE PREVIEW VALUES. The original game engine is not connected yet.",
            10, muted, false);
        disclaimer.setGravity(Gravity.CENTER);
        root.addView(disclaimer);
        scroll.addView(root);
        setContentView(scroll);
        hideSystemUi();
    }

    private void addActionRow(LinearLayout root, String[] labels, int[] ids) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        for (int i = 0; i < labels.length; i++) addActionButton(row, labels[i], ids[i]);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(48));
        lp.bottomMargin = dp(5);
        root.addView(row, lp);
    }

    private View makePad(String label, boolean look) {
        TextView pad = text(label + "\n\nDRAG", 15, white, true);
        pad.setGravity(Gravity.CENTER);
        pad.setBackgroundColor(panel2);
        pad.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            float x = 0f, y = 0f;
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                x = ((e.getX() / Math.max(1f, v.getWidth())) * 2f - 1f) * sensitivity;
                y = (1f - (e.getY() / Math.max(1f, v.getHeight())) * 2f) * sensitivity;
            }
            if (look) nativeSetAxes(0f, 0f, x, y);
            else nativeSetAxes(x, y, 0f, 0f);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                nativeSetAxes(0f, 0f, 0f, 0f);
            }
            return true;
        });
        return pad;
    }

    private void addActionButton(LinearLayout row, String label, int actionId) {
        Button b = button(label, false, () -> nativeSetAction(actionId, true));
        b.setTextSize(10);
        b.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) nativeSetAction(actionId, true);
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL)
                nativeSetAction(actionId, false);
            return true;
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1);
        lp.setMargins(dp(2), 0, dp(2), 0);
        row.addView(b, lp);
    }

    @Override protected void onResume() {
        super.onResume();
        hideSystemUi();
        if (gyroEnabled && gyro != null)
            sensors.registerListener(this, gyro, SensorManager.SENSOR_DELAY_GAME);
    }

    @Override protected void onPause() {
        if (sensors != null) sensors.unregisterListener(this);
        nativeSetAxes(0f, 0f, 0f, 0f);
        for (int i = 1; i <= 10; i++) nativeSetAction(i, false);
        super.onPause();
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (gyroEnabled && event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            nativeSetGyro(event.values[0] * sensitivity,
                          event.values[1] * sensitivity,
                          event.values[2] * sensitivity);
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
}
