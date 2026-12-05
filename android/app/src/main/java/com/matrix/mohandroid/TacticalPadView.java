package com.matrix.mohandroid;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

public final class TacticalPadView extends View {
    public interface AxisListener { void onAxes(float x, float y); }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String label;
    private final boolean lookMode;
    private AxisListener listener;
    private float centerX, centerY, knobX, knobY, radius;
    private float lastX, lastY;
    private boolean active;

    public TacticalPadView(Context context, String label, boolean lookMode) {
        super(context);
        this.label = label;
        this.lookMode = lookMode;
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setAxisListener(AxisListener listener) { this.listener = listener; }

    private void geometry() {
        centerX = getWidth() * 0.5f;
        centerY = getHeight() * 0.56f;
        radius = Math.max(24f, Math.min(getWidth(), getHeight()) * 0.34f);
        if (!active) { knobX = centerX; knobY = centerY; }
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        geometry();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xCC17232D);
        canvas.drawRoundRect(new RectF(2, 2, getWidth()-2, getHeight()-2), 22, 22, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3f);
        paint.setColor(0xFF9B8054);
        canvas.drawCircle(centerX, centerY, radius, paint);
        paint.setColor(0x665D7180);
        canvas.drawCircle(centerX, centerY, radius * 0.62f, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFE0BD7C);
        canvas.drawCircle(knobX, knobY, radius * 0.36f, paint);
        paint.setColor(0xFF18232C);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(13f * getResources().getDisplayMetrics().density);
        paint.setFakeBoldText(true);
        canvas.drawText(label, centerX, Math.max(18, getHeight() * 0.16f), paint);
        paint.setFakeBoldText(false);
        paint.setTextSize(9f * getResources().getDisplayMetrics().density);
        paint.setColor(0xFFB9C1C8);
        canvas.drawText(lookMode ? "DRAG TO LOOK" : "MOVE", centerX, getHeight() - 12, paint);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX(), y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                active = true;
                lastX = x; lastY = y;
                if (lookMode) {
                    knobX = centerX; knobY = centerY;
                } else updateStick(x, y);
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (lookMode) {
                    float dx = (x - lastX) / Math.max(1f, radius);
                    float dy = (lastY - y) / Math.max(1f, radius);
                    if (listener != null) listener.onAxes(clamp(dx * 2.2f), clamp(dy * 2.2f));
                    lastX = x; lastY = y;
                } else updateStick(x, y);
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                active = false;
                knobX = centerX; knobY = centerY;
                if (listener != null) listener.onAxes(0f, 0f);
                invalidate();
                performClick();
                return true;
        }
        return true;
    }

    private void updateStick(float x, float y) {
        float dx = x - centerX, dy = y - centerY;
        float length = (float)Math.sqrt(dx*dx + dy*dy);
        if (length > radius) { dx = dx * radius / length; dy = dy * radius / length; }
        knobX = centerX + dx; knobY = centerY + dy;
        if (listener != null) listener.onAxes(clamp(dx / radius), clamp(-dy / radius));
    }

    private float clamp(float value) { return Math.max(-1f, Math.min(1f, value)); }

    @Override public boolean performClick() {
        super.performClick();
        return true;
    }
}