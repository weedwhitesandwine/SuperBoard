package io.github.weedwhitesandwine.superboard;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.Html;
import android.util.Log;
import android.util.Xml;

import org.json.JSONArray;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Fetches everything over the tablet's own Wi-Fi and keeps the last good copy of each part on disk. */
final class Fetch {
    private static final String TAG = "SuperBoard";
    private final Context ctx;
    private final Prefs prefs;

    Fetch(Context c, Prefs p) {
        ctx = c.getApplicationContext();
        prefs = p;
    }

    // ---------------------------------------------------------------- plumbing
    static byte[] getBytes(String url) throws Exception {
        return getBytes(url, 0);
    }

    private static byte[] getBytes(String url, int hops) throws Exception {
        if (hops > 5) throw new Exception("too many redirects " + url);
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", "Mozilla/5.0");
        c.setRequestProperty("Accept", "*/*");
        int code = c.getResponseCode();
        if (code >= 300 && code < 400) {   // https -> http hops are not followed automatically
            String to = c.getHeaderField("Location");
            c.disconnect();
            if (to != null) return getBytes(new URL(new URL(url), to).toString(), hops + 1);
        }
        if (code != 200) throw new Exception("HTTP " + code + " " + url);
        try (InputStream in = c.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[16384];
            int n;
            while ((n = in.read(b)) > 0) out.write(b, 0, n);
            return out.toByteArray();
        } finally {
            c.disconnect();
        }
    }

    static String get(String url) throws Exception {
        return new String(getBytes(url), StandardCharsets.UTF_8);
    }

    static String enc(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    File file(String name) {
        return new File(ctx.getFilesDir(), name);
    }

    String read(String name) {
        try {
            File f = file(name);
            return f.exists() ? new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8) : null;
        } catch (Exception e) {
            return null;
        }
    }

    void write(String name, String data) {
        try {
            File tmp = file(name + ".tmp");
            try (FileOutputStream o = new FileOutputStream(tmp)) {
                o.write(data.getBytes(StandardCharsets.UTF_8));
            }
            tmp.renameTo(file(name));
        } catch (Exception e) {
            Log.w(TAG, "write " + name, e);
        }
    }

    JSONObject readObj(String name) {
        try {
            String s = read(name);
            return s == null ? null : new JSONObject(s);
        } catch (Exception e) {
            return null;
        }
    }

    // ---------------------------------------------------------------- weather (Open-Meteo)
    /** False if there's nothing to fetch; throws if the fetch failed. */
    boolean weather() throws Exception {
        if (!prefs.hasCity()) return false;
        boolean f = prefs.fahrenheit();
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + prefs.lat() + "&longitude=" + prefs.lon()
                + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,surface_pressure,weather_code,is_day"
                + "&hourly=temperature_2m,precipitation_probability,weather_code,is_day"
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset,uv_index_max"
                + "&timezone=auto&forecast_days=8&timeformat=unixtime"
                + (f ? "&temperature_unit=fahrenheit&wind_speed_unit=mph" : "");
        JSONObject j = new JSONObject(get(url));
        j.put("_t", System.currentTimeMillis());
        j.put("_f", f);
        write("weather.json", j.toString());
        return true;
    }

    // ---------------------------------------------------------------- markets (Yahoo Finance)
    boolean markets() throws Exception {
        JSONObject old = readObj("markets.json");
        JSONObject out = new JSONObject();
        int ok = 0, tried = 0;
        long now = System.currentTimeMillis();
        for (String id : prefs.list("markets")) {
            String[] m = Catalog.market(id);
            if (m == null) continue;
            JSONObject was = old == null ? null : old.optJSONObject(id);
            if (was != null && !due(was, now)) {   // closed: keep the last prices, ask again once it opens
                out.put(id, was);
                continue;
            }
            tried++;
            try {
                String q = enc(m[2]);
                JSONObject r = null;
                Exception last = null;
                for (int a = 0; a < 3 && r == null; a++) {
                    try {
                        r = new JSONObject(get("https://query" + (1 + a % 2) + ".finance.yahoo.com/v8/finance/chart/" + q + "?range=1mo&interval=1d"))
                                .getJSONObject("chart").getJSONArray("result").getJSONObject(0);
                    } catch (Exception e) {
                        last = e;
                        Thread.sleep(1500);
                    }
                }
                if (r == null) throw last;
                JSONObject meta = r.getJSONObject("meta");
                JSONArray close = r.getJSONObject("indicators").getJSONArray("quote").getJSONObject(0).getJSONArray("close");
                JSONArray pts = new JSONArray();
                for (int i = 0; i < close.length(); i++) if (!close.isNull(i)) pts.put(close.getDouble(i));
                double price = meta.getDouble("regularMarketPrice");
                double prev = pts.length() >= 2 ? pts.getDouble(pts.length() - 2) : meta.optDouble("chartPreviousClose", price);
                JSONObject o = new JSONObject();
                o.put("price", price).put("prev", prev).put("pts", pts).put("time", meta.optLong("regularMarketTime") * 1000);
                JSONObject reg = meta.optJSONObject("currentTradingPeriod");
                reg = reg == null ? null : reg.optJSONObject("regular");
                if (reg != null) o.put("open", reg.optLong("start") * 1000).put("close", reg.optLong("end") * 1000);
                o.put("got", now);
                out.put(id, o);
                ok++;
            } catch (Exception e) {
                Log.w(TAG, "market " + id + ": " + e);
                if (old != null && old.has(id)) out.put(id, old.get(id));
            }
            Thread.sleep(250);
        }
        if (ok == 0 && tried > 0) throw new Exception("no market answered");   // keeps the older prices on screen
        if (tried == 0) {   // every market closed: nothing new to fetch, but the prices on hand count as fresh
            file("markets.json").setLastModified(now);
            return false;
        }
        out.put("_t", System.currentTimeMillis());
        write("markets.json", out.toString());
        return true;
    }

    /** Whether a market is worth asking again. Yahoo gives each market's current or next session: before it opens
     *  the last prices are final, so it waits; while it's open (and trading, or in its first hour, as Yahoo's
     *  last-trade time can lag) it's asked at every update; once it's closed it's asked once more for the closing
     *  price, then once an hour until Yahoo moves on to the next session. A market that's "open" but hasn't traded
     *  for two hours (a holiday, currencies at the weekend) is asked hourly. */
    static boolean due(JSONObject m, long now) {
        long open = m.optLong("open"), close = m.optLong("close"), got = m.optLong("got"), traded = m.optLong("time");
        if (open == 0 || close == 0 || got == 0) return true;
        boolean hourly = now - got >= 60 * 60_000L;
        long settled = close + 30 * 60_000L;
        if (now < open) return false;   // waiting for the session: the prices on hand are final
        if (now <= settled) return got < open || now - open < 60 * 60_000L || now - traded < 2 * 60 * 60_000L || hourly;
        return got < settled || hourly;
    }

    // ---------------------------------------------------------------- headlines
    static final class Item {
        String src, title, desc, url;
        long t;
    }

    boolean news() throws Exception {
        List<List<Item>> per = new ArrayList<>();
        int tried = 0;
        for (String id : prefs.list("sources")) {
            String[] s = Catalog.source(id);
            if (s == null) continue;
            tried++;
            try {
                per.add(s[5].equals("cnn") ? cnn(s) : rss(s));
            } catch (Exception e) {
                Log.w(TAG, "news " + id + ": " + e);
            }
        }
        JSONArray arr = new JSONArray();
        java.util.Set<String> seen = new java.util.HashSet<>();  // the same story often runs in two feeds (BBC World and BBC News)
        for (int i = 0; i < 60 && arr.length() < 40; i++) {     // take turns between the sources, each in its own order
            boolean any = false;
            for (List<Item> l : per) {
                if (i < l.size()) {
                    Item it = l.get(i);
                    any = true;
                    if (!seen.add(it.title.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", ""))) continue;
                    arr.put(new JSONObject().put("src", it.src).put("title", it.title).put("desc", it.desc == null ? "" : it.desc)
                            .put("t", it.t).put("url", it.url == null ? "" : it.url));
                }
            }
            if (!any) break;
        }
        if (arr.length() == 0) {
            if (tried > 0) throw new Exception("no headlines came");   // keeps the older ones on screen
            write("news.json", new JSONObject().put("_t", System.currentTimeMillis()).put("items", arr).toString());   // none chosen
            return false;
        }
        write("news.json", new JSONObject().put("_t", System.currentTimeMillis()).put("items", arr).toString());
        return true;
    }

    private static final Pattern SKIP = Pattern.compile("/(videos?|live|av|sounds|iplayer|programmes)/");

    private List<Item> rss(String[] s) throws Exception {
        XmlPullParser x = Xml.newPullParser();
        x.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
        x.setInput(new StringReader(get(s[4])));
        List<Item> out = new ArrayList<>();
        Item cur = null;
        String link = null;
        for (int ev = x.getEventType(); ev != XmlPullParser.END_DOCUMENT; ev = x.next()) {
            if (ev == XmlPullParser.START_TAG) {
                String n = x.getName();
                if (n.equals("item") || n.equals("entry")) {
                    cur = new Item();
                    cur.src = s[3];
                    link = null;
                } else if (cur != null) {
                    switch (n) {
                        case "title": cur.title = clean(x.nextText()); break;
                        case "description": case "summary": if (cur.desc == null) cur.desc = clean(x.nextText()); break;
                        case "link": {
                            String h = x.getAttributeValue(null, "href");
                            if (h == null) h = x.nextText();
                            else {   // Atom: an entry can also link to its comments or to the feed itself
                                String rel = x.getAttributeValue(null, "rel");
                                if (rel != null && !rel.equals("alternate")) break;
                            }
                            if (link == null) link = h;
                            break;
                        }
                        case "pubDate": case "dc:date": case "updated": case "published": if (cur.t == 0) cur.t = date(x.nextText()); break;
                        default:
                    }
                }
            } else if (ev == XmlPullParser.END_TAG && cur != null && (x.getName().equals("item") || x.getName().equals("entry"))) {
                boolean skip = link != null && SKIP.matcher(link).find();
                cur.url = webAddress(s[4], link);
                if (cur.title != null && !cur.title.isEmpty() && !skip) out.add(cur);
                cur = null;
                if (out.size() >= 25) break;
            }
        }
        return out;
    }

    private List<Item> cnn(String[] s) throws Exception {
        String h = get(s[4]);
        Matcher m = Pattern.compile("<li class=\"card--lite\">\\s*<a href=\"([^\"]+)\">\\s*(.*?)\\s*</a>", Pattern.DOTALL).matcher(h);
        List<Item> out = new ArrayList<>();
        while (m.find() && out.size() < 25) {
            Item it = new Item();
            it.src = s[3];
            it.url = webAddress(s[4], m.group(1));
            it.title = clean(m.group(2));
            if (!it.title.isEmpty()) out.add(it);
        }
        return out;
    }

    /** An article's full address (a feed may give it relative to its own), or "" unless it's an ordinary web page. */
    static String webAddress(String base, String link) {
        if (link == null || link.trim().isEmpty()) return "";
        try {
            java.net.URL u = new java.net.URL(new java.net.URL(base), link.trim());
            String p = u.getProtocol().toLowerCase(Locale.ROOT);
            return (p.equals("http") || p.equals("https")) && !u.getHost().isEmpty() ? u.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    static String clean(String s) {
        if (s == null) return "";
        String t = Html.fromHtml(s.replaceAll("(?s)<[^>]+>", " "), Html.FROM_HTML_MODE_LEGACY).toString();
        return t.replaceAll("\\s+", " ").trim();
    }

    static long date(String s) {
        s = s == null ? "" : s.trim();
        try {
            return OffsetDateTime.parse(s).toInstant().toEpochMilli();
        } catch (Exception ignored) {
        }
        for (String f : new String[]{"EEE, d MMM yyyy HH:mm:ss Z", "EEE, d MMM yyyy HH:mm:ss zzz", "EEE, d MMM yyyy HH:mm Z", "yyyy-MM-dd'T'HH:mm:ssXXX"}) {
            try {
                return new SimpleDateFormat(f, Locale.US).parse(s).getTime();
            } catch (Exception ignored) {
            }
        }
        return 0;
    }

    // ---------------------------------------------------------------- your team (ESPN)
    boolean team() throws Exception {
        String lg = prefs.league(), id = prefs.teamId();
        if (lg.isEmpty() || id.isEmpty() || !prefs.card().equals("team")) return false;
        String base = "https://site.api.espn.com/apis/site/v2/sports/" + lg + "/teams/" + id + "/schedule";
        boolean soccer = lg.startsWith("soccer/");
        List<JSONObject> evs = new ArrayList<>();
        addEvents(evs, new JSONObject(get(base)));
        if (soccer) addEvents(evs, new JSONObject(get(base + "?fixture=true")));
        JSONObject next = null, last = null;
        long now = System.currentTimeMillis(), nextT = Long.MAX_VALUE, lastT = 0;
        for (JSONObject e : evs) {
            long t = espnDate(e.optString("date"));
            JSONObject comp = e.getJSONArray("competitions").getJSONObject(0);
            JSONObject type = comp.getJSONObject("status").getJSONObject("type");
            String state = type.optString("state"), status = type.optString("name");
            if (status.contains("POSTPONED") || status.contains("CANCELED") || status.contains("ABANDONED") || status.contains("SUSPENDED")) continue;
            boolean done = type.optBoolean("completed") || state.equals("post") && !score(comp.getJSONArray("competitors").getJSONObject(0)).isEmpty();
            if (state.equals("post") && !done) continue;   // over but with no result: neither the last match nor the next
            JSONObject us = null, them = null;
            JSONArray cs = comp.getJSONArray("competitors");
            for (int i = 0; i < cs.length(); i++) {
                JSONObject c = cs.getJSONObject(i);
                if (c.getJSONObject("team").optString("id").equals(id)) us = c; else them = c;
            }
            if (us == null || them == null) continue;
            JSONObject o = new JSONObject();
            o.put("t", t).put("opp", them.getJSONObject("team").optString("displayName"))
                    .put("home", "home".equals(us.optString("homeAway")))
                    .put("live", state.equals("in"));
            if (done) {
                o.put("us", score(us)).put("them", score(them));
                if (t > lastT) { lastT = t; last = o; }
            } else if (t < nextT && t > now - 4 * 3600_000L) {
                nextT = t;
                next = o;
            }
        }
        JSONObject out = new JSONObject().put("_t", now);
        if (next != null) out.put("next", next);
        if (last != null) out.put("last", last);
        write("team.json", out.toString());
        return true;
    }

    private static void addEvents(List<JSONObject> l, JSONObject j) throws Exception {
        JSONArray a = j.optJSONArray("events");
        if (a != null) for (int i = 0; i < a.length(); i++) l.add(a.getJSONObject(i));
    }

    private static String score(JSONObject c) {
        Object s = c.opt("score");
        if (s instanceof JSONObject) return ((JSONObject) s).optString("displayValue");
        return s == null ? "" : String.valueOf(s);
    }

    static long espnDate(String s) {
        try {
            return OffsetDateTime.parse(s).toInstant().toEpochMilli();
        } catch (Exception e) {
            return 0;
        }
    }

    /** The team's crest, kept on disk. */
    Bitmap logo() {
        String url = prefs.teamLogo();
        if (url.isEmpty()) return null;
        File f = file("logo-" + Integer.toHexString(url.hashCode()) + ".png");
        try {
            if (!f.exists()) {
                byte[] b = getBytes(url);
                try (FileOutputStream o = new FileOutputStream(f)) {
                    o.write(b);
                }
            }
            return BitmapFactory.decodeFile(f.getPath());
        } catch (Exception e) {
            return null;
        }
    }

    static JSONArray teams(String league) throws Exception {
        JSONArray t = new JSONObject(get("https://site.api.espn.com/apis/site/v2/sports/" + league + "/teams"))
                .getJSONArray("sports").getJSONObject(0).getJSONArray("leagues").getJSONObject(0).getJSONArray("teams");
        JSONArray out = new JSONArray();
        for (int i = 0; i < t.length(); i++) {
            JSONObject o = t.getJSONObject(i).getJSONObject("team");
            JSONArray logos = o.optJSONArray("logos");
            out.put(new JSONObject().put("id", o.optString("id")).put("name", o.optString("displayName"))
                    .put("short", o.optString("shortDisplayName")).put("logo", logos != null && logos.length() > 0 ? logos.getJSONObject(0).optString("href") : ""));
        }
        return out;
    }

    // ---------------------------------------------------------------- quote of the day (ZenQuotes, FavQs as backup)
    void quote() throws Exception {
        if (!prefs.card().equals("quote")) return;
        String today = LocalDate.now(prefs.zone()).toString();
        JSONObject old = readObj("quote.json");
        if (old != null && today.equals(old.optString("day"))) return;
        String q, a;
        try {
            JSONObject o = new JSONArray(get("https://zenquotes.io/api/today")).getJSONObject(0);
            q = o.optString("q");
            a = o.optString("a");
        } catch (Exception e) {
            JSONObject o = new JSONObject(get("https://favqs.com/api/qotd")).getJSONObject("quote");
            q = o.optString("body");
            a = o.optString("author");
        }
        if (q == null || q.trim().isEmpty()) throw new Exception("no quote");
        write("quote.json", new JSONObject().put("q", q.trim()).put("a", a == null ? "" : a.trim()).put("day", today).toString());
    }

    // ---------------------------------------------------------------- public holidays (Nager.Date)
    void holidays() throws Exception {
        String cc = prefs.cityCountry();
        if (cc.isEmpty()) return;
        int y = LocalDate.now(prefs.zone()).getYear();
        for (int year : new int[]{y, y + 1}) {
            String name = "holidays-" + cc + "-" + year + ".json";
            if (file(name).exists() && System.currentTimeMillis() - file(name).lastModified() < 7 * 86400_000L) continue;
            write(name, get("https://date.nager.at/api/v3/PublicHolidays/" + year + "/" + cc));
        }
    }

    /** {date, name} of public holidays from today on, nearest first. */
    List<String[]> upcomingHolidays(ZoneId zone) {
        List<String[]> out = new ArrayList<>();
        String cc = prefs.cityCountry();
        if (cc.isEmpty()) return out;
        LocalDate today = LocalDate.now(zone);
        for (int year : new int[]{today.getYear(), today.getYear() + 1}) {
            try {
                String s = read("holidays-" + cc + "-" + year + ".json");
                if (s == null) continue;
                JSONArray a = new JSONArray(s);
                for (int i = 0; i < a.length(); i++) {
                    JSONObject h = a.getJSONObject(i);
                    if (!h.optBoolean("global", true)) continue;
                    LocalDate d = LocalDate.parse(h.getString("date"));
                    if (d.isBefore(today)) continue;
                    String nm = I18n.lang.equals("en") ? h.optString("name") : h.optString("localName", h.optString("name"));
                    if (!out.isEmpty() && out.get(out.size() - 1)[0].equals(d.toString())) continue;
                    out.add(new String[]{d.toString(), nm});
                }
            } catch (Exception ignored) {
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- city search (Open-Meteo geocoding)
    static JSONArray geocode(String name, String lang) throws Exception {
        String l = lang.startsWith("zh") ? "zh" : lang;
        JSONObject j = new JSONObject(get("https://geocoding-api.open-meteo.com/v1/search?count=12&format=json&language=" + l + "&name=" + enc(name)));
        JSONArray r = j.optJSONArray("results");
        return r == null ? new JSONArray() : r;
    }

    /** Fetches everything; true if at least one part came through, or there was nothing to fetch. */
    // ---------------------------------------------------------------- the parts of an update
    static final String WEATHER = "weather", MARKETS = "markets", NEWS = "news", TEAM = "team", CALENDARS = "calendars",
            QUOTE = "quote", HOLIDAYS = "holidays";
    static final java.util.Set<String> EVERY = new java.util.HashSet<>(java.util.Arrays.asList(WEATHER, MARKETS, NEWS, TEAM, CALENDARS, QUOTE, HOLIDAYS));

    /** When each part was last tried, this session; with its file on disk, how old the part is. */
    private final java.util.Map<String, Long> tried = new java.util.concurrent.ConcurrentHashMap<>();

    /** Whether a part was last fetched (or tried) longer ago than the update interval. The quote and the holidays
     *  never count: they keep their own day and week, and simply come along with the next update. */
    boolean stale(String part, int updateMin) {
        if (part.equals(QUOTE) || part.equals(HOLIDAYS)) return false;
        String name = part.equals(CALENDARS) ? "calendar.json" : part + ".json";
        long t = Math.max(file(name).lastModified(), tried.containsKey(part) ? tried.get(part) : 0);
        return System.currentTimeMillis() - t >= updateMin * 60_000L;
    }

    /** Fetches the parts asked for (the ones some page that will come up needs), nothing else. */
    boolean all(java.util.Set<String> parts) {
        int good = 0, bad = 0;   // parts that fetched, parts that failed; a part with nothing to fetch counts as neither
        long now = System.currentTimeMillis();
        for (String part : parts) tried.put(part, now);
        if (parts.contains(WEATHER)) try { if (weather()) good++; } catch (Exception e) { bad++; Log.w(TAG, "weather: " + e); }
        if (parts.contains(MARKETS)) try { if (markets()) good++; } catch (Exception e) { bad++; Log.w(TAG, "markets: " + e); }
        if (parts.contains(NEWS)) try { if (news()) good++; } catch (Exception e) { bad++; Log.w(TAG, "news: " + e); }
        if (parts.contains(TEAM)) try { if (team()) good++; } catch (Exception e) { bad++; Log.w(TAG, "team: " + e); }
        if (parts.contains(CALENDARS)) try { if (Calendars.fetch(this, prefs)) good++; } catch (Exception e) { bad++; Log.w(TAG, "calendars: " + e); }
        boolean ok = good > 0 || bad == 0;
        if (parts.contains(QUOTE)) try { quote(); } catch (Exception e) { Log.w(TAG, "quote: " + e); }
        if (parts.contains(HOLIDAYS)) try { holidays(); } catch (Exception e) { Log.w(TAG, "holidays: " + e); }
        if (ok) write("last-ok", String.valueOf(System.currentTimeMillis()));
        try { tidy(); } catch (Exception e) { Log.w(TAG, "tidy: " + e); }
        return ok;
    }

    /** Keeps the app's own storage from growing: only the current team's badge and last, this and next year's
     *  holidays for the weather city's country stay; anything else from earlier choices or years goes. */
    void tidy() {
        File[] fs = ctx.getFilesDir().listFiles();
        if (fs == null) return;
        String logo = prefs.teamLogo().isEmpty() ? "" : "logo-" + Integer.toHexString(prefs.teamLogo().hashCode()) + ".png";
        int y = LocalDate.now(prefs.zone()).getYear();
        String cc = prefs.cityCountry();
        java.util.Set<String> keep = new java.util.HashSet<>(java.util.Arrays.asList(
                "holidays-" + cc + "-" + (y - 1) + ".json", "holidays-" + cc + "-" + y + ".json", "holidays-" + cc + "-" + (y + 1) + ".json"));
        for (File f : fs) {
            String n = f.getName();
            boolean stale = n.startsWith("logo-") && !n.equals(logo)
                    || n.startsWith("holidays-") && !keep.contains(n)
                    || n.endsWith(".tmp") && System.currentTimeMillis() - f.lastModified() > 3600_000L;
            if (stale && f.isFile()) f.delete();
        }
    }
}
