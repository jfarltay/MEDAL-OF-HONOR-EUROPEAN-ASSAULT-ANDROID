package com.matrix.mohandroid;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MainActivity extends Activity implements SensorEventListener {
    static { System.loadLibrary("moh_android_bridge"); }

    private static native void nativeSetAxes(float moveX, float moveY, float lookX, float lookY);
    private static native void nativeSetGyro(float x, float y, float z);
    private static native String nativeGetStatus();

    private SensorManager sensors;
    private Sensor gyro;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemUi();

        sensors = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        gyro = sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(24, 20, 24, 20);
        root.setBackgroundColor(Color.rgb(12, 16, 22));

        TextView title = new TextView(this);
        title.setText("MEDAL OF HONOR\nEUROPEAN ASSAULT");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("ANDROID FOUNDATION");
        subtitle.setTextColor(Color.rgb(190, 160, 105));
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);

        TextView status = new TextView(this);
        status.setText(nativeGetStatus());
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(12);
        status.setGravity(Gravity.CENTER);

        LinearLayout pads = new LinearLayout(this);
        pads.setOrientation(LinearLayout.HORIZONTAL);
        pads.setGravity(Gravity.CENTER);
        View movement = makePad("MOVEMENT", false);
        View camera = makePad("CAMERA", true);
        pads.addView(movement, new LinearLayout.LayoutParams(0, 220, 1));
        pads.addView(camera, new LinearLayout.LayoutParams(0, 220, 1));

        root.addView(title);
        root.addView(subtitle);
        root.addView(status);
        root.addView(pads, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    private View makePad(String label, boolean look) {
        TextView pad = new TextView(this);
        pad.setText(label + "\n\nTouch and drag");
        pad.setTextColor(Color.WHITE);
        pad.setTextSize(14);
        pad.setGravity(Gravity.CENTER);
        pad.setBackgroundColor(Color.rgb(35, 45, 58));
        pad.setOnTouchListener((v, e) -> {
            float x = 0f, y = 0f;
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN ||
                e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                x = (e.getX() / Math.max(1f, v.getWidth())) * 2f - 1f;
                y = 1f - (e.getY() / Math.max(1f, v.getHeight())) * 2f;
            }
            if (look) nativeSetAxes(0f, 0f, x, y);
            else nativeSetAxes(x, y, 0f, 0f);
            if (e.getActionMasked() == MotionEvent.ACTION_UP ||
                e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                nativeSetAxes(0f, 0f, 0f, 0f);
            }
            return true;
        });
        return pad;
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

    @Override protected void onResume() {
        super.onResume();
        hideSystemUi();
        if (gyro != null) sensors.registerListener(this, gyro, SensorManager.SENSOR_DELAY_GAME);
    }

    @Override protected void onPause() {
        if (sensors != null) sensors.unregisterListener(this);
        super.onPause();
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            nativeSetGyro(event.values[0], event.values[1], event.values[2]);
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
}
