package net.rmlabs.tvlauncher;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Trap Launcher — a minimal, ad-free Android TV home screen.
 * A single horizontal, scrolling row of every launchable app, a live clock,
 * and a cycling wallpaper. No feeds, no recommendations, no tracking.
 */
public class MainActivity extends Activity {

    private HorizontalScrollView scroller;
    private LinearLayout row;
    private TextView clock;
    private TextView date;
    private View topScrim, bottomScrim;
    private View btnWallpaper, btnSettings;
    private WallpaperController wc;
    private UiConfig uiCfg = new UiConfig();

    private final List<AppInfo> apps = new ArrayList<AppInfo>();

    // Ambient mode (hide everything but the clock after idle; position configurable)
    private final Handler ui = new Handler(Looper.getMainLooper());
    private boolean ambient = false;
    private long ambientTimeoutMs = 0;
    private final Runnable enterAmbient = new Runnable() {
        @Override public void run() { enterAmbient(); }
    };
    private final java.util.Random rnd = new java.util.Random();
    private final Runnable cornerHop = new Runnable() {
        @Override public void run() { hopRandomCorner(); ui.postDelayed(this, 90_000L); }
    };
    private boolean bouncing = false;
    private float bvx, bvy;
    private final Runnable bounceTick = new Runnable() {
        @Override public void run() { if (bouncing) { stepBounce(); ui.postDelayed(this, 16L); } }
    };

    // Tile reordering / hiding ("move mode")
    private View movingTile = null;        // the active tile (carried or selected)
    private boolean carrying = false;      // true = reorder, false = navigate/select
    private boolean armedOk = false;       // require a fresh OK press (not the entry long-press)
    private final java.util.Set<String> hidden = new java.util.HashSet<String>();
    private static final String PREF_ORDER = "order";
    private static final String PREF_HIDDEN = "hidden";

    private final SimpleDateFormat timeFmt = new SimpleDateFormat("h:mm a", Locale.getDefault());
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());

    private final BroadcastReceiver timeReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context ctx, Intent intent) { updateClock(); }
    };

    // Fired by ConfigReceiver after an adb config change -> reload wallpaper live.
    private final BroadcastReceiver configReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context ctx, Intent intent) {
            if (wc != null) wc.reloadConfig();
            applyUi();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        scroller = (HorizontalScrollView) findViewById(R.id.scroller);
        row = (LinearLayout) findViewById(R.id.row);
        clock = (TextView) findViewById(R.id.clock);
        date = (TextView) findViewById(R.id.date);
        topScrim = findViewById(R.id.top_scrim);
        bottomScrim = findViewById(R.id.bottom_scrim);
        btnWallpaper = findViewById(R.id.btn_wallpaper);
        btnSettings = findViewById(R.id.btn_launcher_settings);

        wc = new WallpaperController(this,
                findViewById(R.id.wp_gradient),
                (ImageView) findViewById(R.id.wp_a),
                (ImageView) findViewById(R.id.wp_b));

        // Gear -> launcher settings panel.
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, LauncherSettingsActivity.class));
            }
        });
        // Refresh -> cycle wallpaper now; long-press opens wallpaper settings
        // (handled in dispatchKeyEvent so it's reliable on TV remotes).
        btnWallpaper.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (wc != null) wc.manualNext(); }
        });

        uiCfg = UiConfig.load(this);
        loadApps();
        updateClock();
        applyUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_TIME_TICK);
        f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        f.addAction(Intent.ACTION_TIME_CHANGED);
        registerReceiver(timeReceiver, f);
        registerConfigReceiver();
        uiCfg = UiConfig.load(this);
        updateClock();
        loadApps();                 // pick up newly installed / enabled apps
        if (wc != null) wc.start(); // (re)start wallpaper + apply any config change
        applyUi();
        exitAmbient();              // always start awake
        focusFirstTile();           // land focus cleanly on the row
    }

    @Override
    protected void onPause() {
        super.onPause();
        try { unregisterReceiver(timeReceiver); } catch (IllegalArgumentException ignored) {}
        try { unregisterReceiver(configReceiver); } catch (IllegalArgumentException ignored) {}
        if (wc != null) wc.stop();
        ui.removeCallbacks(enterAmbient);
        stopAmbientMotion();
        getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void registerConfigReceiver() {
        IntentFilter f = new IntentFilter(ConfigReceiver.ACTION_CHANGED);
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            registerReceiver(configReceiver, f, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(configReceiver, f);
        }
    }

    /** While in move mode, D-pad reorders the tile instead of moving focus.
     *  Long-pressing OK on a tile enters move mode. */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        final int kc = event.getKeyCode();
        final int act = event.getAction();
        final boolean center = (kc == KeyEvent.KEYCODE_DPAD_CENTER
                || kc == KeyEvent.KEYCODE_ENTER || kc == KeyEvent.KEYCODE_NUMPAD_ENTER);

        // Ambient mode: the first key press just wakes the UI.
        if (act == KeyEvent.ACTION_DOWN) {
            if (ambient) { exitAmbient(); return true; }
            resetAmbientTimer();
        }

        if (movingTile != null) {
            // Modal: capture all input until done.
            if (act == KeyEvent.ACTION_DOWN) {
                if (kc == KeyEvent.KEYCODE_DPAD_UP)    { toggleHidden(movingTile); return true; }
                if (kc == KeyEvent.KEYCODE_DPAD_LEFT)  { if (carrying) moveTile(-1); else selectAdjacent(-1); return true; }
                if (kc == KeyEvent.KEYCODE_DPAD_RIGHT) { if (carrying) moveTile(+1); else selectAdjacent(+1); return true; }
                if (kc == KeyEvent.KEYCODE_BACK)       { commitMove(); return true; }
                if (center && armedOk) { if (carrying) drop(); else grab(); return true; }
                return true; // swallow repeats of the entry long-press, etc.
            }
            if (act == KeyEvent.ACTION_UP && center) armedOk = true;
            return true;
        }

        // Not moving: a long-press of OK...
        if (act == KeyEvent.ACTION_DOWN && event.isLongPress() && center) {
            View f = getCurrentFocus();
            // ...on the Wallpaper pill opens the settings form.
            if (f != null && f.getId() == R.id.btn_wallpaper) {
                startActivity(new Intent(this, WallpaperSettingsActivity.class));
                return true;
            }
            // ...on a tile enters move mode.
            if (f != null && row != null && row.indexOfChild(f) >= 0) {
                enterMoveMode(f);
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    /** Stay on the home screen. */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_HOME) {
            focusFirstTile();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    // ---------------------------------------------------- reorder / hiding

    private void enterMoveMode(View tile) {
        movingTile = tile;
        carrying = true;
        armedOk = false;        // ignore the entry long-press's own repeats/release
        revealAll();            // show hidden apps (dimmed) so they can be toggled
        lift(tile, true);
        toast("◀▶ move · ▲ hide/show · OK grab/drop · BACK done");
    }

    /** Carry state: move the active tile between positions. */
    private void moveTile(int dir) {
        if (movingTile == null) return;
        int idx = row.indexOfChild(movingTile);
        int target = idx + dir;
        if (idx < 0 || target < 0 || target >= row.getChildCount()) return;
        row.removeViewAt(idx);
        row.addView(movingTile, target);
        Collections.swap(apps, idx, target);
        movingTile.requestFocus();
        ensureVisible(movingTile);
    }

    /** Select state: move the highlight across all tiles (incl. hidden). */
    private void selectAdjacent(int dir) {
        if (movingTile == null) return;
        int idx = row.indexOfChild(movingTile);
        int target = idx + dir;
        if (target < 0 || target >= row.getChildCount()) return;
        movingTile = row.getChildAt(target);
        movingTile.requestFocus();
        ensureVisible(movingTile);
    }

    private void grab() { carrying = true;  lift(movingTile, true); }
    private void drop() { carrying = false; lift(movingTile, false); }

    private void lift(View t, boolean up) {
        if (t == null) return;
        float s = up ? 1.18f : 1.12f;
        t.animate().scaleX(s).scaleY(s).setDuration(140).start();
        t.setElevation(up ? dp(12) : 0f);
    }

    private void toggleHidden(View tile) {
        if (tile == null) return;
        Object tag = tile.getTag();
        if (!(tag instanceof AppInfo)) return;
        String pkg = ((AppInfo) tag).packageName;
        if (hidden.contains(pkg)) hidden.remove(pkg);
        else hidden.add(pkg);
        applyHiddenLook(tile);
    }

    private void commitMove() {
        if (movingTile == null) return;
        movingTile.setElevation(0f);
        movingTile.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
        movingTile = null;
        carrying = false;
        saveOrder();
        saveHidden();
        hideHidden();        // collapse hidden apps back out of the row
        focusFirstTile();
        toast("Saved");
    }

    // -- visibility helpers --

    /** In move mode: reveal every tile; hidden ones shown dimmed with a badge. */
    private void revealAll() {
        for (int i = 0; i < row.getChildCount(); i++) {
            View t = row.getChildAt(i);
            t.setVisibility(View.VISIBLE);
            applyHiddenLook(t);
        }
    }

    /** Normal mode: hidden apps are removed from the row. */
    private void hideHidden() {
        for (int i = 0; i < row.getChildCount(); i++) {
            View t = row.getChildAt(i);
            Object tag = t.getTag();
            boolean h = (tag instanceof AppInfo) && hidden.contains(((AppInfo) tag).packageName);
            t.setAlpha(1f);
            View badge = t.findViewById(R.id.hidden_badge);
            if (badge != null) badge.setVisibility(View.GONE);
            t.setVisibility(h ? View.GONE : View.VISIBLE);
        }
    }

    private void applyHiddenLook(View t) {
        Object tag = t.getTag();
        boolean h = (tag instanceof AppInfo) && hidden.contains(((AppInfo) tag).packageName);
        t.setAlpha(h ? 0.4f : 1f);
        View badge = t.findViewById(R.id.hidden_badge);
        if (badge != null) badge.setVisibility(h ? View.VISIBLE : View.GONE);
    }

    private void saveOrder() {
        StringBuilder sb = new StringBuilder();
        for (AppInfo a : apps) {
            if (sb.length() > 0) sb.append(',');
            sb.append(a.packageName);
        }
        getPreferences(MODE_PRIVATE).edit().putString(PREF_ORDER, sb.toString()).apply();
    }

    private void saveHidden() {
        StringBuilder sb = new StringBuilder();
        for (String p : hidden) {
            if (sb.length() > 0) sb.append(',');
            sb.append(p);
        }
        getPreferences(MODE_PRIVATE).edit().putString(PREF_HIDDEN, sb.toString()).apply();
    }

    private void loadHidden() {
        hidden.clear();
        String s = getPreferences(MODE_PRIVATE).getString(PREF_HIDDEN, "");
        for (String p : s.split(",")) if (!p.isEmpty()) hidden.add(p);
    }

    /** Reorder the app list in-place to match the saved order; unknown apps keep
     *  their alphabetical position at the end. */
    private void applySavedOrder() {
        String saved = getPreferences(MODE_PRIVATE).getString(PREF_ORDER, "");
        if (saved.isEmpty()) return;
        final Map<String, Integer> rank = new LinkedHashMap<String, Integer>();
        int r = 0;
        for (String pkg : saved.split(",")) {
            if (!pkg.isEmpty()) rank.put(pkg, r++);
        }
        final int unknown = Integer.MAX_VALUE;
        Collections.sort(apps, new Comparator<AppInfo>() {
            @Override public int compare(AppInfo a, AppInfo b) {
                Integer ra = rank.get(a.packageName), rb = rank.get(b.packageName);
                int ia = (ra == null) ? unknown : ra;
                int ib = (rb == null) ? unknown : rb;
                if (ia != ib) return Integer.compare(ia, ib);
                return a.label.compareToIgnoreCase(b.label); // stable tail for new apps
            }
        });
    }

    // ---------------------------------------------------------------- clock

    private void updateClock() {
        Date now = new Date();
        clock.setText(timeFmt.format(now));
        date.setText(dateFmt.format(now));
    }

    // ----------------------------------------------------------- appearance

    /** Apply the saved UiConfig to colors, tile size, scrims, bar position,
     *  and the ambient timeout. */
    private void applyUi() {
        if (uiCfg == null) uiCfg = UiConfig.load(this);
        int t = uiCfg.timeArgb();
        clock.setTextColor(t);
        date.setTextColor(t);
        clock.setTypeface(UiConfig.font(this, uiCfg.clockFont));
        date.setTypeface(UiConfig.font(this, uiCfg.clockFont));
        buildRow();          // re-apply tile size + tile/highlight colors
        applyScrims();
        scroller.post(new Runnable() { @Override public void run() { positionBar(); } });
        ambientTimeoutMs = uiCfg.ambientSec * 1000L;
        resetAmbientTimer();
    }

    private void applyScrims() {
        int s = uiCfg.scrimArgb();
        int clear = uiCfg.scrimColor & 0xFFFFFF;   // same hue, 0 alpha
        bottomScrim.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{ clear, s }));
        topScrim.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{ s, clear }));
    }

    /** Slide the bar up per barPos; the bottom scrim grows to stay behind it. */
    private void positionBar() {
        View content = (View) scroller.getParent();
        int rootH = content.getHeight();
        int naturalTop = scroller.getTop();
        int maxTravel = Math.max(0, naturalTop - dp(150));
        int travel = maxTravel * uiCfg.barPos / 100;
        scroller.setTranslationY(-travel);

        int scrimTop = naturalTop - travel - dp(24);
        int scrimH = Math.max(dp(120), rootH - scrimTop);
        android.view.ViewGroup.LayoutParams lp = bottomScrim.getLayoutParams();
        lp.height = scrimH;
        bottomScrim.setLayoutParams(lp);
    }

    /** Per-tile background built from the configured tile + highlight colors. */
    private StateListDrawable makeTileBg() {
        float r = dp(14);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(uiCfg.tileArgb());
        normal.setCornerRadius(r);
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(uiCfg.hlArgb());
        focused.setCornerRadius(r);
        focused.setStroke(dp(2), 0xFF000000 | uiCfg.hlColor);
        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[]{ android.R.attr.state_focused }, focused);
        sld.addState(new int[]{}, normal);
        return sld;
    }

    // ------------------------------------------------------------- ambient

    private void resetAmbientTimer() {
        ui.removeCallbacks(enterAmbient);
        if (!ambient && ambientTimeoutMs > 0) ui.postDelayed(enterAmbient, ambientTimeoutMs);
    }

    private void enterAmbient() {
        if (ambient) return;
        ambient = true;
        // Keep the panel lit while ambient so the system sleep_timeout doesn't
        // blank the drifting clock. Cleared on exit / pause.
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        fade(scroller, false); fade(btnWallpaper, false); fade(btnSettings, false);
        fade(bottomScrim, false); fade(topScrim, false); fade(date, false);
        placeAmbientClock();
    }

    private void exitAmbient() {
        ui.removeCallbacks(enterAmbient);
        stopAmbientMotion();
        getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (ambient) {
            ambient = false;
            fade(scroller, true); fade(btnWallpaper, true); fade(btnSettings, true);
            fade(bottomScrim, true); fade(topScrim, true); fade(date, true);
            clock.animate().translationX(0f).translationY(0f).scaleX(1f).scaleY(1f)
                    .setDuration(320).start();
        }
        resetAmbientTimer();
    }

    private void stopAmbientMotion() {
        bouncing = false;
        ui.removeCallbacks(cornerHop);
        ui.removeCallbacks(bounceTick);
    }

    /** Position the clock per the configured ambient mode. */
    private void placeAmbientClock() {
        int mode = uiCfg.ambientPos;
        if (mode == UiConfig.AP_RANDOM) {
            hopRandomCorner();
            ui.postDelayed(cornerHop, 90_000L);
        } else if (mode == UiConfig.AP_BOUNCE) {
            startBounce();
        } else if (mode == UiConfig.AP_CENTER) {
            float[] t = cornerTarget(UiConfig.AP_CENTER);
            moveClock(t[0], t[1], 1.4f);
        } else {
            float[] t = cornerTarget(mode);
            moveClock(t[0], t[1], 1.12f);
        }
    }

    private void moveClock(float tx, float ty, float scale) {
        clock.animate().translationX(tx).translationY(ty).scaleX(scale).scaleY(scale)
                .setDuration(700).start();
    }

    /** Translation (from the clock's natural top-left) to reach a corner/center. */
    private float[] cornerTarget(int mode) {
        View content = (View) clock.getParent();
        int W = content.getWidth(), H = content.getHeight();
        int cw = clock.getWidth(), ch = clock.getHeight();
        int pad = dp(56);
        float left, top;
        switch (mode) {
            case UiConfig.AP_TL: left = pad;           top = pad;           break;
            case UiConfig.AP_TR: left = W - cw - pad;   top = pad;           break;
            case UiConfig.AP_BL: left = pad;           top = H - ch - pad;  break;
            case UiConfig.AP_BR: left = W - cw - pad;   top = H - ch - pad;  break;
            default:             left = (W - cw) / 2f;  top = (H - ch) / 2f; break; // center
        }
        return new float[]{ left - clock.getLeft(), top - clock.getTop() };
    }

    private void hopRandomCorner() {
        int[] corners = { UiConfig.AP_TL, UiConfig.AP_TR, UiConfig.AP_BL, UiConfig.AP_BR };
        float[] t = cornerTarget(corners[rnd.nextInt(corners.length)]);
        moveClock(t[0], t[1], 1.12f);
    }

    private void startBounce() {
        float d = getResources().getDisplayMetrics().density;
        bvx = 1.4f * d * (rnd.nextBoolean() ? 1 : -1);
        bvy = 1.1f * d * (rnd.nextBoolean() ? 1 : -1);
        clock.setTranslationX(0f); clock.setTranslationY(0f);
        clock.animate().scaleX(1.12f).scaleY(1.12f).setDuration(300).start();
        bouncing = true;
        ui.post(bounceTick);
    }

    private void stepBounce() {
        View content = (View) clock.getParent();
        int W = content.getWidth(), H = content.getHeight();
        float cw = clock.getWidth() * 1.12f, ch = clock.getHeight() * 1.12f;
        int pad = dp(24);
        float minX = pad - clock.getLeft(), maxX = W - cw - pad - clock.getLeft();
        float minY = pad - clock.getTop(),  maxY = H - ch - pad - clock.getTop();
        float x = clock.getTranslationX() + bvx, y = clock.getTranslationY() + bvy;
        if (x < minX) { x = minX; bvx = -bvx; }  else if (x > maxX) { x = maxX; bvx = -bvx; }
        if (y < minY) { y = minY; bvy = -bvy; }  else if (y > maxY) { y = maxY; bvy = -bvy; }
        clock.setTranslationX(x); clock.setTranslationY(y);
    }

    private void fade(final View v, boolean in) {
        if (v == null) return;
        if (in) {
            v.setVisibility(View.VISIBLE);
            v.animate().alpha(1f).setDuration(260).start();
        } else {
            v.animate().alpha(0f).setDuration(420).withEndAction(new Runnable() {
                @Override public void run() { v.setVisibility(View.INVISIBLE); }
            }).start();
        }
    }

    // ----------------------------------------------------------------- apps

    private void launch(AppInfo app) {
        PackageManager pm = getPackageManager();
        Intent i = pm.getLeanbackLaunchIntentForPackage(app.packageName);
        if (i == null) i = pm.getLaunchIntentForPackage(app.packageName);
        if (i != null) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try { startActivity(i); return; } catch (Exception ignored) {}
        }
        toast("Can't launch " + app.label);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    /** Collect launchable apps (TV entries first, phone launchers as fallback). */
    private void loadApps() {
        loadHidden();
        PackageManager pm = getPackageManager();
        Map<String, AppInfo> byPackage = new LinkedHashMap<String, AppInfo>();
        String self = getPackageName();

        Intent leanback = new Intent(Intent.ACTION_MAIN, null);
        leanback.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        collect(pm, leanback, byPackage, self);

        Intent launcher = new Intent(Intent.ACTION_MAIN, null);
        launcher.addCategory(Intent.CATEGORY_LAUNCHER);
        collect(pm, launcher, byPackage, self);

        apps.clear();
        apps.addAll(byPackage.values());
        Collections.sort(apps, new Comparator<AppInfo>() {
            @Override public int compare(AppInfo a, AppInfo b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        });
        applySavedOrder();   // honor user's custom tile order
        buildRow();
    }

    private void collect(PackageManager pm, Intent intent, Map<String, AppInfo> out, String self) {
        List<ResolveInfo> resolved = pm.queryIntentActivities(intent, 0);
        for (ResolveInfo ri : resolved) {
            String pkg = ri.activityInfo.packageName;
            if (pkg == null || pkg.equals(self) || out.containsKey(pkg)) continue;
            CharSequence lbl = ri.loadLabel(pm);
            String label = (lbl == null) ? pkg : lbl.toString();
            Drawable icon;
            try { icon = ri.loadIcon(pm); } catch (Exception e) { icon = null; }
            out.put(pkg, new AppInfo(label, pkg, icon));
        }
    }

    /** Rebuild the horizontal row from the current app list. */
    private void buildRow() {
        if (row == null) return;
        row.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int margin = dp(9);

        int tileW = dp(uiCfg.tileWidthDp);
        int iconSize = Math.round(tileW * 0.48f);

        for (final AppInfo app : apps) {
            View tile = inflater.inflate(R.layout.item_app, row, false);
            tile.setTag(app);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) tile.getLayoutParams();
            lp.width = tileW;
            lp.leftMargin = margin;
            lp.rightMargin = margin;
            tile.setLayoutParams(lp);
            tile.setBackground(makeTileBg());
            // Hidden apps are present but collapsed out of the row (revealed in move mode).
            if (hidden.contains(app.packageName)) tile.setVisibility(View.GONE);

            ImageView icon = (ImageView) tile.findViewById(R.id.icon);
            TextView label = (TextView) tile.findViewById(R.id.label);
            icon.getLayoutParams().width = iconSize;
            icon.getLayoutParams().height = iconSize;
            if (app.icon != null) icon.setImageDrawable(app.icon);
            else icon.setImageResource(R.drawable.ic_app_default);
            label.setText(app.label);

            tile.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (movingTile == null) launch(app);
                }
            });
            // Per-tile focus owns its own highlight + a subtle lift.
            tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override public void onFocusChange(View v, boolean hasFocus) {
                    float s = hasFocus ? 1.12f : 1.0f;
                    v.animate().scaleX(s).scaleY(s).setDuration(140).start();
                    if (hasFocus) ensureVisible(v);
                }
            });
            row.addView(tile);
        }
        focusFirstTile();
    }

    /** Keep the focused tile comfortably inside the scroll viewport. */
    private void ensureVisible(View v) {
        if (scroller == null) return;
        int pad = dp(48);
        int left = v.getLeft() - pad;
        int right = v.getRight() + pad;
        int sx = scroller.getScrollX();
        int vw = scroller.getWidth();
        if (left < sx) scroller.smoothScrollTo(Math.max(0, left), 0);
        else if (right > sx + vw) scroller.smoothScrollTo(right - vw, 0);
    }

    private void focusFirstTile() {
        if (row == null) return;
        for (int i = 0; i < row.getChildCount(); i++) {
            final View t = row.getChildAt(i);
            if (t.getVisibility() == View.VISIBLE) {
                t.post(new Runnable() {
                    @Override public void run() { t.requestFocus(); }
                });
                return;
            }
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
