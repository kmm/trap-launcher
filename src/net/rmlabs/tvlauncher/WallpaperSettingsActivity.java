package net.rmlabs.tvlauncher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

/**
 * On-screen wallpaper configuration. Writes the same prefs as the adb
 * ConfigReceiver; the launcher re-reads them on resume (and we also fire
 * CONFIG_CHANGED so it reloads immediately).
 */
public class WallpaperSettingsActivity extends Activity {

    private static final String[] TRANSITIONS = { "crossfade", "slide", "dissolve", "cut" };

    private Button btnEnabled, btnSource, btnTransition, btnShuffle;
    private EditText etUrl, etHost, etShare, etPath, etUser, etPass, etDomain, etInterval;

    private boolean enabled;
    private String source;        // "url" | "smb"
    private int transitionIdx;
    private boolean shuffle;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_wp_settings);

        btnEnabled    = (Button) findViewById(R.id.btn_enabled);
        btnSource     = (Button) findViewById(R.id.btn_source);
        btnTransition = (Button) findViewById(R.id.btn_transition);
        btnShuffle    = (Button) findViewById(R.id.btn_shuffle);
        etUrl      = (EditText) findViewById(R.id.et_url);
        etHost     = (EditText) findViewById(R.id.et_host);
        etShare    = (EditText) findViewById(R.id.et_share);
        etPath     = (EditText) findViewById(R.id.et_path);
        etUser     = (EditText) findViewById(R.id.et_user);
        etPass     = (EditText) findViewById(R.id.et_pass);
        etDomain   = (EditText) findViewById(R.id.et_domain);
        etInterval = (EditText) findViewById(R.id.et_interval);

        WpConfig c = WpConfig.load(this);
        enabled = c.enabled;
        source = c.source;
        shuffle = c.shuffle;
        transitionIdx = indexOf(TRANSITIONS, c.transition, 0);
        etUrl.setText(c.url);
        etHost.setText(c.smbHost);
        etShare.setText(c.smbShare);
        etPath.setText(c.smbPath);
        etUser.setText(c.smbUser);
        etPass.setText(c.smbPass);
        etDomain.setText(c.smbDomain);
        etInterval.setText(String.valueOf(c.intervalSec));
        refreshButtons();

        btnEnabled.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { enabled = !enabled; refreshButtons(); }
        });
        btnSource.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                source = "url".equals(source) ? "smb" : "url"; refreshButtons();
            }
        });
        btnTransition.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                transitionIdx = (transitionIdx + 1) % TRANSITIONS.length; refreshButtons();
            }
        });
        btnShuffle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { shuffle = !shuffle; refreshButtons(); }
        });
        findViewById(R.id.btn_save).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { save(); }
        });
        findViewById(R.id.btn_cancel).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });

        // Land focus on the first control (otherwise the ScrollView keeps it and
        // an OK press before navigating does nothing).
        btnEnabled.requestFocus();
    }

    private void refreshButtons() {
        btnEnabled.setText("Photo wallpaper: " + (enabled ? "On" : "Off"));
        btnSource.setText("Source: " + ("smb".equals(source) ? "SMB" : "URL"));
        btnTransition.setText("Transition: " + cap(TRANSITIONS[transitionIdx]));
        btnShuffle.setText("Shuffle: " + (shuffle ? "On" : "Off"));
    }

    private void save() {
        WpConfig c = new WpConfig();
        c.enabled    = enabled;
        c.source     = source;
        c.url        = text(etUrl);
        c.smbHost    = text(etHost);
        c.smbShare   = text(etShare);
        c.smbPath    = text(etPath);
        c.smbUser    = text(etUser);
        c.smbPass    = text(etPass);
        c.smbDomain  = text(etDomain);
        c.transition = TRANSITIONS[transitionIdx];
        c.shuffle    = shuffle;
        int iv = 45;
        try { iv = Integer.parseInt(text(etInterval)); } catch (NumberFormatException ignored) {}
        c.intervalSec = Math.max(5, iv);
        c.save(this);

        // Tell a running launcher to reload now (it also reloads on resume).
        Intent changed = new Intent(ConfigReceiver.ACTION_CHANGED).setPackage(getPackageName());
        sendBroadcast(changed);

        Toast.makeText(this, "Wallpaper settings saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    private static String text(EditText e) {
        CharSequence s = e.getText();
        return s == null ? "" : s.toString().trim();
    }

    private static int indexOf(String[] arr, String v, int dflt) {
        if (v != null) for (int i = 0; i < arr.length; i++) if (arr[i].equals(v)) return i;
        return dflt;
    }

    private static String cap(String s) {
        if (TextUtils.isEmpty(s)) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
