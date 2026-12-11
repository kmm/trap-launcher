package net.rmlabs.tvlauncher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/**
 * Lets the wallpaper be configured over adb, e.g.:
 *
 *   adb shell am broadcast -n net.rmlabs.tvlauncher/.ConfigReceiver \
 *     -a net.rmlabs.tvlauncher.SET_CONFIG \
 *     --ez enabled true --es source url \
 *     --es url http://10.0.0.5:8000/wallpapers/ \
 *     --ei interval 60 --es transition crossfade
 *
 * Only the extras you pass are changed. Writes the same prefs the on-screen
 * form uses, then tells a running launcher to reload.
 */
public class ConfigReceiver extends BroadcastReceiver {
    public static final String ACTION_SET = "net.rmlabs.tvlauncher.SET_CONFIG";
    public static final String ACTION_CHANGED = "net.rmlabs.tvlauncher.CONFIG_CHANGED";

    @Override
    public void onReceive(Context ctx, Intent i) {
        if (i == null || !ACTION_SET.equals(i.getAction())) return;
        SharedPreferences.Editor e = WpConfig.prefs(ctx).edit();

        if (i.hasExtra("enabled"))    e.putBoolean(WpConfig.K_ENABLED, i.getBooleanExtra("enabled", false));
        if (i.hasExtra("shuffle"))    e.putBoolean(WpConfig.K_SHUFFLE, i.getBooleanExtra("shuffle", true));
        putStr(e, i, "source",     WpConfig.K_SOURCE);
        putStr(e, i, "url",        WpConfig.K_URL);
        putStr(e, i, "smb_host",   WpConfig.K_SMB_HOST);
        putStr(e, i, "smb_share",  WpConfig.K_SMB_SHARE);
        putStr(e, i, "smb_path",   WpConfig.K_SMB_PATH);
        putStr(e, i, "smb_user",   WpConfig.K_SMB_USER);
        putStr(e, i, "smb_pass",   WpConfig.K_SMB_PASS);
        putStr(e, i, "smb_domain", WpConfig.K_SMB_DOMAIN);
        putStr(e, i, "transition", WpConfig.K_TRANSITION);
        if (i.hasExtra("interval"))   e.putInt(WpConfig.K_INTERVAL, i.getIntExtra("interval", 45));
        e.apply();

        // Nudge a running launcher to reload immediately.
        Intent changed = new Intent(ACTION_CHANGED).setPackage(ctx.getPackageName());
        ctx.sendBroadcast(changed);
    }

    private static void putStr(SharedPreferences.Editor e, Intent i, String extra, String key) {
        if (i.hasExtra(extra)) {
            String v = i.getStringExtra(extra);
            if (v != null) e.putString(key, v);
        }
    }
}
