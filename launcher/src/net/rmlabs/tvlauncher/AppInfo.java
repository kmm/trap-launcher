package net.rmlabs.tvlauncher;

import android.graphics.drawable.Drawable;

/** One launchable app shown in the grid. */
public class AppInfo {
    public final String label;
    public final String packageName;
    public final Drawable icon;

    public AppInfo(String label, String packageName, Drawable icon) {
        this.label = label;
        this.packageName = packageName;
        this.icon = icon;
    }
}
