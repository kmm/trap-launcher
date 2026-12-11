package net.rmlabs.tvlauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Drives the launcher background: a set of built-in gradients (fallback) or
 * cycling photos pulled from a {@link WpSource} (URL / SMB). Photos are fetched
 * and decoded on a background thread, cached to disk, and shown with a
 * configurable transition.
 */
public class WallpaperController {

    // Built-in gradients used when photo mode is off or has no images yet.
    private static final int[][] GRADIENTS = {
        { 0xFF141A24, 0xFF0E1116 }, { 0xFF13213F, 0xFF07101E },
        { 0xFF2A1250, 0xFF120826 }, { 0xFF0C3A3E, 0xFF06161A },
        { 0xFF3E1526, 0xFF180A10 }, { 0xFF123020, 0xFF0A140F },
        { 0xFF2E2440, 0xFF14121C },
    };

    private final Context ctx;
    private final View gradientView;
    private final ImageView viewA, viewB;
    private ImageView front;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final HandlerThread ioThread;
    private final Handler io;

    private WpConfig cfg;
    private String activeSourceKey = "";
    private final List<String> refs = new ArrayList<String>();   // remote image refs
    private int idx = 0;
    private int gradIdx = 0;
    private boolean running = false;
    private final Random rnd = new Random();
    private final int screenW, screenH;

    private final Runnable cycle = new Runnable() {
        @Override public void run() { advance(false); }
    };

    public WallpaperController(Context ctx, View gradientView, ImageView viewA, ImageView viewB) {
        this.ctx = ctx.getApplicationContext();
        this.gradientView = gradientView;
        this.viewA = viewA;
        this.viewB = viewB;
        this.front = viewA;
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        this.screenW = dm.widthPixels;
        this.screenH = dm.heightPixels;
        ioThread = new HandlerThread("wp-io");
        ioThread.start();
        io = new Handler(ioThread.getLooper());
    }

    // ------------------------------------------------------------- lifecycle

    public void start() {
        running = true;
        reloadConfig();
    }

    public void stop() {
        running = false;
        main.removeCallbacks(cycle);
    }

    /** Re-read config; if the source changed, refetch the image list. */
    public void reloadConfig() {
        cfg = WpConfig.load(ctx);
        main.removeCallbacks(cycle);

        if (!cfg.enabled) {                 // gradient mode
            showGradient(gradIdx, false);
            viewA.setVisibility(View.GONE);
            viewB.setVisibility(View.GONE);
            gradientView.setVisibility(View.VISIBLE);
            if (running) main.postDelayed(cycle, cfg.intervalSec * 1000L);
            return;
        }

        // Photo mode
        viewA.setVisibility(View.VISIBLE);
        viewB.setVisibility(View.VISIBLE);
        final String key = cfg.sourceKey();
        if (!key.equals(activeSourceKey) || refs.isEmpty()) {
            activeSourceKey = key;
            fetchList(cfg);                 // async; starts cycling when ready
        } else if (running) {
            main.postDelayed(cycle, cfg.intervalSec * 1000L);
        }
    }

    /** Wallpaper button: jump to the next image/gradient now. */
    public void manualNext() {
        main.removeCallbacks(cycle);
        advance(true);
    }

    // --------------------------------------------------------------- fetch

    private void fetchList(final WpConfig c) {
        io.post(new Runnable() {
            @Override public void run() {
                List<String> found = new ArrayList<String>();
                try {
                    WpSource src = makeSource(c);
                    found = src.list();
                    Log.i("TrapWp", "list() ok: " + found.size() + " images from " + c.source);
                } catch (Throwable t) {
                    Log.w("TrapWp", "list() failed for " + c.source + ": " + t, t);
                }

                final List<String> result = found;
                main.post(new Runnable() {
                    @Override public void run() {
                        refs.clear();
                        refs.addAll(result);
                        if (c.shuffle) Collections.shuffle(refs, rnd);
                        idx = 0;
                        if (refs.isEmpty()) {
                            // Nothing usable; show a gradient and retry later.
                            gradientView.setVisibility(View.VISIBLE);
                            showGradient(gradIdx, false);
                            if (running) main.postDelayed(cycle, 60_000L);
                        } else {
                            advance(true);   // show first image immediately
                        }
                    }
                });
            }
        });
    }

    private WpSource makeSource(WpConfig c) {
        if ("smb".equals(c.source)) {
            return new SmbSource(c.smbHost, c.smbShare, c.smbPath,
                    c.smbUser, c.smbPass, c.smbDomain);
        }
        return new UrlSource(c.url);
    }

    // --------------------------------------------------------------- cycle

    private void advance(boolean immediate) {
        if (cfg == null) return;
        if (!cfg.enabled || refs.isEmpty()) {
            // gradient advance
            gradIdx = (gradIdx + 1) % GRADIENTS.length;
            showGradient(gradIdx, !immediate || true);
            if (running) main.postDelayed(cycle, cfg == null ? 45000L : cfg.intervalSec * 1000L);
            return;
        }
        final String ref = refs.get(idx % refs.size());
        idx = (idx + 1) % refs.size();
        final String transition = cfg.transition;
        final int period = cfg.intervalSec * 1000;

        io.post(new Runnable() {
            @Override public void run() {
                final Bitmap bmp = loadBitmap(ref);
                main.post(new Runnable() {
                    @Override public void run() {
                        if (bmp != null) applyPhoto(bmp, transition);
                        if (running) main.postDelayed(cycle, period);
                    }
                });
            }
        });
    }

    // --------------------------------------------------------- presentation

    private void showGradient(int i, boolean animate) {
        final GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, GRADIENTS[i % GRADIENTS.length]);
        if (!animate) { gradientView.setBackground(d); return; }
        gradientView.animate().alpha(0f).setDuration(260).withEndAction(new Runnable() {
            @Override public void run() {
                gradientView.setBackground(d);
                gradientView.animate().alpha(1f).setDuration(380).start();
            }
        }).start();
    }

    private void applyPhoto(Bitmap bmp, String transition) {
        final ImageView incoming = (front == viewA) ? viewB : viewA;
        incoming.setImageBitmap(bmp);
        incoming.bringToFront();
        resetTransform(incoming);

        long dur;
        if ("cut".equals(transition)) {
            incoming.setAlpha(1f);
            dur = 0;
        } else if ("slide".equals(transition)) {
            incoming.setAlpha(1f);
            incoming.setTranslationX(screenW);
            incoming.animate().translationX(0f).setDuration(520).start();
            dur = 520;
        } else if ("dissolve".equals(transition)) {
            incoming.setAlpha(0f);
            incoming.setScaleX(1.08f); incoming.setScaleY(1.08f);
            incoming.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(850).start();
            dur = 850;
        } else { // crossfade (default)
            incoming.setAlpha(0f);
            incoming.animate().alpha(1f).setDuration(420).start();
            dur = 420;
        }

        final ImageView old = front;
        front = incoming;
        // After the transition, tidy the now-hidden view for reuse.
        main.postDelayed(new Runnable() {
            @Override public void run() { resetTransform(old); old.setAlpha(1f); }
        }, dur + 40);
    }

    private void resetTransform(View v) {
        v.setTranslationX(0f); v.setTranslationY(0f);
        v.setScaleX(1f); v.setScaleY(1f);
    }

    // ------------------------------------------------------------ bitmap IO

    /** Download (if needed) + decode a ref, downsampled to the screen. */
    private Bitmap loadBitmap(String ref) {
        try {
            File f = cacheFile(ref);
            if (!f.exists() || f.length() == 0) {
                if (!download(ref, f)) return null;
            }
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getAbsolutePath(), o);
            o.inSampleSize = sampleSize(o.outWidth, o.outHeight, screenW, screenH);
            o.inJustDecodeBounds = false;
            o.inPreferredConfig = Bitmap.Config.RGB_565;   // half the memory, fine for a BG
            return BitmapFactory.decodeFile(f.getAbsolutePath(), o);
        } catch (Throwable t) {
            return null;
        }
    }

    private boolean download(String ref, File dst) {
        InputStream in = null; OutputStream out = null;
        File tmp = new File(dst.getAbsolutePath() + ".part");
        try {
            WpSource src = makeSource(cfg);
            in = src.open(ref);
            out = new FileOutputStream(tmp);
            byte[] buf = new byte[32768];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.flush();
            out.close(); out = null;
            in.close(); in = null;
            return tmp.renameTo(dst);
        } catch (Throwable t) {
            Log.w("TrapWp", "download failed " + ref + ": " + t);
            return false;
        } finally {
            if (in != null)  try { in.close(); } catch (Exception ignored) {}
            if (out != null) try { out.close(); } catch (Exception ignored) {}
            if (tmp.exists() && !dst.exists()) tmp.delete();
        }
    }

    private File cacheFile(String ref) {
        File dir = new File(ctx.getCacheDir(), "wp");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, Integer.toHexString(ref.hashCode()) + ".img");
    }

    private static int sampleSize(int w, int h, int reqW, int reqH) {
        int s = 1;
        if (w <= 0 || h <= 0) return 1;
        while ((w / (s * 2)) >= reqW && (h / (s * 2)) >= reqH) s *= 2;
        return s;
    }
}
