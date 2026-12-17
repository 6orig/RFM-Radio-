package com.vlad805.fmradio.online;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Radio Browser is a community-maintained directory. Metadata is not authoritative. */
public final class RadioDirectory {
    private RadioDirectory() {}
    private static List<String> servers() {
        Set<String> hosts = new LinkedHashSet<>();
        try {
            for (InetAddress address : InetAddress.getAllByName("all.api.radio-browser.info")) {
                String host = address.getCanonicalHostName().toLowerCase(Locale.ROOT);
                if (host.endsWith(".api.radio-browser.info")) hosts.add(host);
            }
        } catch (Exception ignored) { }
        // Fallback mirrors if reverse DNS is unavailable on the device.
        hosts.add("de1.api.radio-browser.info"); hosts.add("nl1.api.radio-browser.info"); hosts.add("at1.api.radio-browser.info");
        List<String> result = new ArrayList<>(hosts); Collections.shuffle(result); return result;
    }
    private static String request(String path) throws Exception {
        Exception last = null;
        for (String host : servers()) {
            HttpURLConnection c = null;
            try {
                c = (HttpURLConnection) new URL("https://" + host + path).openConnection();
                c.setRequestProperty("User-Agent", "RFMRadio/0.11 Android");
                c.setConnectTimeout(5000); c.setReadTimeout(7000);
                if (c.getResponseCode() != 200) throw new java.io.IOException("Directory unavailable");
                try (InputStream in = c.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    byte[] b = new byte[8192]; int n, size = 0;
                    while ((n = in.read(b)) != -1) { size += n; if (size > 2_000_000) throw new java.io.IOException("Response too large"); out.write(b, 0, n); }
                    return out.toString("UTF-8");
                }
            } catch (Exception e) { last = e; } finally { if (c != null) c.disconnect(); }
        }
        throw last == null ? new java.io.IOException("No directory servers") : last;
    }
    public static boolean safeStream(String value) {
        try {
            URI u = new URI(value);
            String h = u.getHost();
            return "https".equalsIgnoreCase(u.getScheme()) && h != null && h.contains(".")
                    && u.getUserInfo() == null && !h.matches("[0-9.]+") && !h.endsWith(".local") && !h.endsWith(".localhost");
        } catch (Exception e) { return false; }
    }
    public static List<Stations.Station> load(String filter) throws Exception {
        String query = "/json/stations/search?language=arabic&is_https=true&hidebroken=true&order=votes&reverse=true&limit=200";
        if ("QURAN".equals(filter)) query += "&tag=quran";
        else if (Stations.isArabCountry(filter)) query += "&countrycode=" + filter;
        JSONArray data = new JSONArray(request(query));
        List<Stations.Station> result = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.optJSONObject(i); if (item == null) continue;
            String name = item.optString("name", "").trim(), code = item.optString("countrycode", "").toUpperCase(Locale.ROOT);
            String lang = item.optString("language", "").toLowerCase(Locale.ROOT);
            String url = item.optString("url_resolved", ""), uuid = item.optString("stationuuid", "");
            if (!Stations.isArabCountry(code) || !lang.contains("arabic") || name.isEmpty() || !safeStream(url) || !seen.add(url)) continue;
            if (Stations.isArabCountry(filter) && !filter.equals(code)) continue;
            String tags = (item.optString("tags", "") + " " + name).toLowerCase(Locale.ROOT);
            boolean quran = tags.contains("quran") || tags.contains("koran") || tags.contains("coran") || tags.contains("قرآن");
            if ("QURAN".equals(filter) && !quran) continue;
            result.add(new Stations.Station(name, code, url, uuid, quran));
        }
        return result;
    }
    public static void countClick(String uuid) {
        if (uuid == null || !uuid.matches("[0-9a-fA-F-]{36}")) return;
        try { request("/json/url/" + uuid); } catch (Exception ignored) { }
    }
}
