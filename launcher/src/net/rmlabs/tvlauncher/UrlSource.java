package net.rmlabs.tvlauncher;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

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
import java.util.zip.GZIPInputStream;

/**
 * Pulls images from an HTTP(S) URL: either a directory listing (nginx/Apache
 * autoindex, Python http.server, etc.) or a JSON image manifest. The response
 * is auto-detected: a JSON body is parsed as a manifest, anything else is
 * parsed as HTML href links.
 */
public class UrlSource implements WpSource {
    private final String base;
    private static final Pattern HREF = Pattern.compile("href=\"([^\"]+)\"", Pattern.CASE_INSENSITIVE);

    public UrlSource(String base) {
        // Keep the URL as given: it may point at a file (e.g. a JSON
        // manifest) rather than a directory. Directory listings are
        // normalized by the server's own redirect (/dir -> /dir/) and
        // relative refs resolve against the final URL (see list()).
        this.base = base;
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
        String type;
        String body;
        URL finalUrl = null;
        try {
            type = c.getContentType();
            body = readStream(c);
            finalUrl = c.getURL();   // may differ from base after redirects
        } finally {
            c.disconnect();
        }

        URL baseUrl = finalUrl != null ? finalUrl : new URL(base);
        Set<String> out = new LinkedHashSet<String>();   // de-dupe, keep order
        if (isJsonBody(type, body)) {
            parseJson(body, baseUrl, out);
        } else {
            parseHtml(body, baseUrl, out);
        }
        return new ArrayList<String>(out);
    }

    /** Reads the response body, transparently gunzipping if the server sends gzip. */
    private String readStream(HttpURLConnection c) throws Exception {
        InputStream in = c.getInputStream();
        if ("gzip".equalsIgnoreCase(c.getContentEncoding())) {
            in = new GZIPInputStream(in);
        }
        BufferedReader r = null;
        try {
            r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[8192];
            int n;
            while ((n = r.read(buf)) > 0) sb.append(buf, 0, n);
            return sb.toString();
        } finally {
            if (r != null) try { r.close(); } catch (Exception ignored) {}
        }
    }

    /** JSON if the server says so via Content-Type, else sniff the body. */
    private boolean isJsonBody(String contentType, String body) {
        if (contentType != null && contentType.toLowerCase().contains("json")) return true;
        String s = body.trim();
        return s.startsWith("{") || s.startsWith("[");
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

    /**
     * Parses a JSON image manifest. Accepts either a top-level array of
     * entries or an object with an "images" array. Each entry provides
     * "url" (absolute) or "path" (relative to the manifest URL).
     * The manifest is authoritative: entries are not extension-filtered.
     */
    private void parseJson(String body, URL baseUrl, Set<String> out) {
        try {
            JSONArray images;
            String s = body.trim();
            if (s.startsWith("[")) {
                images = new JSONArray(s);
            } else {
                JSONObject obj = new JSONObject(s);
                images = obj.optJSONArray("images");
            }
            if (images == null) {
                Log.w("TrapWp", "JSON response has no \"images\" array, ignoring");
                return;
            }
            for (int i = 0; i < images.length(); i++) {
                String ref = null;
                Object v = images.opt(i);
                if (v instanceof JSONObject) {
                    JSONObject e = (JSONObject) v;
                    ref = e.optString("url", null);
                    if (ref == null || ref.isEmpty()) ref = e.optString("path", null);
                } else if (v instanceof String) {
                    ref = (String) v;
                }
                if (ref == null || ref.trim().isEmpty()) continue;
                ref = ref.trim();
                String abs;
                if (ref.startsWith("http://") || ref.startsWith("https://")) {
                    abs = ref;
                } else {
                    abs = new URL(baseUrl, ref).toString();
                }
                out.add(abs);
            }
        } catch (Exception e) {
            Log.e("TrapWp", "failed to parse JSON image manifest", e);
        }
    }

    /** Parses an HTML directory listing, keeping image hrefs. */
    private void parseHtml(String html, URL baseUrl, Set<String> out) throws Exception {
        Matcher m = HREF.matcher(html);
        while (m.find()) {
            String href = m.group(1).trim();
            if (href.isEmpty() || href.startsWith("?") || href.startsWith("#")
                    || href.startsWith("..") || "/".equals(href)) continue;
            String abs = new URL(baseUrl, href).toString();
            if (isImage(abs)) out.add(abs);
        }
    }

    static boolean isImage(String u) {
        String s = u.toLowerCase();
        int q = s.indexOf('?');
        if (q >= 0) s = s.substring(0, q);
        return s.endsWith(".jpg") || s.endsWith(".jpeg") || s.endsWith(".png")
                || s.endsWith(".webp") || s.endsWith(".bmp") || s.endsWith(".gif");
    }
}
