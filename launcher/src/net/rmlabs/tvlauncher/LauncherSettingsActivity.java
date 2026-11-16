package net.rmlabs.tvlauncher;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

/**
 * On-screen launcher appearance settings: icon size, bar position, element
 * colors + opacity, and ambient timeout. Writes UiConfig and tells the running
 * launcher to re-apply immediately.
 */
public class LauncherSettingsActivity extends Activity {

    private static final int BG      = 0xFF0E1116;
    private static final int TILE    = 0xFF1C2430;
    private static final int ACCENT  = 0xFF4C8DFF;
    private static final int TEXT    = 0xFFF2F5F8;
    private static final int DIM     = 0xFF9AA7B4;
    private static final int[] SWATCHES = {
        0xFFFFFF, 0x000000, 0x0F7BFF, 0xE0443C, 0x2FA84F, 0xE8B23A, 0x9B59B6
    };

    private SeekBar sizeSeek, barSeek;
    private ColorEditor timeEd, tileEd, hlEd, scrimEd;
    private EditText ambientEt;
    private View firstFocus;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        UiConfig c = UiConfig.load(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);
        scroll.setFocusable(false);
        int pad = dp(56);
        scroll.setPadding(pad, dp(36), pad, dp(44));
        scroll.setClipToPadding(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(root, mw());

        title(root, "Launcher");

        section(root, "LAYOUT");
        sizeSeek = slider(root, "Icon size", 100, 240, c.tileWidthDp, "dp");
        barSeek  = slider(root, "Bar position (0 = bottom, 100 = top)", 0, 100, c.barPos, "");

        section(root, "COLORS");
        timeEd  = colorEditor(root, "Time",      c.timeColor,  c.timeOpacity);
        tileEd  = colorEditor(root, "Tiles",     c.tileColor,  c.tileOpacity);
        hlEd    = colorEditor(root, "Highlight", c.hlColor,    c.hlOpacity);
        scrimEd = colorEditor(root, "Scrim",     c.scrimColor, c.scrimOpacity);

        section(root, "AMBIENT");
        label(root, "Ambient timeout (seconds, 0 = disabled)");
        ambientEt = new EditText(this);
        styleInput(ambientEt);
        ambientEt.setInputType(InputType.TYPE_CLASS_NUMBER);
        ambientEt.setText(String.valueOf(c.ambientSec));
        root.addView(ambientEt, mw());

        // actions
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams alp = mw();
        alp.topMargin = dp(26);
        root.addView(actions, alp);

        Button wp = pill("Wallpaper settings");
        wp.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(LauncherSettingsActivity.this, WallpaperSettingsActivity.class));
            }
        });
        Button save = pill("Save & Apply");
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { save(); }
        });
        Button cancel = pill("Cancel");
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        actions.addView(wp);
        actions.addView(space());
        actions.addView(save);
        actions.addView(space());
        actions.addView(cancel);

        setContentView(scroll);
        if (firstFocus != null) firstFocus.requestFocus();
    }

    private void save() {
        UiConfig c = new UiConfig();
        c.tileWidthDp = 100 + sizeSeek.getProgress();
        c.barPos      = barSeek.getProgress();
        c.timeColor   = timeEd.rgb();   c.timeOpacity  = timeEd.opacity();
        c.tileColor   = tileEd.rgb();   c.tileOpacity  = tileEd.opacity();
        c.hlColor     = hlEd.rgb();     c.hlOpacity    = hlEd.opacity();
        c.scrimColor  = scrimEd.rgb();  c.scrimOpacity = scrimEd.opacity();
        int sec = 0;
        try { sec = Integer.parseInt(ambientEt.getText().toString().trim()); } catch (Exception ignored) {}
        c.ambientSec = Math.max(0, sec);
        c.save(this);

        Intent changed = new Intent(ConfigReceiver.ACTION_CHANGED).setPackage(getPackageName());
        sendBroadcast(changed);
        Toast.makeText(this, "Launcher settings saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    // ---------------------------------------------------------- UI builders

    private void title(LinearLayout p, String s) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextColor(TEXT);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
        p.addView(t);
    }

    private void section(LinearLayout p, String s) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextColor(ACCENT);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = mw();
        lp.topMargin = dp(26); lp.bottomMargin = dp(8);
        p.addView(t, lp);
    }

    private void label(LinearLayout p, String s) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextColor(DIM);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        LinearLayout.LayoutParams lp = mw();
        lp.topMargin = dp(14); lp.bottomMargin = dp(6);
        p.addView(t, lp);
    }

    private SeekBar slider(LinearLayout p, String lbl, final int lo, int hi, int val, final String unit) {
        label(p, lbl);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        final SeekBar sb = new SeekBar(this);
        sb.setMax(hi - lo);
        sb.setProgress(Math.max(0, Math.min(hi - lo, val - lo)));
        LinearLayout.LayoutParams sbp =
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        final TextView valTv = new TextView(this);
        valTv.setTextColor(TEXT);
        valTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        valTv.setMinWidth(dp(70));
        valTv.setGravity(Gravity.END);
        valTv.setText((lo + sb.getProgress()) + unit);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int prog, boolean u) {
                valTv.setText((lo + prog) + unit);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        row.addView(sb, sbp);
        row.addView(valTv);
        p.addView(row, mw());
        if (firstFocus == null) firstFocus = sb;
        return sb;
    }

    private ColorEditor colorEditor(LinearLayout p, String name, int rgb, int opacity) {
        label(p, name);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        final View preview = new View(this);
        LinearLayout.LayoutParams pvp = new LinearLayout.LayoutParams(dp(54), dp(40));
        pvp.rightMargin = dp(16);

        final EditText hex = new EditText(this);
        styleInput(hex);
        hex.setInputType(InputType.TYPE_CLASS_TEXT);
        hex.setText(String.format("#%06X", rgb & 0xFFFFFF));
        LinearLayout.LayoutParams hexp = new LinearLayout.LayoutParams(dp(150), ViewGroup.LayoutParams.WRAP_CONTENT);
        hexp.rightMargin = dp(16);

        final SeekBar op = new SeekBar(this);
        op.setMax(100); op.setProgress(opacity);
        LinearLayout.LayoutParams opp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        final TextView opTv = new TextView(this);
        opTv.setTextColor(TEXT); opTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        opTv.setMinWidth(dp(64)); opTv.setGravity(Gravity.END);
        opTv.setText(opacity + "%");

        final ColorEditor ed = new ColorEditor(hex, op, preview, rgb);
        Runnable upd = new Runnable() {
            @Override public void run() {
                preview.setBackground(previewSwatch(UiConfig.argb(ed.rgb(), op.getProgress())));
            }
        };
        hex.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c2) {}
            public void onTextChanged(CharSequence s, int a, int b2, int c2) {}
            public void afterTextChanged(Editable e) { upd.run(); }
        });
        op.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int prog, boolean u) {
                opTv.setText(prog + "%"); upd.run();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        upd.run();

        row.addView(preview, pvp);
        row.addView(hex, hexp);
        row.addView(op, opp);
        row.addView(opTv);
        p.addView(row, mw());

        // preset swatches
        LinearLayout sw = new LinearLayout(this);
        sw.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams swp = mw(); swp.topMargin = dp(8);
        for (final int preset : SWATCHES) {
            View chip = new View(this);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(44), dp(32));
            cp.rightMargin = dp(10);
            chip.setBackground(previewSwatch(0xFF000000 | preset));
            chip.setFocusable(true);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { hex.setText(String.format("#%06X", preset)); }
            });
            sw.addView(chip, cp);
        }
        p.addView(sw, swp);
        return ed;
    }

    private GradientDrawable previewSwatch(int argb) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(argb);
        g.setCornerRadius(dp(8));
        g.setStroke(dp(1), 0x55FFFFFF);
        return g;
    }

    private void styleInput(EditText e) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(TILE); g.setCornerRadius(dp(10)); g.setStroke(dp(1), 0x33FFFFFF);
        e.setBackground(g);
        e.setTextColor(TEXT);
        e.setPadding(dp(16), dp(14), dp(16), dp(14));
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        e.setSingleLine(true);
    }

    private Button pill(String s) {
        Button b = new Button(this);
        b.setText(s); b.setAllCaps(false);
        b.setTextColor(TEXT); b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(TILE); normal.setCornerRadius(dp(24));
        GradientDrawable foc = new GradientDrawable();
        foc.setColor(ACCENT); foc.setCornerRadius(dp(24));
        android.graphics.drawable.StateListDrawable sld = new android.graphics.drawable.StateListDrawable();
        sld.addState(new int[]{ android.R.attr.state_focused }, foc);
        sld.addState(new int[]{}, normal);
        b.setBackground(sld);
        b.setPadding(dp(28), dp(12), dp(28), dp(12));
        return b;
    }

    private View space() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(14), 1));
        return v;
    }

    private LinearLayout.LayoutParams mw() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    /** Holds a color editor's widgets; reads the current rgb + opacity. */
    private static class ColorEditor {
        final EditText hex; final SeekBar op; final View preview; final int fallback;
        ColorEditor(EditText hex, SeekBar op, View preview, int fallback) {
            this.hex = hex; this.op = op; this.preview = preview; this.fallback = fallback;
        }
        int rgb() {
            String s = hex.getText().toString().trim();
            if (s.startsWith("#")) s = s.substring(1);
            try {
                if (s.length() == 6) return Color.parseColor("#" + s) & 0xFFFFFF;
            } catch (Exception ignored) {}
            return fallback & 0xFFFFFF;
        }
        int opacity() { return op.getProgress(); }
    }
}
