package net.rmlabs.tvlauncher;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pulls images from an HTTP(S) directory-listing URL (nginx/Apache autoindex,
 * Python http.server, etc.). Parses href links and keeps the image files.
 */
public class UrlSource implements WpSource {
    private final String base;
    private static final Pattern HREF = Pattern.compile("href=\"([^\"]+)\"", Pattern.CASE_INSENSITIVE);

    public UrlSource(String base) {
        // Ensure a trailing slash so relative links resolve as children.
        this.base = base.endsWith("/") ? base : base + "/";
    }

    @Override
    public List<String> list() throws Exception {
        // If the URL already points straight at an image, just use it.
        if (isImage(base)) {
            List<String> one = new ArrayList<String>();
            one.add(base);
            return one;
        }
        HttpURLConnection c = open(base, "GET");
        StringBuilder html = new StringBuilder();
        BufferedReader r = null;
        try {
            r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
            char[] buf = new char[8192];
            int n;
            while ((n = r.read(buf)) > 0) html.append(buf, 0, n);
        } finally {
            if (r != null) try { r.close(); } catch (Exception ignored) {}
            c.disconnect();
        }

        URL baseUrl = new URL(base);
        Set<String> out = new LinkedHashSet<String>();   // de-dupe, keep order
        Matcher m = HREF.matcher(html);
        while (m.find()) {
            String href = m.group(1).trim();
            if (href.isEmpty() || href.startsWith("?") || href.startsWith("#")
                    || href.startsWith("..") || "/".equals(href)) continue;
            String abs = new URL(baseUrl, href).toString();
            if (isImage(abs)) out.add(abs);
        }
        return new ArrayList<String>(out);
    }

    @Override
    public InputStream open(String ref) throws Exception {
        return open(ref, "GET").getInputStream();
    }

    private HttpURLConnection open(String u, String method) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(8000);
        c.setReadTimeout(15000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", "TrapLauncher");
        return c;
    }

    static boolean isImage(String u) {
        String s = u.toLowerCase();
        int q = s.indexOf('?');
        if (q >= 0) s = s.substring(0, q);
        return s.endsWith(".jpg") || s.endsWith(".jpeg") || s.endsWith(".png")
                || s.endsWith(".webp") || s.endsWith(".bmp") || s.endsWith(".gif");
    }
}
