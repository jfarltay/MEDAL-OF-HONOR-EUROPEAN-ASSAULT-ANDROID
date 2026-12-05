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
    private static final int REQUEST_GAME_ISO = 4102;
    private static final String PREFS = "moh_android_settings";
    private static final String KEY_GAME_TREE = "game_tree_uri";
    private static final String KEY_GAME_ISO = "game_iso_uri";

    static { System.loadLibrary("moh_android_bridge"); }

    private static native void nativeSetAxes(float moveX, float moveY, float lookX, float lookY);
    private static native void nativeSetGyro(float x, float y, float z);
    private static native void nativeSetAction(int action, boolean pressed);
    private static native String nativeGetStatus();

    private SensorManager sensors;
    private Sensor gyro;
    private SharedPreferences prefs;
    private Uri gameTreeUri;
    private Uri gameIsoUri;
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
        String savedIso = prefs.getString(KEY_GAME_ISO, null);
        if (savedIso != null) gameIsoUri = Uri.parse(savedIso);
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
        int buttonStyle = prefs == null ? 0 : prefs.getInt("button_style", 0);
        float cut = dp(8), round = dp(18), pill = dp(28), square = dp(3);
        if (buttonStyle == 1) {
            shape.setCornerRadius(round);
        } else if (buttonStyle == 2) {
            shape.setCornerRadius(square);
        } else if (buttonStyle == 3) {
            shape.setCornerRadius(pill);
        } else if (buttonStyle == 4) {
            shape.setCornerRadii(new float[]{cut,cut, round,round, cut,cut, round,round});
        } else {
            shape.setCornerRadii(new float[]{cut,cut, cut,cut, round,round, round,round});
        }
        shape.setStroke(dp(1), primary ? Color.rgb(238, 210, 154) : Color.rgb(105, 91, 67));
        b.setBackground(shape);
        int opacity = prefs == null ? 100 : prefs.getInt("button_opacity", 92);
        b.setAlpha(Math.max(0.3f, Math.min(1f, opacity / 100f)));
        int scale = prefs == null ? 100 : prefs.getInt("button_scale", 100);
        b.setMinHeight(dp(Math.max(38, Math.min(68, 50 * scale / 100))));
        b.setElevation(dp(3));
        b.setPadding(dp(10), dp(4), dp(10), dp(4));
        b.setLetterSpacing(0.02f);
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


    private boolean isArabic() {
        return prefs != null && "ar".equals(prefs.getString("language", "en"));
    }

    private String ui(String english, String arabic) {
        return isArabic() ? arabic : english;
    }

    private void toggleLanguage() {
        prefs.edit().putString("language", isArabic() ? "en" : "ar").apply();
        showHome();
    }

    private void animateCinematic(View hero, View crest, View title, TextView ticker) {
        hero.setAlpha(0f);
        hero.setTranslationY(dp(18));
        hero.animate().alpha(1f).translationY(0f).setDuration(850).start();
        crest.setRotation(-8f);
        crest.animate().rotation(8f).setDuration(1800).withEndAction(() ->
            crest.animate().rotation(-8f).setDuration(1800).start()).start();
        title.setAlpha(0.65f);
        title.animate().alpha(1f).setDuration(1300).start();
        ticker.setSelected(true);
        ticker.setAlpha(0.55f);
        ticker.animate().alpha(1f).setDuration(1400).start();
    }

    private void showHome() {
        LinearLayout root = column();
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = column();
        content.setPadding(dp(8), dp(8), dp(8), dp(8));

        Button language = button(ui("العربية  |  ENGLISH", "ENGLISH  |  العربية"), false, this::toggleLanguage);
        LinearLayout.LayoutParams languageLp = new LinearLayout.LayoutParams(-1, dp(42));
        languageLp.bottomMargin = dp(10);
        content.addView(language, languageLp);

        FrameLayout hero = new FrameLayout(this);
        GradientDrawable heroBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(48, 57, 55), Color.rgb(17, 26, 31), Color.rgb(8, 13, 18)});
        heroBg.setCornerRadius(dp(18));
        heroBg.setStroke(dp(1), Color.rgb(151, 119, 68));
        hero.setBackground(heroBg);
        LinearLayout heroText = new LinearLayout(this);
        heroText.setOrientation(LinearLayout.VERTICAL);
        heroText.setGravity(Gravity.CENTER);
        heroText.setPadding(dp(18), dp(20), dp(18), dp(20));
        TextView crest = text("✦  ★  ✦", 30, gold, true);
        crest.setGravity(Gravity.CENTER);
        heroText.addView(crest);
        TextView eyebrow = text(ui("FIELD OPERATIONS  •  ANDROID EDITION", "قيادة العمليات الميدانية • إصدار أندرويد"), 11, muted, true);
        eyebrow.setGravity(Gravity.CENTER);
        heroText.addView(eyebrow);
        TextView title = text("MEDAL OF HONOR", 27, white, true);
        title.setGravity(Gravity.CENTER);
        heroText.addView(title);
        TextView subtitle = text("EUROPEAN ASSAULT", 18, gold, true);
        subtitle.setGravity(Gravity.CENTER);
        heroText.addView(subtitle);
        TextView edition = text(ui("TACTICAL MOBILE COMMAND", "مركز القيادة التكتيكي"), 10, muted, true);
        edition.setGravity(Gravity.CENTER);
        heroText.addView(edition);
        hero.addView(heroText, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(-1, -2);
        heroLp.bottomMargin = dp(16);
        content.addView(hero, heroLp);

        TextView campaign = text(ui("OPERATION  •  EUROPEAN THEATRE", "العملية • الجبهة الأوروبية"), 13, gold, true);
        campaign.setGravity(Gravity.CENTER);
        addCard(content, campaign);

        TextView stats = text("HEALTH  100     AMMO  30 / 90     GRENADES  2\nMISSION STATUS  •  DATA CHECK REQUIRED",
            14, white, true);
        stats.setGravity(Gravity.CENTER);
        addCard(content, stats);

        homeStatus = text(getGameFolderStatus() + "\n\n" + nativeGetStatus(), 12, muted, false);
        addCard(content, homeStatus);

        addButton(content, ui("▶  MISSION BRIEFING / START CHECK", "▶  إحاطة المهمة / فحص التشغيل"), true, this::checkGameStart);
        addButton(content, ui("▣  SELECT GAME DATA FOLDER", "▣  اختيار مجلد ملفات اللعبة"), false, this::chooseGameFolder);
        addButton(content, ui("💿  SELECT GAME ISO FILE", "💿  اختيار ملف اللعبة ISO"), false, this::chooseGameIso);
        addButton(content, ui("◈  TACTICAL HUD & CONTROL LAYOUT", "◈  واجهة اللعب وتخطيط الأزرار"), false, this::showControls);
        addButton(content, ui("✥  CUSTOMIZE BUTTON APPEARANCE", "✥  تخصيص شكل أزرار التحكم"), false, this::showControlCustomization);
        addButton(content, ui("⚙  GRAPHICS & DEVICE SETTINGS", "⚙  إعدادات الرسومات والجهاز"), false, this::showSettings);
        addButton(content, ui("✚  CONTROL CALIBRATION", "✚  معايرة أزرار التحكم"), false, this::showControls);

        TextView note = text(
            ui("Current build: Android app foundation. The original game runtime is not connected yet.", "الإصدار الحالي: أساس تطبيق أندرويد. محرك اللعبة الأصلي لم يُدمج بعد."),
            12, muted, false);
        note.setGravity(Gravity.CENTER);
        content.addView(note);
        TextView ticker = text(ui("EUROPEAN FRONT  •  FIELD REPORT  •  OPERATION IN PROGRESS  •  ", "الجبهة الأوروبية • تقرير ميداني • العملية مستمرة • "), 11, gold, true);
        ticker.setSingleLine(true);
        ticker.setEllipsize(android.text.TextUtils.TruncateAt.MARQUEE);
        ticker.setMarqueeRepeatLimit(-1);
        LinearLayout.LayoutParams tickerLp = new LinearLayout.LayoutParams(-1, dp(30));
        tickerLp.bottomMargin = dp(8);
        content.addView(ticker, tickerLp);
        animateCinematic(hero, crest, title, ticker);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        hideSystemUi();
    }

    private String getGameFolderStatus() {
        String folder = gameTreeUri == null ? ui("GAME FOLDER: NOT SELECTED", "مجلد اللعبة: غير محدد") :
            (hasGameFiles(gameTreeUri) ? ui("GAME FOLDER: DEFAULT.XBE + DATA FOUND", "مجلد اللعبة: تم العثور على DEFAULT.XBE و DATA") : ui("GAME FOLDER: REQUIRED FILES NOT FOUND", "مجلد اللعبة: الملفات المطلوبة غير موجودة"));
        String iso = gameIsoUri == null ? ui("ISO: NOT SELECTED", "ملف ISO: غير محدد") : "ISO: " + getDisplayName(gameIsoUri);
        return folder + "\n" + iso;
    }

    private void chooseGameFolder() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_GAME_FOLDER);
    }

    private void chooseGameIso() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_GAME_ISO);
    }

    private String getDisplayName(Uri uri) {
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, new String[]{android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null);
            if (c != null && c.moveToFirst()) return c.getString(0);
        } catch (Exception ignored) { }
        finally { if (c != null) c.close(); }
        return "Selected file";
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_GAME_ISO && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                String name = getDisplayName(uri);
                if (name == null || !name.toLowerCase(java.util.Locale.ROOT).endsWith(".iso")) {
                    Toast.makeText(this, "Please select an .ISO file", Toast.LENGTH_LONG).show();
                    return;
                }
                try { getContentResolver().takePersistableUriPermission(uri,
                    data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Exception ignored) { }
                gameIsoUri = uri;
                prefs.edit().putString(KEY_GAME_ISO, uri.toString()).apply();
                showHome();
                Toast.makeText(this, "ISO selected. Runtime compatibility still needs to be added.", Toast.LENGTH_LONG).show();
                return;
            }
        }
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
        if ((gameTreeUri == null || !hasGameFiles(gameTreeUri)) && gameIsoUri == null) {
            new AlertDialog.Builder(this)
                .setTitle("Game files not ready")
                .setMessage("Select either the extracted game folder (DEFAULT.XBE + DATA) or an .ISO file.")
                .setPositiveButton("OK", null).show();
            return;
        }
        new AlertDialog.Builder(this)
            .setTitle("Game data detected")
            .setMessage("GAME SOURCE SELECTED. The Android Xbox-compatible engine, renderer and audio runtime are not integrated yet, so this build cannot launch the original mission. ISO selection is only file detection at this stage.")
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

        addButton(root, "✥  MOVE BUTTONS / CUSTOM LAYOUT", false, this::showLayoutEditor);
        addButton(root, "✥  EDIT BUTTON STYLE / SIZE / OPACITY", false, this::showControlCustomization);
        addGap(root, 8);
        addActionRow(root, new String[]{"JUMP", "HEAL", "ADRENALINE", "INTERACT"},
            new int[]{1, 2, 3, 4});
        addActionRow(root, new String[]{"FIRE", "AIM", "RELOAD", "GRENADE"},
            new int[]{5, 6, 7, 10});
        addActionRow(root, new String[]{"CROUCH", "PRONE"},
            new int[]{8, 9});
        addActionRow(root, new String[]{"SPRINT", "FLASHLIGHT", "MAP"},
            new int[]{11, 12, 13});
        addActionRow(root, new String[]{"INVENTORY", "SWITCH", "PAUSE"},
            new int[]{14, 15, 16});

        TextView disclaimer = text("HUD COUNTERS ARE PREVIEW VALUES. The original game engine is not connected yet.",
            10, muted, false);
        disclaimer.setGravity(Gravity.CENTER);
        root.addView(disclaimer);
        scroll.addView(root);
        setContentView(scroll);
        hideSystemUi();
    }

    private void showLayoutEditor() {
        FrameLayout canvas = new FrameLayout(this);
        canvas.setBackgroundColor(Color.rgb(9, 13, 18));
        TextView title = text("CUSTOM HUD LAYOUT  •  DRAG BUTTONS TO MOVE", 16, gold, true);
        title.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(-1, dp(54), Gravity.TOP);
        canvas.addView(title, titleLp);
        Button back = button("SAVE & RETURN", true, this::showControls);
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(dp(170), dp(48), Gravity.TOP | Gravity.END);
        backLp.setMargins(0, dp(58), dp(12), 0);
        canvas.addView(back, backLp);
        TextView help = text("Touch and hold a control, then drag it anywhere. Your layout is saved automatically.", 11, muted, false);
        help.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams helpLp = new FrameLayout.LayoutParams(-1, dp(36), Gravity.BOTTOM);
        canvas.addView(help, helpLp);
        setContentView(canvas);
        hideSystemUi();
        canvas.post(() -> {
            String[] names = {"MOVE", "LOOK", "FIRE", "AIM", "RELOAD", "JUMP", "HEAL", "ADRENALINE",
                "INTERACT", "GRENADE", "CROUCH", "PRONE", "SPRINT", "FLASHLIGHT", "MAP", "PAUSE"};
            int w = canvas.getWidth(), h = canvas.getHeight();
            int bw = dp(104), bh = dp(48);
            int usableH = Math.max(dp(100), h - dp(112));
            for (int i = 0; i < names.length; i++) {
                final int index = i;
                Button item = button(names[i], i == 2, () -> { });
                item.setTextSize(10);
                item.setAlpha(0.88f);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(bw, bh);
                float defaultX = (i % 4) / 3f;
                float defaultY = (i / 4) / 3f;
                float nx = prefs.getFloat("hud_x_" + i, defaultX);
                float ny = prefs.getFloat("hud_y_" + i, defaultY);
                lp.leftMargin = Math.max(0, Math.min(w - bw, (int)(nx * Math.max(1, w - bw))));
                lp.topMargin = dp(62) + Math.max(0, Math.min(usableH - bh, (int)(ny * Math.max(1, usableH - bh))));
                canvas.addView(item, lp);
                final float[] down = new float[2];
                final int[] origin = new int[2];
                item.setOnTouchListener((v, e) -> {
                    FrameLayout.LayoutParams p = (FrameLayout.LayoutParams)v.getLayoutParams();
                    if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        down[0] = e.getRawX(); down[1] = e.getRawY();
                        origin[0] = p.leftMargin; origin[1] = p.topMargin;
                        v.setElevation(dp(12));
                        return true;
                    }
                    if (e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                        int maxX = Math.max(0, canvas.getWidth() - v.getWidth());
                        int maxY = Math.max(dp(54), canvas.getHeight() - dp(48) - v.getHeight());
                        p.leftMargin = Math.max(0, Math.min(maxX, origin[0] + (int)(e.getRawX() - down[0])));
                        p.topMargin = Math.max(dp(54), Math.min(maxY, origin[1] + (int)(e.getRawY() - down[1])));
                        v.setLayoutParams(p);
                        return true;
                    }
                    if (e.getActionMasked() == MotionEvent.ACTION_UP || e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                        int maxX = Math.max(1, canvas.getWidth() - v.getWidth());
                        int maxY = Math.max(1, canvas.getHeight() - dp(48) - v.getHeight());
                        prefs.edit().putFloat("hud_x_" + index, p.leftMargin / (float)maxX)
                            .putFloat("hud_y_" + index, Math.max(0, p.topMargin - dp(54)) / (float)maxY).apply();
                        v.setElevation(dp(3));
                        return true;
                    }
                    return true;
                });
            }
        });
    }

    private void showControlCustomization() {
        LinearLayout root = column();
        addButton(root, "← BACK TO HUD", false, this::showControls);
        root.addView(text("CONTROL BUTTON WORKSHOP", 22, white, true));
        addGap(root, 10);
        root.addView(text("BUTTON SHAPE", 15, gold, true));
        String[] styles = {"BEVELED MILITARY", "ROUNDED", "SQUARE", "PILL", "ASYMMETRIC TACTICAL"};
        int selected = prefs.getInt("button_style", 0);
        for (int i = 0; i < styles.length; i++) {
            final int style = i;
            addButton(root, (selected == i ? "✓  " : "") + styles[i], selected == i, () -> {
                prefs.edit().putInt("button_style", style).apply();
                showControlCustomization();
            });
        }
        addGap(root, 8);
        root.addView(text("BUTTON SIZE", 15, gold, true));
        SeekBar size = new SeekBar(this);
        size.setMax(60);
        size.setProgress(prefs.getInt("button_scale", 100) - 70);
        size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int value, boolean user) { }
            public void onStartTrackingTouch(SeekBar b) { }
            public void onStopTrackingTouch(SeekBar b) {
                prefs.edit().putInt("button_scale", b.getProgress() + 70).apply();
            }
        });
        root.addView(size);
        addGap(root, 8);
        root.addView(text("BUTTON TRANSPARENCY / OPACITY", 15, gold, true));
        SeekBar opacity = new SeekBar(this);
        opacity.setMax(70);
        opacity.setProgress(prefs.getInt("button_opacity", 92) - 30);
        opacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int value, boolean user) { }
            public void onStartTrackingTouch(SeekBar b) { }
            public void onStopTrackingTouch(SeekBar b) {
                prefs.edit().putInt("button_opacity", b.getProgress() + 30).apply();
            }
        });
        root.addView(opacity);
        addGap(root, 10);
        addButton(root, "APPLY TO HUD", true, this::showControls);
        root.addView(text("Each control now uses its own action icon. Choose a shape above; size and opacity apply to the on-screen controls.", 12, muted, false));
        addGap(root, 8);
        root.addView(text("ICON PREVIEW", 15, gold, true));
        LinearLayout preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.HORIZONTAL);
        String[] previewNames = {"FIRE", "AIM", "RELOAD"};
        int[] previewIds = {5, 6, 7};
        for (int i = 0; i < previewNames.length; i++) {
            Button sample = button(actionIcon(previewIds[i]) + "  " + previewNames[i], i == 0, () -> { });
            sample.setTextSize(10);
            preview.addView(sample, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        root.addView(preview);
        setContentView(root);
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

    private String actionIcon(int actionId) {
        switch (actionId) {
            case 1: return "⬆";
            case 2: return "✚";
            case 3: return "⚡";
            case 4: return "✋";
            case 5: return "✦";
            case 6: return "◎";
            case 7: return "↻";
            case 8: return "▾";
            case 9: return "⌄";
            case 10: return "✹";
            case 11: return "➤";
            case 12: return "☼";
            case 13: return "▤";
            case 14: return "▣";
            case 15: return "⇄";
            case 16: return "Ⅱ";
            default: return "•";
        }
    }

    private void addActionButton(LinearLayout row, String label, int actionId) {
        Button b = button(actionIcon(actionId) + "  " + label, actionId == 5, () -> nativeSetAction(actionId, true));
        b.setTextSize(10);
        b.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) nativeSetAction(actionId, true);
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL)
                nativeSetAction(actionId, false);
            return true;
        });
        int scale = prefs.getInt("button_scale", 100);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(Math.max(34, Math.min(64, 44 * scale / 100))), 1);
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
        for (int i = 1; i <= 16; i++) nativeSetAction(i, false);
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
