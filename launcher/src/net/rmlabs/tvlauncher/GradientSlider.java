package net.rmlabs.tvlauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.KeyEvent;
import android.view.View;

/**
 * A horizontal gradient bar that behaves like a D-pad slider: LEFT/RIGHT move
 * a thumb across a gradient and report a 0..1 value. Used for hue (rainbow),
 * saturation, and lightness; the gradient colors are set by the host and
 * updated as the other channels change.
 */
public class GradientSlider extends View {

    public interface OnChange { void onChange(GradientSlider s, float value); }

    private float value = 0f;             // 0..1
    private float step = 0.02f;
    private int[] colors = { 0xFF000000, 0xFFFFFFFF };
    private boolean checker = false;      // draw a checkerboard behind (for alpha)
    private OnChange listener;

    private final Paint checkPaint = new Paint();
    private final Path clipPath = new Path();
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumb = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint focus = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float density;

    public GradientSlider(Context c) {
        super(c);
        density = c.getResources().getDisplayMetrics().density;
        setFocusable(true);
        setFocusableInTouchMode(false);
        thumb.setColor(0xFFFFFFFF);
        thumbRing.setStyle(Paint.Style.STROKE);
        thumbRing.setStrokeWidth(dp(2));
        thumbRing.setColor(0xCC000000);
        focus.setStyle(Paint.Style.STROKE);
        focus.setStrokeWidth(dp(3));
        focus.setColor(0xFF4C8DFF);
    }

    public void setOnChangeListener(OnChange l) { listener = l; }
    public void setStep(float s) { step = s; }
    public void setChecker(boolean c) { checker = c; invalidate(); }
    public float getValue() { return value; }

    public void setValue(float v) {
        value = clamp(v);
        invalidate();
    }

    public void setColors(int[] c) {
        if (c != null && c.length >= 2) colors = c;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        float pad = dp(16);
        float trackH = dp(26);
        float cy = h / 2f;
        float left = pad, right = w - pad;
        rect.set(left, cy - trackH / 2, right, cy + trackH / 2);
        float r = trackH / 2;

        if (checker) {
            canvas.save();
            clipPath.reset();
            clipPath.addRoundRect(rect, r, r, Path.Direction.CW);
            canvas.clipPath(clipPath);
            drawChecker(canvas, rect);
            canvas.restore();
        }

        track.setShader(new LinearGradient(left, 0, right, 0, colors, null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, r, r, track);
        track.setShader(null);

        if (isFocused()) {
            float fo = dp(5);
            RectF fr = new RectF(left - fo, cy - trackH / 2 - fo, right + fo, cy + trackH / 2 + fo);
            canvas.drawRoundRect(fr, r + fo, r + fo, focus);
        }

        float tx = left + value * (right - left);
        float tr = dp(15);
        canvas.drawCircle(tx, cy, tr, thumb);
        canvas.drawCircle(tx, cy, tr, thumbRing);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT)  { bump(-step); return true; }
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { bump(+step); return true; }
        return super.onKeyDown(keyCode, event);
    }

    private void drawChecker(Canvas canvas, RectF area) {
        float cell = dp(8);
        int cols = (int) Math.ceil(area.width() / cell);
        int rows = (int) Math.ceil(area.height() / cell);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                checkPaint.setColor(((r + c) & 1) == 0 ? 0xFFCFCFCF : 0xFF8C8C8C);
                float x = area.left + c * cell, y = area.top + r * cell;
                canvas.drawRect(x, y, Math.min(x + cell, area.right),
                        Math.min(y + cell, area.bottom), checkPaint);
            }
        }
    }

    private void bump(float d) {
        float nv = clamp(value + d);
        if (nv != value) {
            value = nv;
            invalidate();
            if (listener != null) listener.onChange(this, value);
        }
    }

    @Override
    protected void onFocusChanged(boolean gained, int dir, android.graphics.Rect prev) {
        super.onFocusChanged(gained, dir, prev);
        invalidate();
    }

    private static float clamp(float v) { return v < 0 ? 0 : (v > 1 ? 1 : v); }
    private int dp(float v) { return Math.round(v * density); }
}
