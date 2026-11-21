package net.rmlabs.tvlauncher;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Prototype pop-up colour picker: preview, hue/saturation/lightness gradient
 * sliders, a shared row of favourite swatches (long-press to store), and
 * cancel/confirm. Returns the chosen 0xRRGGBB in result extra "color".
 */
public class ColorPickerActivity extends Activity {

    public static final String EXTRA_COLOR = "color";
    private static final String PREF_FAVS = "ui_fav_colors";
    private static final int FAV_SLOTS = 7;

    private float h = 210f, s = 1f, l = 0.5f;   // HSL state
    private float a = 1f;                        // 1 = opaque, 0 = fully transparent

    private View preview;
    private TextView hexLabel;
    private GradientSlider hueS, satS, lightS, transS;
    private final View[] favViews = new View[FAV_SLOTS];
    private float density;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        density = getResources().getDisplayMetrics().density;

        int initial = getIntent().getIntExtra(EXTRA_COLOR, 0x4C8DFF) & 0xFFFFFF;
        a = getIntent().getIntExtra("alpha", 255) / 255f;
        float[] hsl = rgbToHsl(initial);
        h = hsl[0]; s = hsl[1]; l = hsl[2];

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipChildren(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xF21A1F27);
        bg.setCornerRadius(dp(18));
        card.setBackground(bg);
        card.setPadding(dp(28), dp(16), dp(28), dp(16));

        // preview + hex
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        preview = new View(this);
        preview.setClipToOutline(true);
        preview.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline o) {
                o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(10));
            }
        });
        LinearLayout.LayoutParams pvp = new LinearLayout.LayoutParams(dp(84), dp(46));
        pvp.rightMargin = dp(18);
        TextView title = new TextView(this);
        title.setText("Color");
        title.setTextColor(0xFFF2F5F8);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        hexLabel = new TextView(this);
        hexLabel.setTextColor(0xFF9AA7B4);
        hexLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(title);
        titles.addView(hexLabel);
        top.addView(preview, pvp);
        top.addView(titles);
        card.addView(top, wrap());

        // sliders
        hueS   = addSlider(card, "Hue");
        satS   = addSlider(card, "Saturation");
        lightS = addSlider(card, "Lightness");
        transS = addSlider(card, "Transparency");
        hueS.setStep(1f / 90f);   // a touch faster across the rainbow
        hueS.setColors(hueRamp());
        hueS.setValue(h / 360f);
        satS.setValue(s);
        lightS.setValue(l);
        transS.setChecker(true);
        transS.setValue(1f - a);   // left = opaque, right = fully transparent

        hueS.setOnChangeListener(new GradientSlider.OnChange() {
            @Override public void onChange(GradientSlider sl, float v) { h = v * 360f; updateColor(); }
        });
        satS.setOnChangeListener(new GradientSlider.OnChange() {
            @Override public void onChange(GradientSlider sl, float v) { s = v; updateColor(); }
        });
        lightS.setOnChangeListener(new GradientSlider.OnChange() {
            @Override public void onChange(GradientSlider sl, float v) { l = v; updateColor(); }
        });
        transS.setOnChangeListener(new GradientSlider.OnChange() {
            @Override public void onChange(GradientSlider sl, float v) { a = 1f - v; updateColor(); }
        });

        // favourites
        TextView favLabel = new TextView(this);
        favLabel.setText("Favorites  (long-press to save)");
        favLabel.setTextColor(0xFF9AA7B4);
        favLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        LinearLayout.LayoutParams fll = wrap(); fll.topMargin = dp(10); fll.bottomMargin = dp(6);
        card.addView(favLabel, fll);

        LinearLayout favRow = new LinearLayout(this);
        favRow.setOrientation(LinearLayout.HORIZONTAL);
        favRow.setClipChildren(false);
        favRow.setClipToPadding(false);
        int[] favs = loadFavs();
        for (int i = 0; i < FAV_SLOTS; i++) {
            final int idx = i;
            View box = new View(this);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(58), dp(40));
            bp.rightMargin = dp(12);
            box.setFocusable(true);
            box.setForeground(focusFrame());    // highlight frame when focused
            box.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override public void onFocusChange(View v, boolean f) {
                    float sc = f ? 1.12f : 1f;
                    v.animate().scaleX(sc).scaleY(sc).setDuration(120).start();
                }
            });
            box.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { loadFavInto(idx); }
            });
            box.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) { storeFav(idx); return true; }
            });
            favViews[i] = box;
            favRow.addView(box, bp);
        }
        card.addView(favRow, wrap());
        renderFavs(favs);

        // actions
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams al = wrap(); al.topMargin = dp(12);
        Button confirm = pill("Confirm");
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent r = new Intent();
                r.putExtra(EXTRA_COLOR, currentRgb());
                r.putExtra("alpha", Math.round(a * 255));
                setResult(RESULT_OK, r);
                finish();
            }
        });
        Button cancel = pill("Cancel");
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        actions.addView(confirm);
        View sp = new View(this);
        actions.addView(sp, new LinearLayout.LayoutParams(dp(14), 1));
        actions.addView(cancel);
        card.addView(actions, al);

        card.setLayoutParams(new ViewGroup.LayoutParams(dp(720), ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(card);
        updateColor();
        hueS.requestFocus();
    }

    // -------------------------------------------------------- color plumbing

    private int currentRgb() { return hslToRgb(h, s, l); }
    private int currentArgb() { return (Math.round(a * 255) << 24) | currentRgb(); }

    private void updateColor() {
        int rgb = currentRgb();
        preview.setBackground(previewBg(currentArgb()));
        int pct = Math.round((1f - a) * 100);
        hexLabel.setText(String.format("#%06X", rgb) + (pct > 0 ? "  ·  " + pct + "% clear" : ""));
        // saturation ramp depends on hue + lightness; lightness ramp on hue + sat
        satS.setColors(new int[]{ 0xFF000000 | hslToRgb(h, 0f, l), 0xFF000000 | hslToRgb(h, 1f, l) });
        lightS.setColors(new int[]{ 0xFF000000, 0xFF000000 | hslToRgb(h, s, 0.5f), 0xFFFFFFFF });
        // transparency ramp: opaque -> fully transparent for the current colour
        transS.setColors(new int[]{ 0xFF000000 | rgb, 0x00000000 | rgb });
    }

    private int[] hueRamp() {
        int[] r = new int[7];
        for (int i = 0; i < 7; i++) r[i] = 0xFF000000 | hslToRgb(i * 60f, 1f, 0.5f);
        return r;
    }

    // ------------------------------------------------------------ favourites

    private SharedPreferences prefs() { return getSharedPreferences("trap", MODE_PRIVATE); }

    private int[] loadFavs() {
        int[] out = new int[FAV_SLOTS];
        for (int i = 0; i < FAV_SLOTS; i++) out[i] = -1;
        String s = prefs().getString(PREF_FAVS, "");
        String[] parts = s.split(",");
        for (int i = 0; i < FAV_SLOTS && i < parts.length; i++) {
            if (!parts[i].isEmpty() && !"-".equals(parts[i])) {
                try { out[i] = Integer.parseInt(parts[i], 16) & 0xFFFFFF; } catch (Exception ignored) {}
            }
        }
        return out;
    }

    private void saveFavs(int[] favs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < FAV_SLOTS; i++) {
            if (i > 0) sb.append(',');
            sb.append(favs[i] < 0 ? "-" : String.format("%06X", favs[i]));
        }
        prefs().edit().putString(PREF_FAVS, sb.toString()).apply();
    }

    private void renderFavs(int[] favs) {
        for (int i = 0; i < FAV_SLOTS; i++) {
            View box = favViews[i];
            if (favs[i] < 0) box.setBackground(emptySwatch());
            else box.setBackground(swatch(0xFF000000 | favs[i]));
            box.setTag(favs[i]);
        }
    }

    private void loadFavInto(int idx) {
        int[] favs = loadFavs();
        if (favs[idx] < 0) return;
        float[] hsl = rgbToHsl(favs[idx]);
        h = hsl[0]; s = hsl[1]; l = hsl[2];
        hueS.setValue(h / 360f); satS.setValue(s); lightS.setValue(l);
        updateColor();
    }

    private void storeFav(int idx) {
        int[] favs = loadFavs();
        favs[idx] = currentRgb();
        saveFavs(favs);
        renderFavs(favs);
        Toast.makeText(this, "Saved favorite", Toast.LENGTH_SHORT).show();
    }

    // ---------------------------------------------------------------- views

    private GradientSlider addSlider(LinearLayout parent, String name) {
        TextView t = new TextView(this);
        t.setText(name);
        t.setTextColor(0xFF9AA7B4);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        LinearLayout.LayoutParams tl = wrap(); tl.topMargin = dp(8);
        parent.addView(t, tl);
        GradientSlider sl = new GradientSlider(this);
        parent.addView(sl, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(42)));
        return sl;
    }

    private GradientDrawable swatch(int argb) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(argb); g.setCornerRadius(dp(10));
        g.setStroke(dp(1), 0x66FFFFFF);
        return g;
    }

    /** Preview background: color over a checkerboard so transparency is visible. */
    private Drawable previewBg(int argb) {
        return new LayerDrawable(new Drawable[]{ checkerTile(), swatch(argb) });
    }

    private Drawable checkerTile() {
        int c = dp(8);
        Bitmap bm = Bitmap.createBitmap(c * 2, c * 2, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        Paint p = new Paint();
        p.setColor(0xFFCFCFCF); cv.drawRect(0, 0, c * 2, c * 2, p);
        p.setColor(0xFF8C8C8C); cv.drawRect(0, 0, c, c, p); cv.drawRect(c, c, c * 2, c * 2, p);
        BitmapDrawable bd = new BitmapDrawable(getResources(), bm);
        bd.setTileModeXY(Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        return bd;
    }

    private GradientDrawable emptySwatch() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(0x11FFFFFF); g.setCornerRadius(dp(10));
        g.setStroke(dp(2), 0x55FFFFFF);
        return g;
    }

    /** Transparent-fill drawable with a bright border only when focused. */
    private Drawable focusFrame() {
        GradientDrawable foc = new GradientDrawable();
        foc.setColor(0x00000000); foc.setCornerRadius(dp(10));
        foc.setStroke(dp(3), 0xFFFFFFFF);
        GradientDrawable none = new GradientDrawable();
        none.setColor(0x00000000);
        android.graphics.drawable.StateListDrawable sld = new android.graphics.drawable.StateListDrawable();
        sld.addState(new int[]{ android.R.attr.state_focused }, foc);
        sld.addState(new int[]{}, none);
        return sld;
    }

    private Button pill(String s) {
        Button b = new Button(this);
        b.setText(s); b.setAllCaps(false);
        b.setTextColor(0xFFF2F5F8); b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(0xFF1C2430); normal.setCornerRadius(dp(24));
        GradientDrawable foc = new GradientDrawable();
        foc.setColor(0xFF4C8DFF); foc.setCornerRadius(dp(24));
        android.graphics.drawable.StateListDrawable sld = new android.graphics.drawable.StateListDrawable();
        sld.addState(new int[]{ android.R.attr.state_focused }, foc);
        sld.addState(new int[]{}, normal);
        b.setBackground(sld);
        b.setPadding(dp(30), dp(12), dp(30), dp(12));
        return b;
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(float v) { return Math.round(v * density); }

    // ------------------------------------------------------------ HSL <-> RGB

    static float[] rgbToHsl(int rgb) {
        float r = ((rgb >> 16) & 0xFF) / 255f, g = ((rgb >> 8) & 0xFF) / 255f, b = (rgb & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float l = (max + min) / 2f, hh, ss;
        if (max == min) { hh = 0; ss = 0; }
        else {
            float d = max - min;
            ss = l > 0.5f ? d / (2 - max - min) : d / (max + min);
            if (max == r)      hh = (g - b) / d + (g < b ? 6 : 0);
            else if (max == g) hh = (b - r) / d + 2;
            else               hh = (r - g) / d + 4;
            hh *= 60;
        }
        return new float[]{ hh, ss, l };
    }

    static int hslToRgb(float h, float s, float l) {
        float r, g, b;
        if (s == 0) { r = g = b = l; }
        else {
            float q = l < 0.5f ? l * (1 + s) : l + s - l * s;
            float p = 2 * l - q;
            float hn = h / 360f;
            r = hue2rgb(p, q, hn + 1f / 3f);
            g = hue2rgb(p, q, hn);
            b = hue2rgb(p, q, hn - 1f / 3f);
        }
        return (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
    }

    private static float hue2rgb(float p, float q, float t) {
        if (t < 0) t += 1;
        if (t > 1) t -= 1;
        if (t < 1f / 6f) return p + (q - p) * 6 * t;
        if (t < 1f / 2f) return q;
        if (t < 2f / 3f) return p + (q - p) * (2f / 3f - t) * 6;
        return p;
    }
}
