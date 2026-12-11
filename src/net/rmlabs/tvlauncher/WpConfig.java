package net.rmlabs.tvlauncher;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Wallpaper configuration, persisted in shared prefs ("trap").
 * Written by both the on-screen settings form and the adb broadcast receiver;
 * read by the wallpaper engine.
 */
public class WpConfig {
    public static final String PREFS = "trap";

    // keys
    public static final String K_ENABLED    = "wp_enabled";
    public static final String K_SOURCE      = "wp_source";       // "url" | "smb"
    public static final String K_URL         = "wp_url";
    public static final String K_SMB_HOST    = "wp_smb_host";
    public static final String K_SMB_SHARE   = "wp_smb_share";
    public static final String K_SMB_PATH    = "wp_smb_path";
    public static final String K_SMB_USER    = "wp_smb_user";
    public static final String K_SMB_PASS    = "wp_smb_pass";
    public static final String K_SMB_DOMAIN  = "wp_smb_domain";
    public static final String K_INTERVAL    = "wp_interval";     // seconds
    public static final String K_TRANSITION  = "wp_transition";   // crossfade|slide|dissolve|cut
    public static final String K_SHUFFLE     = "wp_shuffle";

    public boolean enabled;
    public String  source = "url";
    public String  url = "";
    public String  smbHost = "", smbShare = "", smbPath = "", smbUser = "", smbPass = "", smbDomain = "";
    public int     intervalSec = 45;
    public String  transition = "crossfade";
    public boolean shuffle = true;

    public static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static WpConfig load(Context c) {
        SharedPreferences p = prefs(c);
        WpConfig w = new WpConfig();
        w.enabled     = p.getBoolean(K_ENABLED, false);
        w.source      = p.getString(K_SOURCE, "url");
        w.url         = p.getString(K_URL, "");
        w.smbHost     = p.getString(K_SMB_HOST, "");
        w.smbShare    = p.getString(K_SMB_SHARE, "");
        w.smbPath     = p.getString(K_SMB_PATH, "");
        w.smbUser     = p.getString(K_SMB_USER, "");
        w.smbPass     = p.getString(K_SMB_PASS, "");
        w.smbDomain   = p.getString(K_SMB_DOMAIN, "");
        w.intervalSec = p.getInt(K_INTERVAL, 45);
        w.transition  = p.getString(K_TRANSITION, "crossfade");
        w.shuffle     = p.getBoolean(K_SHUFFLE, true);
        if (w.intervalSec < 5) w.intervalSec = 5;   // sane floor
        return w;
    }

    public void save(Context c) {
        prefs(c).edit()
            .putBoolean(K_ENABLED, enabled)
            .putString(K_SOURCE, source)
            .putString(K_URL, url)
            .putString(K_SMB_HOST, smbHost)
            .putString(K_SMB_SHARE, smbShare)
            .putString(K_SMB_PATH, smbPath)
            .putString(K_SMB_USER, smbUser)
            .putString(K_SMB_PASS, smbPass)
            .putString(K_SMB_DOMAIN, smbDomain)
            .putInt(K_INTERVAL, Math.max(5, intervalSec))
            .putString(K_TRANSITION, transition)
            .putBoolean(K_SHUFFLE, shuffle)
            .apply();
    }

    /** A short signature of the source-affecting fields; the engine refetches
     *  its image list whenever this changes. */
    public String sourceKey() {
        if ("smb".equals(source)) {
            return "smb|" + smbHost + "|" + smbShare + "|" + smbPath + "|" + smbUser;
        }
        return "url|" + url;
    }
}
