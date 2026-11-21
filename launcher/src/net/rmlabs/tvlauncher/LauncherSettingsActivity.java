package net.rmlabs.tvlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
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
    // Colour elements: 0 time, 1 tiles, 2 highlight, 3 scrim
    private final int[] rgb = new int[4];
    private final int[] alpha = new int[4];        // 0..255
    private final View[] swatches = new View[4];

    private SeekBar sizeSeek, barSeek, ambientSeek;
    private final int[] fontSel = new int[1];
    private final int[] posSel = new int[1];
    private View firstFocus;

    // System (Settings.Secure) controls — need WRITE_SECURE_SETTINGS to apply.
    private final int[] ssSel = new int[1];     // 0 = On, 1 = Off
    private final int[] sleepSel = new int[1];  // index into SLEEP_MS
    private boolean secureWritable;
    private static final String[] SLEEP_LABELS = {
        "Never", "5 minutes", "15 minutes", "30 minutes", "1 hour", "2 hours"
    };
    private static final int[] SLEEP_MS = {
        Integer.MAX_VALUE, 300000, 900000, 1800000, 3600000, 7200000
    };
    private static int nearestSleepIndex(int ms) {
        int best = 0; long bestd = Long.MAX_VALUE;
        for (int i = 0; i < SLEEP_MS.length; i++) {
            long d = Math.abs((long) SLEEP_MS[i] - ms);
            if (d < bestd) { bestd = d; best = i; }
        }
        return best;
    }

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
        addColorRow(root, "Time",      0, c.timeColor,  c.timeOpacity);
        addColorRow(root, "Tiles",     1, c.tileColor,  c.tileOpacity);
        addColorRow(root, "Highlight", 2, c.hlColor,    c.hlOpacity);
        addColorRow(root, "Scrim",     3, c.scrimColor, c.scrimOpacity);

        section(root, "CLOCK");
        dropdown(root, "Time font", UiConfig.FONT_NAMES, c.clockFont, fontSel);

        section(root, "AMBIENT");
        dropdown(root, "Clock position", UiConfig.AMBIENT_POS, c.ambientPos, posSel);
        ambientSeek = slider(root, "Ambient timeout (seconds, 0 = off)", 0, 300, c.ambientSec, "s");
        ambientSeek.setKeyProgressIncrement(5);

        section(root, "SYSTEM");
        secureWritable = checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
        int ssOn = Settings.Secure.getInt(getContentResolver(), "screensaver_enabled", 1);
        Button ssBtn = dropdown(root, "Google screensaver",
                new String[]{ "On", "Off" }, ssOn == 0 ? 1 : 0, ssSel);
        int sleepMs = Settings.Secure.getInt(getContentResolver(), "sleep_timeout", 1800000);
        Button sleepBtn = dropdown(root, "Screen off timeout",
                SLEEP_LABELS, nearestSleepIndex(sleepMs), sleepSel);
        if (!secureWritable) {
            ssBtn.setEnabled(false);
            sleepBtn.setEnabled(false);
            TextView hint = new TextView(this);
            hint.setText("Grant once over adb to enable these:\nadb shell pm grant "
                    + getPackageName() + " android.permission.WRITE_SECURE_SETTINGS");
            hint.setTextColor(DIM);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            hint.setTypeface(android.graphics.Typeface.MONOSPACE);
            LinearLayout.LayoutParams hlp = mw(); hlp.topMargin = dp(10);
            root.addView(hint, hlp);
        }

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
        c.timeColor   = rgb[0]; c.timeOpacity  = op(0);
        c.tileColor   = rgb[1]; c.tileOpacity  = op(1);
        c.hlColor     = rgb[2]; c.hlOpacity    = op(2);
        c.scrimColor  = rgb[3]; c.scrimOpacity = op(3);
        c.ambientSec = ambientSeek.getProgress();
        c.clockFont = fontSel[0];
        c.ambientPos = posSel[0];
        c.save(this);

        if (secureWritable) {
            try {
                android.content.ContentResolver cr = getContentResolver();
                boolean ssOff = ssSel[0] == 1;
                Settings.Secure.putInt(cr, "screensaver_enabled", ssOff ? 0 : 1);
                Settings.Secure.putInt(cr, "screensaver_activate_on_sleep", ssOff ? 0 : 1);
                Settings.Secure.putInt(cr, "screensaver_activate_on_dock", ssOff ? 0 : 1);
                Settings.Secure.putInt(cr, "sleep_timeout", SLEEP_MS[sleepSel[0]]);
            } catch (SecurityException ignored) {}
        }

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

    /** A colour element row: a swatch tile that opens the pop-up picker. */
    private void addColorRow(LinearLayout p, String name, final int index, int rgbVal, int opacity) {
        label(p, name);
        rgb[index] = rgbVal & 0xFFFFFF;
        alpha[index] = Math.round(opacity * 255 / 100f);

        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.HORIZONTAL);
        tile.setGravity(Gravity.CENTER_VERTICAL);
        tile.setFocusable(true);
        tile.setBackground(focusBg());
        tile.setPadding(dp(14), dp(12), dp(16), dp(12));

        View sw = new View(this);
        sw.setClipToOutline(true);
        sw.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline o) {
                o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(8));
            }
        });
        LinearLayout.LayoutParams swp = new LinearLayout.LayoutParams(dp(64), dp(38));
        swp.rightMargin = dp(16);
        TextView edit = new TextView(this);
        edit.setText("Edit color…");
        edit.setTextColor(TEXT);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        tile.addView(sw, swp);
        tile.addView(edit);
        LinearLayout.LayoutParams tlp = mw(); tlp.topMargin = dp(4);
        p.addView(tile, tlp);

        swatches[index] = sw;
        updateSwatch(index);
        tile.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openPicker(index); }
        });
    }

    /** A focusable row that opens a popup list (D-pad dropdown). */
    private Button dropdown(LinearLayout parent, final String label, final String[] opts,
                          int cur, final int[] holder) {
        holder[0] = (cur >= 0 && cur < opts.length) ? cur : 0;
        final Button b = new Button(this);
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        b.setPadding(dp(18), dp(14), dp(18), dp(14));
        b.setBackground(focusBg());
        b.setText(label + ":  " + opts[holder[0]]);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                new AlertDialog.Builder(LauncherSettingsActivity.this,
                        android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(label)
                    .setItems(opts, new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int which) {
                            holder[0] = which;
                            b.setText(label + ":  " + opts[which]);
                        }
                    })
                    .show();
            }
        });
        LinearLayout.LayoutParams lp = mw(); lp.topMargin = dp(10);
        parent.addView(b, lp);
        return b;
    }

    private void openPicker(int index) {
        Intent i = new Intent(this, ColorPickerActivity.class);
        i.putExtra(ColorPickerActivity.EXTRA_COLOR, rgb[index]);
        i.putExtra("alpha", alpha[index]);
        startActivityForResult(i, index);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res == RESULT_OK && data != null && req >= 0 && req < 4) {
            rgb[req] = data.getIntExtra(ColorPickerActivity.EXTRA_COLOR, rgb[req]) & 0xFFFFFF;
            alpha[req] = data.getIntExtra("alpha", alpha[req]);
            updateSwatch(req);
        }
    }

    private void updateSwatch(int index) {
        int argb = (alpha[index] << 24) | rgb[index];
        swatches[index].setBackground(swatchBg(argb));
    }

    private int op(int index) { return Math.round(alpha[index] / 255f * 100); }

    /** Colour over a checkerboard so transparency reads at a glance. */
    private android.graphics.drawable.Drawable swatchBg(int argb) {
        GradientDrawable color = new GradientDrawable();
        color.setColor(argb); color.setCornerRadius(dp(8)); color.setStroke(dp(1), 0x55FFFFFF);
        return new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{ checkerTile(), color });
    }

    private android.graphics.drawable.Drawable checkerTile() {
        int cc = dp(7);
        android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(cc * 2, cc * 2,
                android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas cv = new android.graphics.Canvas(bm);
        android.graphics.Paint pt = new android.graphics.Paint();
        pt.setColor(0xFFCFCFCF); cv.drawRect(0, 0, cc * 2, cc * 2, pt);
        pt.setColor(0xFF8C8C8C); cv.drawRect(0, 0, cc, cc, pt); cv.drawRect(cc, cc, cc * 2, cc * 2, pt);
        android.graphics.drawable.BitmapDrawable bd =
                new android.graphics.drawable.BitmapDrawable(getResources(), bm);
        bd.setTileModeXY(android.graphics.Shader.TileMode.REPEAT, android.graphics.Shader.TileMode.REPEAT);
        return bd;
    }

    /** Focusable-row background: accent border when focused. */
    private android.graphics.drawable.StateListDrawable focusBg() {
        GradientDrawable foc = new GradientDrawable();
        foc.setColor(0xFF223049); foc.setCornerRadius(dp(10)); foc.setStroke(dp(2), ACCENT);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(TILE); normal.setCornerRadius(dp(10)); normal.setStroke(dp(1), 0x33FFFFFF);
        android.graphics.drawable.StateListDrawable sld = new android.graphics.drawable.StateListDrawable();
        sld.addState(new int[]{ android.R.attr.state_focused }, foc);
        sld.addState(new int[]{}, normal);
        return sld;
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
}
