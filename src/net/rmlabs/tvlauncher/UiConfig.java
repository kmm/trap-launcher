package net.rmlabs.tvlauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;

/**
 * Launcher appearance settings (separate from WpConfig's wallpaper settings),
 * stored in the same "trap" prefs under ui_* keys. Colors are kept as 0xRRGGBB
 * plus a 0-100 opacity; {@link #argb} combines them.
 */
public class UiConfig {
    public static final String PREFS = "trap";

    // Clock fonts: built-in families first, then custom TTFs bundled in
    // assets/fonts/. FONT_SRC entries are either a system family name or an
    // "asset:<path>" pointing at a bundled .ttf.
    public static final String[] FONT_NAMES = {
        "Light", "Thin", "Regular", "Medium", "Condensed", "Serif", "Monospace",
        "DS-Digital", "Electronic Highway Sign", "Lightdot 13x9"
    };
    private static final String[] FONT_SRC = {
        "sans-serif-light", "sans-serif-thin", "sans-serif", "sans-serif-medium",
        "sans-serif-condensed", "serif", "monospace",
        "asset:fonts/DS-DIGIT.TTF", "asset:fonts/EHSMB.TTF", "asset:fonts/Lightdot-13x9.ttf"
    };
    private static final Typeface[] FONT_CACHE = new Typeface[FONT_SRC.length];

    public static Typeface font(Context c, int i) {
        if (i < 0 || i >= FONT_SRC.length) i = 0;
        if (FONT_CACHE[i] != null) return FONT_CACHE[i];
        String src = FONT_SRC[i];
        Typeface t;
        if (src.startsWith("asset:")) {
            try {
                t = Typeface.createFromAsset(c.getAssets(), src.substring(6));
            } catch (Exception e) {
                t = Typeface.DEFAULT;
            }
        } else {
            t = Typeface.create(src, Typeface.NORMAL);
        }
        FONT_CACHE[i] = t;
        return t;
    }

    // Ambient clock placement.
    public static final int AP_CENTER = 0, AP_TL = 1, AP_TR = 2, AP_BL = 3, AP_BR = 4,
                            AP_RANDOM = 5, AP_BOUNCE = 6;
    public static final String[] AMBIENT_POS = {
        "Center", "Top-left", "Top-right", "Bottom-left", "Bottom-right",
        "Random corners", "DVD bounce"
    };

    public int tileWidthDp = 150;   // 100..240
    public int barPos = 0;          // 0 = bottom .. 100 = top

    public int timeColor = 0xFFFFFF,  timeOpacity = 100;
    public int tileColor = 0x000000,  tileOpacity = 30;
    public int hlColor   = 0x0F7BFF,  hlOpacity   = 70;   // focus highlight
    public int scrimColor = 0x000000, scrimOpacity = 85;

    public int ambientSec = 0;      // 0 = disabled
    public int clockFont = 0;       // index into FONT_NAMES
    public int ambientPos = 0;      // index into AMBIENT_POS

    public static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static UiConfig load(Context c) {
        SharedPreferences p = prefs(c);
        UiConfig u = new UiConfig();
        u.tileWidthDp  = p.getInt("ui_tile_w", 150);
        u.barPos       = p.getInt("ui_bar_pos", 0);
        u.timeColor    = p.getInt("ui_time_color", 0xFFFFFF);
        u.timeOpacity  = p.getInt("ui_time_op", 100);
        u.tileColor    = p.getInt("ui_tile_color", 0x000000);
        u.tileOpacity  = p.getInt("ui_tile_op", 30);
        u.hlColor      = p.getInt("ui_hl_color", 0x0F7BFF);
        u.hlOpacity    = p.getInt("ui_hl_op", 70);
        u.scrimColor   = p.getInt("ui_scrim_color", 0x000000);
        u.scrimOpacity = p.getInt("ui_scrim_op", 85);
        u.ambientSec   = p.getInt("ui_ambient_sec", 0);
        u.clockFont    = p.getInt("ui_font", 0);
        u.ambientPos   = p.getInt("ui_ambient_pos", 0);
        return u;
    }

    public void save(Context c) {
        prefs(c).edit()
            .putInt("ui_tile_w", clamp(tileWidthDp, 100, 240))
            .putInt("ui_bar_pos", clamp(barPos, 0, 100))
            .putInt("ui_time_color", timeColor & 0xFFFFFF)
            .putInt("ui_time_op", clamp(timeOpacity, 0, 100))
            .putInt("ui_tile_color", tileColor & 0xFFFFFF)
            .putInt("ui_tile_op", clamp(tileOpacity, 0, 100))
            .putInt("ui_hl_color", hlColor & 0xFFFFFF)
            .putInt("ui_hl_op", clamp(hlOpacity, 0, 100))
            .putInt("ui_scrim_color", scrimColor & 0xFFFFFF)
            .putInt("ui_scrim_op", clamp(scrimOpacity, 0, 100))
            .putInt("ui_ambient_sec", Math.max(0, ambientSec))
            .putInt("ui_font", clockFont)
            .putInt("ui_ambient_pos", ambientPos)
            .apply();
    }

    /** Combine an 0xRRGGBB color with a 0-100 opacity into an ARGB int. */
    public static int argb(int rgb, int opacityPct) {
        int a = clamp(opacityPct, 0, 100) * 255 / 100;
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    public int timeArgb()  { return argb(timeColor, timeOpacity); }
    public int tileArgb()  { return argb(tileColor, tileOpacity); }
    public int hlArgb()    { return argb(hlColor, hlOpacity); }
    public int scrimArgb() { return argb(scrimColor, scrimOpacity); }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}
