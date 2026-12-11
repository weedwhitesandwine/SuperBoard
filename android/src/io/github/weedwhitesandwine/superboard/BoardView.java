package io.github.weedwhitesandwine.superboard;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Path;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.IsoFields;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Draws the pages (Today, Agenda, Briefing, Pictures) and the tap menu. */
final class BoardView extends View {
    static final int TODAY = 0, BRIEFING = 1, PICTURES = 2, AGENDA = 3;

    interface Host {
        void swipe(int dir);
        void tap(float xu, float yu);
    }

    private final Ink k = new Ink();
    private final Prefs prefs;
    private final Fetch fetch;
    private final Host host;
    private final GestureDetector gestures;
    private final Map<String, Bitmap> icons = new HashMap<>();
    final Agenda agenda;

    int page = TODAY;
    boolean menu;
    int battery = -1;
    boolean lowBattery;   // on battery and low: the board has let go of the screen, so the tablet sleeps as usual
    Bitmap photo;
    String photoNote;   // shown when there are no photos

    // data, loaded by reload()
    private JSONObject wx, mk, news, team, quote;
    private Bitmap logo;
    private long lastOk, lastTry;
    private boolean lastFailed;

    BoardView(Context c, Prefs p, Fetch f, Host h) {
        super(c);
        prefs = p;
        fetch = f;
        host = h;
        agenda = new Agenda(this, k, p);
        Ink.init(c.getAssets());
        setBackgroundColor(Color.WHITE);
        gestures = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                if (a == null) return false;
                float dx = b.getX() - a.getX(), dy = b.getY() - a.getY();
                if (Math.abs(dx) > getWidth() * 0.12f && Math.abs(dx) > Math.abs(dy) * 1.5f) {
                    host.swipe(dx < 0 ? 1 : -1);
                    return true;
                }
                return false;
            }

            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                host.tap(e.getX() / k.s, e.getY() / k.s);
                return true;
            }
        });
        for (String n : new String[]{"sun", "moon", "part", "partn", "cloud", "fog", "drizzle", "rain", "heavy", "storm", "snow", "sleet"})
            icons.put(n, load("wx_" + n));
        for (String n : new String[]{"humidity", "wind", "pressure", "uv", "sunrise", "sunset"}) icons.put(n, load("ic_" + n));
    }

    private Bitmap load(String name) {
        int id = getResources().getIdentifier(name, "drawable", getContext().getPackageName());
        return id == 0 ? null : BitmapFactory.decodeResource(getResources(), id);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        return gestures.onTouchEvent(e) || super.onTouchEvent(e);
    }

    void reload() {
        hols = null;
        wx = fetch.readObj("weather.json");
        mk = fetch.readObj("markets.json");
        news = fetch.readObj("news.json");
        team = fetch.readObj("team.json");
        quote = fetch.readObj("quote.json");
        agenda.reload(fetch);
        String ok = fetch.read("last-ok");
        lastOk = ok == null ? 0 : Long.parseLong(ok.trim());
        invalidate();
    }

    void setLogo(Bitmap b) {
        logo = b;
    }

    void fetchState(boolean failed) {
        lastFailed = failed;
        lastTry = System.currentTimeMillis();
    }

    JSONObject weather() {
        return wx;
    }

    /** The pages in swipe order; the Agenda only once a calendar is added. */
    int[] pages() {
        return agenda.any() ? new int[]{TODAY, AGENDA, BRIEFING, PICTURES} : new int[]{TODAY, BRIEFING, PICTURES};
    }

    /** The parts of an update a page shows. */
    Set<String> needs(int p) {
        Set<String> s = new HashSet<>();
        boolean city = prefs.hasCity();
        if (p == TODAY) {
            if (city) s.add(Fetch.WEATHER);
            if (prefs.card().equals("team") && !prefs.teamId().isEmpty()) s.add(Fetch.TEAM);
            if (prefs.card().equals("quote")) s.add(Fetch.QUOTE);
            if (agenda.any()) s.add(Fetch.CALENDARS);
            s.add(Fetch.HOLIDAYS);
        } else if (p == AGENDA) {
            if (city) s.add(Fetch.WEATHER);
            s.add(Fetch.CALENDARS);
            s.add(Fetch.HOLIDAYS);
        } else if (p == BRIEFING) {
            if (city) s.add(Fetch.WEATHER);
            s.add(Fetch.MARKETS);
            s.add(Fetch.NEWS);
        } else if (p == PICTURES && prefs.clockTag() && city) s.add(Fetch.WEATHER);
        return s;
    }

    boolean portrait() {
        return getHeight() > getWidth();
    }

    boolean nomad() {
        return Math.min(getWidth(), getHeight()) < 1700;
    }

    /** Layout units: one unit is two pixels on both tablets, either way up. */
    float W() {
        return portrait() ? (nomad() ? 702 : 960) : (nomad() ? 936 : 1280);
    }

    float H() {
        return portrait() ? (nomad() ? 936 : 1280) : (nomad() ? 702 : 960);
    }

    // ---------------------------------------------------------------- formatting
    ZoneId zone() {
        return prefs.zone();
    }

    ZonedDateTime now() {
        return ZonedDateTime.now(zone());
    }

    String hm(long ms) {
        ZonedDateTime t = Instant.ofEpochMilli(ms).atZone(zone());
        return t.format(DateTimeFormatter.ofPattern(prefs.h24() ? "HH:mm" : "h:mm a", I18n.locale()));
    }

    String dateLong(ZonedDateTime t) {
        String p;
        switch (I18n.lang) {
            case "es": p = "EEEE, d 'de' MMMM"; break;
            case "fr": case "it": p = "EEEE d MMMM"; break;
            case "de": p = "EEEE, d. MMMM"; break;
            case "ja": p = "M月d日 EEEE"; break;
            case "zh": case "zht": p = "M月d日 EEEE"; break;
            default: p = "EEEE, d MMMM";
        }
        String s = t.format(DateTimeFormatter.ofPattern(p, I18n.locale()));
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    String dateShort(long ms) {
        ZonedDateTime t = Instant.ofEpochMilli(ms).atZone(zone());
        String p = I18n.cjk() ? "M/d (EEE)" : "EEE d MMM";
        return t.format(DateTimeFormatter.ofPattern(p, I18n.locale()));
    }

    static String deg(double v) {
        return Math.round(v) + "°";
    }

    Bitmap wxIcon(int code, boolean day) {
        String n;
        if (code <= 1) n = day ? "sun" : "moon";
        else if (code == 2) n = day ? "part" : "partn";
        else if (code == 3) n = "cloud";
        else if (code == 45 || code == 48) n = "fog";
        else if (code >= 51 && code <= 55) n = "drizzle";
        else if (code == 56 || code == 57 || code == 66 || code == 67) n = "sleet";
        else if (code == 61 || code == 63 || code == 80 || code == 81) n = "rain";
        else if (code == 65 || code == 82) n = "heavy";
        else if ((code >= 71 && code <= 77) || code == 85 || code == 86) n = "snow";
        else if (code >= 95) n = "storm";
        else n = "cloud";
        return icons.get(n);
    }

    static String wxWords(int code) {
        String k;
        switch (code) {
            case 0: k = "wx_clear"; break;
            case 1: k = "wx_mclear"; break;
            case 2: k = "wx_part"; break;
            case 3: k = "wx_cloudy"; break;
            case 45: case 48: k = "wx_fog"; break;
            case 51: case 53: case 55: k = "wx_drizzle"; break;
            case 56: case 57: k = "wx_fdrizzle"; break;
            case 61: k = "wx_lrain"; break;
            case 63: k = "wx_rain"; break;
            case 65: k = "wx_hrain"; break;
            case 66: case 67: k = "wx_frain"; break;
            case 71: k = "wx_lsnow"; break;
            case 73: case 77: k = "wx_snow"; break;
            case 75: k = "wx_hsnow"; break;
            case 80: case 81: k = "wx_showers"; break;
            case 82: k = "wx_hshowers"; break;
            case 85: case 86: k = "wx_snshowers"; break;
            default: k = code >= 95 ? "wx_storm" : "wx_cloudy";
        }
        return I18n.t(k);
    }

    static String uvWord(double uv) {
        return I18n.t(uv < 3 ? "uv_low" : uv < 6 ? "uv_mod" : uv < 8 ? "uv_high" : uv < 11 ? "uv_vhigh" : "uv_ext");
    }

    // ---------------------------------------------------------------- drawing
    @Override
    protected void onDraw(Canvas canvas) {
        k.begin(canvas, getWidth() / W());
        canvas.drawColor(Color.WHITE);
        if (page == PICTURES) drawPictures();
        else if (page == BRIEFING) drawBriefing();
        else if (page == AGENDA && agenda.any()) agenda.draw();
        else drawToday();
        if (menu) drawMenu();
    }

    /** The calendar and the year grid start their weeks on the same day: the weather city's country's, else the language's. */
    Locale weekLocale() {
        return new Locale(I18n.locale().getLanguage(), prefs.cityCountry().isEmpty() ? I18n.locale().getCountry() : prefs.cityCountry());
    }

    private List<String[]> hols;
    private String holsDay = "";

    /** The coming public holidays, read from disk once a day (or after a reload) rather than on every draw. */
    List<String[]> holidays() {
        String day = LocalDate.now(zone()).toString();
        if (hols == null || !day.equals(holsDay)) {
            hols = fetch.upcomingHolidays(zone());
            holsDay = day;
        }
        return hols;
    }

    /** Where today is in the daily forecast: after midnight the data can still start with yesterday. */
    private static int d0(JSONObject d) {
        try {
            JSONArray t = d.getJSONArray("time");
            long nowS = System.currentTimeMillis() / 1000;
            int i = 0;
            while (i < t.length() - 1 && t.getLong(i + 1) <= nowS) i++;
            return i;
        } catch (Exception e) {
            return 0;
        }
    }

    String statusLine() {
        String s;
        if (lastOk == 0) s = I18n.t("loading");
        else if (lastFailed && System.currentTimeMillis() - lastOk > Math.max(30, prefs.updateMin() * 2) * 60_000L)
            s = I18n.f("offline", hm(lastOk));
        else s = I18n.f("updated", hm(lastOk));
        if (lowBattery) s += " · " + I18n.f("low_battery", battery);
        else if (battery >= 0) s += " · " + battery + "%";
        return s;
    }

    // ---- Today
    private void drawToday() {
        boolean n = nomad();
        ZonedDateTime now = now();
        float pad = n ? 24 : 34, top = n ? 22 : 30;
        float colR = n ? 300 : 406, gap = n ? 20 : 26;
        float colL = W() - pad * 2 - gap - colR;
        float xR = pad + colL + gap;

        // clock and date, on the right
        float r1 = n ? 150 : 214;
        float xE = W() - pad;
        String time = now.format(DateTimeFormatter.ofPattern(prefs.h24() ? "HH:mm" : "h:mm", I18n.locale()));
        float tSize = n ? 124 : 156, amSize = n ? 24 : 30;
        String am = prefs.h24() ? "" : now.format(DateTimeFormatter.ofPattern("a", I18n.locale()));
        float amW = am.isEmpty() ? 0 : k.width(am, amSize, 600) + 8;
        float tw = k.text(time, xE + 3 - amW, top + tSize * 0.74f, tSize, 300, Ink.INK, 1, false, -0.03f);
        if (!am.isEmpty()) k.text(am, xE - amW + 8, top + tSize * 0.74f, amSize, 600, Ink.INK, -1);
        float dy = top + tSize * 0.74f + (n ? 36 : 46);
        String date = dateLong(now);
        k.text(date, xE, dy, n ? 24 : 32, 700, Ink.INK, 1);
        String sub = I18n.f("week_n", now.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
        if (prefs.hasCity()) sub = prefs.cityName() + " · " + sub;
        k.text(sub, xE, dy + (n ? 24 : 30), n ? 15 : 18, 500, Ink.MID, 1);
        float clockW = Math.max(tw + amW, Math.max(k.width(date, n ? 24 : 32, 700), k.width(sub, n ? 15 : 18, 500)));
        float wxEnd = xE - clockW - gap;  // the weather keeps clear of the clock

        // the weather now, on the left
        if (wx != null) {
            try {
                JSONObject cur = wx.getJSONObject("current");
                int code = cur.getInt("weather_code");
                boolean day = cur.optInt("is_day", 1) == 1;
                float is = n ? 140 : 200;
                float iy = top + (r1 - is) / 2;
                k.icon(wxIcon(code, day), pad - (n ? 8 : 10), iy, is);
                float tx = pad + is - (n ? 8 : 10) + 4;
                float ty = top + (n ? 70 : 100);
                float tmax = Math.max(60, wxEnd - tx);
                k.text(deg(cur.getDouble("temperature_2m")), tx, ty, n ? 72 : 104, 300, Ink.INK, -1, false, -0.03f);
                k.text(k.fit(wxWords(code), n ? 18 : 24, 700, tmax), tx, ty + (n ? 26 : 36), n ? 18 : 24, 700, Ink.INK, -1);
                JSONObject d = wx.getJSONObject("daily");
                int di = d0(d);
                String hl = I18n.f("hl", deg(d.getJSONArray("temperature_2m_max").getDouble(di)), deg(d.getJSONArray("temperature_2m_min").getDouble(di)));
                String line2 = I18n.f("feels", deg(cur.getDouble("apparent_temperature"))) + " · " + hl;
                if (k.width(line2, n ? 14 : 17, 500) > tmax) line2 = hl;
                k.text(k.fit(line2, n ? 14 : 17, 500, tmax), tx, ty + (n ? 46 : 62), n ? 14 : 17, 500, Ink.MID, -1);
            } catch (Exception ignored) {
            }
        } else {
            k.para(prefs.hasCity() ? I18n.t("loading") : I18n.t("no_city"), pad, top + 40, Math.max(120, wxEnd - pad), n ? 20 : 26, 600, Ink.MID, 3, 1.2f, false);
        }

        float y2 = top + r1 + (n ? 16 : 22);
        if (portrait()) {
            todayPortrait(pad, y2, n, now);
            k.text(statusLine(), W() - pad, H() - (n ? 6 : 9), n ? 11 : 13, 500, Ink.MID, 1);
            return;
        }
        float r2 = n ? 186 : 232;
        tiles(pad, y2, colL, r2, n);
        calendar(xR, y2, colR, r2, n, now);

        float y3 = y2 + r2 + (n ? 16 : 22);
        if (n) {
            float rest = H() - y3 - 20;
            week(pad, y3, colL, 92, true);
            chart(pad, y3 + 102, colL, rest - 102, true);
            float tc = blackCard(xR, y3, colR, 0, true);
            yearCard(xR, y3 + tc + (tc > 0 ? 10 : 0), colR, rest - tc - (tc > 0 ? 10 : 0), true, now);
        } else {
            chart(pad, y3, colL, 196, false);
            yearCard(xR, y3, colR, 196, false, now);
            float y4 = y3 + 196 + 22, h4 = H() - y4 - 30;
            week(pad, y4, colL, h4, false);
            if (blackCard(xR, y4, colR, h4, false) == 0) holidayCard(xR, y4, colR, h4);
        }
        k.text(statusLine(), W() - pad, H() - (n ? 6 : 9), n ? 11 : 13, 500, Ink.MID, 1);
    }

    /** Below the clock row, upright: tiles, calendar and year, chart and team, then the week. */
    private void todayPortrait(float pad, float y, boolean n, ZonedDateTime now) {
        float g = n ? 16 : 22, full = W() - pad * 2;
        float th = n ? 170 : 210;
        tiles(pad, y, full, th, n);
        y += th + g;
        float ch = n ? 200 : 270, cw = n ? 320 : 430;
        calendar(pad, y, cw, ch, n, now);
        yearCard(pad + cw + g, y, full - cw - g, ch, n, now);
        y += ch + g;
        float rh = n ? 170 : 210, tw = n ? 260 : 380;
        if (hasCard()) {
            chart(pad, y, full - tw - g, rh, n);
            blackCard(pad + full - tw, y, tw, rh, n);
        } else {
            chart(pad, y, full, rh, n);
        }
        y += rh + g;
        week(pad, y, full, H() - y - (n ? 20 : 30), n);
    }

    private void tiles(float x, float y, float w, float h, boolean n) {
        float g = n ? 9 : 12, tw = (w - g * 2) / 3, th = (h - g) / 2;
        String[][] t = new String[6][];
        try {
            JSONObject cur = wx.getJSONObject("current"), d = wx.getJSONObject("daily");
            boolean f = wx.optBoolean("_f");
            NumberFormat nf = NumberFormat.getIntegerInstance(I18n.locale());
            t[0] = new String[]{"humidity", I18n.t("humidity"), cur.getInt("relative_humidity_2m") + "%", ""};
            t[1] = new String[]{"wind", I18n.t("wind"), String.valueOf(Math.round(cur.getDouble("wind_speed_10m"))), f ? "mph" : "km/h"};
            int di = d0(d);
            double uv = d.getJSONArray("uv_index_max").optDouble(di, 0);
            t[2] = new String[]{"uv", I18n.t("uv_index"), String.valueOf(Math.round(uv)), uvWord(uv)};
            t[3] = new String[]{"sunrise", I18n.t("sunrise"), hm(d.getJSONArray("sunrise").getLong(di) * 1000), ""};
            t[4] = new String[]{"sunset", I18n.t("sunset"), hm(d.getJSONArray("sunset").getLong(di) * 1000), ""};
            t[5] = new String[]{"pressure", I18n.t("pressure"), nf.format(Math.round(cur.getDouble("surface_pressure"))), n ? "" : "hPa"};
        } catch (Exception e) {
            for (int i = 0; i < 6; i++) t[i] = null;
        }
        for (int i = 0; i < 6; i++) {
            float tx = x + (i % 3) * (tw + g), ty = y + (i / 3) * (th + g);
            k.rect(tx, ty, tw, th, n ? 14 : 18, Ink.TILE);
            if (t[i] == null) continue;
            float is = n ? 26 : 34;
            k.icon(icons.get(t[i][0]), tx + (n ? 11 : 16), ty + (th - is) / 2, is);
            float lx = tx + (n ? 11 : 16) + is + (n ? 9 : 14);
            float vs = n ? 22 : 30;
            k.text(t[i][1], lx, ty + th / 2 - (n ? 6 : 9), n ? 12 : 15, 500, Ink.MID, -1);
            float vw = k.text(t[i][2], lx, ty + th / 2 + vs * 0.82f, vs, 700, Ink.INK, -1);
            if (!t[i][3].isEmpty())
                k.text(k.fit(t[i][3], n ? 13 : 17, 600, tx + tw - lx - vw - 12), lx + vw + 6, ty + th / 2 + vs * 0.82f, n ? 13 : 17, 600, Ink.INK, -1);
        }
    }

    private void calendar(float x, float y, float w, float h, boolean n, ZonedDateTime now) {
        k.frame(x, y, w, h, n ? 14 : 18, 2, Ink.INK);
        LocalDate today = now.toLocalDate();
        Locale loc = weekLocale();
        DayOfWeek first = WeekFields.of(loc).getFirstDayOfWeek();
        float px = n ? 12 : 16;
        String month = today.getMonth().getDisplayName(I18n.cjk() ? TextStyle.SHORT : TextStyle.FULL_STANDALONE, I18n.locale());
        month = Character.toUpperCase(month.charAt(0)) + month.substring(1);
        k.text(month, x + px, y + (n ? 25 : 34), n ? 17 : 22, 800, Ink.INK, -1);
        k.text(String.valueOf(today.getYear()), x + w - px, y + (n ? 25 : 34), n ? 14 : 17, 500, Ink.MID, 1);
        float cw = (w - px * 2) / 7;
        float hy = y + (n ? 42 : 56);
        for (int i = 0; i < 7; i++) {
            DayOfWeek d = first.plus(i);
            String l = d.getDisplayName(TextStyle.NARROW, I18n.locale());
            k.text(l, x + px + cw * i + cw / 2, hy, n ? 11 : 13, 700, Ink.MID, 0);
        }
        Set<LocalDate> hol = new HashSet<>();
        for (String[] hd : holidays()) hol.add(LocalDate.parse(hd[0]));
        LocalDate d1 = today.withDayOfMonth(1);
        int off = (d1.getDayOfWeek().getValue() - first.getValue() + 7) % 7;
        int days = today.lengthOfMonth();
        int rows = (off + days + 6) / 7;
        float gy = hy + (n ? 8 : 10), ch = (y + h - (n ? 8 : 10) - gy) / rows;
        float ds = n ? 14 : 17;
        for (int dnum = 1; dnum <= days; dnum++) {
            int cell = off + dnum - 1;
            float cx = x + px + cw * (cell % 7) + cw / 2, cy = gy + ch * (cell / 7) + ch / 2;
            LocalDate dd = today.withDayOfMonth(dnum);
            boolean we = dd.getDayOfWeek() == DayOfWeek.SATURDAY || dd.getDayOfWeek() == DayOfWeek.SUNDAY;
            if (dnum == today.getDayOfMonth()) {
                k.circle(cx, cy, Math.min(ch, cw) * 0.46f, Ink.INK);
                k.text(String.valueOf(dnum), cx, cy + ds * 0.36f, ds, 800, Color.WHITE, 0);
            } else {
                k.text(String.valueOf(dnum), cx, cy + ds * 0.36f, ds, 500, dnum < today.getDayOfMonth() ? Ink.SOFT : we || hol.contains(dd) ? Ink.MID : Ink.INK, 0);
                agenda.dayMarks(dd, cx, cy + ds * 0.36f + (n ? 4 : 5), cw, n ? 0.7f : 0.85f, dnum < today.getDayOfMonth());
            }
        }
    }

    /** The next 24 hours: temperature line with rain bars. */
    private void chart(float x, float y, float w, float h, boolean n) {
        k.frame(x, y, w, h, n ? 14 : 18, 2, Ink.INK);
        float px = n ? 12 : 18;
        k.text(I18n.t("next24"), x + px, y + (n ? 21 : 30), n ? 14 : 17, 800, Ink.INK, -1);
        k.text(k.fit(I18n.t("legend"), n ? 12 : 15, 500, w / 2), x + w - px, y + (n ? 21 : 30), n ? 12 : 15, 500, Ink.MID, 1);
        if (wx == null) return;
        try {
            JSONObject hr = wx.getJSONObject("hourly");
            JSONArray ts = hr.getJSONArray("time"), te = hr.getJSONArray("temperature_2m"), pr = hr.getJSONArray("precipitation_probability");
            long nowS = System.currentTimeMillis() / 1000;
            int s0 = 0;
            while (s0 < ts.length() - 1 && ts.getLong(s0) + 3600 <= nowS) s0++;
            int count = Math.min(24, ts.length() - s0);
            if (count < 2) return;
            double lo = 1e9, hi = -1e9;
            for (int i = 0; i < count; i++) {
                lo = Math.min(lo, te.getDouble(s0 + i));
                hi = Math.max(hi, te.getDouble(s0 + i));
            }
            if (hi - lo < 4) { double m = (hi + lo) / 2; hi = m + 2; lo = m - 2; }
            float labelsH = n ? 34 : 42;
            float cx = x + px, cw = w - px * 2, cy = y + (n ? 30 : 42), chh = y + h - labelsH - cy - 4;
            float step = cw / (count - 1);
            float sx = k.s;
            Path bars = k.path();
            for (int i = 0; i < count; i++) {
                float bh = (float) (pr.optDouble(s0 + i, 0) / 100.0 * chh * 0.62);
                float bx = cx + i * step - step * 0.32f;
                bars.addRect(bx * sx, (cy + chh - bh) * sx, (bx + step * 0.64f) * sx, (cy + chh) * sx, Path.Direction.CW);
            }
            k.fillPath(bars, Ink.BAR);
            Path ln = k.path(), area = k.path();
            for (int i = 0; i < count; i++) {
                float px2 = cx + i * step;
                float py = (float) (cy + 6 + (hi - te.getDouble(s0 + i)) / (hi - lo) * (chh * 0.78));
                if (i == 0) { ln.moveTo(px2 * sx, py * sx); area.moveTo(px2 * sx, py * sx); }
                else { ln.lineTo(px2 * sx, py * sx); area.lineTo(px2 * sx, py * sx); }
            }
            area.lineTo((cx + (count - 1) * step) * sx, (cy + chh) * sx);
            area.lineTo(cx * sx, (cy + chh) * sx);
            area.close();
            k.fillPath(area, 0xCCE6E6E6);
            k.strokePath(ln, n ? 2.5f : 3, Ink.INK);
            int marks = Math.max(4, Math.min(n ? 6 : 8, (int) (cw / (n ? 95 : 105))));
            float mw = cw / marks;
            for (int m = 0; m < marks; m++) {
                int i = Math.min(count - 1, 1 + m * (count - 1) / marks);
                float mx = cx + mw * m + mw / 2;
                String t = deg(te.getDouble(s0 + i)), p = pr.optInt(s0 + i) + "%";
                float tws = k.width(t, n ? 14 : 17, 700), pws = k.width(" " + p, n ? 12 : 14, 500);
                float sxp = mx - (tws + pws) / 2;
                float ly = y + h - labelsH + (n ? 14 : 17);
                k.text(t, sxp, ly, n ? 14 : 17, 700, Ink.INK, -1);
                k.text(" " + p, sxp + tws, ly, n ? 12 : 14, 500, Ink.MID, -1);
                k.text(hm(ts.getLong(s0 + i) * 1000), mx, ly + (n ? 16 : 19), n ? 12 : 14, 500, Ink.INK, 0);
            }
        } catch (Exception ignored) {
        }
    }

    private void yearCard(float x, float y, float w, float h, boolean n, ZonedDateTime now) {
        k.rect(x, y, w, h, n ? 14 : 18, Ink.TILE);
        LocalDate today = now.toLocalDate();
        int doy = today.getDayOfYear(), len = today.lengthOfYear();
        float px = n ? 14 : 18;
        float by = y + (n ? 40 : 56);
        float a = k.text(String.valueOf(doy), x + px, by, n ? 32 : 46, 800, Ink.INK, -1);
        float b = k.text(" " + I18n.t("days_gone"), x + px + a, by, n ? 12 : 15, 500, Ink.MID, -1);
        float c2 = k.text(String.valueOf(len - doy), x + px + a + b + (n ? 12 : 22), by, n ? 32 : 46, 300, Ink.INK, -1);
        k.text(" " + I18n.t("to_go"), x + px + a + b + (n ? 12 : 22) + c2, by, n ? 12 : 15, 500, Ink.MID, -1);
        if (!n) {
            // one dot per day, a column per week
            Locale loc = weekLocale();
            DayOfWeek first = WeekFields.of(loc).getFirstDayOfWeek();
            LocalDate jan1 = today.withDayOfYear(1);
            int off = (jan1.getDayOfWeek().getValue() - first.getValue() + 7) % 7;
            float cols = (off + len + 6) / 7, gapd = 1.5f;
            float cell = Math.min(7, (w - px * 2 - (cols - 1) * gapd) / cols);
            float gx = x + px, gy = by + 20;
            for (int dday = 1; dday <= len; dday++) {
                int i = off + dday - 1;
                float dx = gx + (i / 7) * (cell + gapd), dyy = gy + (i % 7) * (cell + gapd);
                if (dday <= doy) k.rect(dx, dyy, cell, cell, 1.5f, Ink.INK);
                else k.frame(dx, dyy, cell, cell, 1.5f, 1, 0xFF9A9A9A);
            }
            List<String[]> hol = holidays();
            if (!hol.isEmpty()) {
                String[] hd = hol.get(0);
                LocalDate d = LocalDate.parse(hd[0]);
                String txt = d.equals(today) ? I18n.f("holiday_today", hd[1]) : I18n.t("next_holiday") + ": " + hd[1] + ", " + dateShort(d.atStartOfDay(zone()).toInstant().toEpochMilli());
                k.text(k.fit(txt, 14, 600, w - px * 2), x + px, y + h - 14, 14, 600, Ink.INK, -1);
            }
        } else {
            float gx = x + px, gw = w - px * 2, g = 3, mw = (gw - g * 11) / 12, my = by + 14;
            String[] letters = new String[12];
            for (int m = 0; m < 12; m++) {
                String nm = java.time.Month.of(m + 1).getDisplayName(TextStyle.NARROW_STANDALONE, I18n.locale());
                letters[m] = nm;
                float mx = gx + m * (mw + g);
                k.frame(mx, my, mw, 18, 3, 1.5f, Ink.INK);
                int cm = today.getMonthValue();
                if (m + 1 < cm) k.rect(mx, my, mw, 18, 3, Ink.INK);
                else if (m + 1 == cm) k.rect(mx, my, mw * today.getDayOfMonth() / today.lengthOfMonth(), 18, 3, Ink.INK);
                k.text(nm, mx + mw / 2, my + 31, 10, 600, Ink.INK, 0);
            }
            List<String[]> hol = holidays();
            if (!hol.isEmpty()) {
                String[] hd = hol.get(0);
                LocalDate d = LocalDate.parse(hd[0]);
                String txt = d.equals(today) ? I18n.f("holiday_today", hd[1]) : I18n.t("next_holiday") + ": " + hd[1] + ", " + dateShort(d.atStartOfDay(zone()).toInstant().toEpochMilli());
                k.para(txt, x + px, y + h - 38, w - px * 2, 12, 600, Ink.INK, 2, 1.15f, false);
            }
        }
    }

    private void week(float x, float y, float w, float h, boolean n) {
        float g = n ? 6 : 8, cw = (w - g * 6) / 7;
        if (wx == null) return;
        try {
            JSONObject d = wx.getJSONObject("daily");
            JSONArray t = d.getJSONArray("time"), c = d.getJSONArray("weather_code"), hi = d.getJSONArray("temperature_2m_max"), lo = d.getJSONArray("temperature_2m_min"), p = d.getJSONArray("precipitation_probability_max");
            ZoneId cz = ZoneId.of(wx.optString("timezone", "UTC"));
            int d0 = d0(d);
            for (int i = 0; i < Math.min(7, t.length() - d0); i++) {
                int j = d0 + i;
                float cx = x + i * (cw + g);
                k.rect(cx, y, cw, h, n ? 12 : 14, Ink.TILE);
                String day = i == 0 ? I18n.t("today") : Instant.ofEpochSecond(t.getLong(j)).atZone(cz).format(DateTimeFormatter.ofPattern("EEE", I18n.locale()));
                float is = Math.max(n ? 38 : 50, Math.min(n ? 60 : 80, h * 0.28f));
                float block = (n ? 15 : 18) + is + (n ? 18 : 22) + (n ? 0 : 18);
                float ty = y + (h - block) / 2 + (n ? 12 : 15);
                k.text(k.fit(day, n ? 13 : 15, 700, cw - 6), cx + cw / 2, ty, n ? 13 : 15, 700, Ink.INK, 0);
                k.icon(wxIcon(c.getInt(j), true), cx + (cw - is) / 2, ty + 4, is);
                String hl = deg(hi.getDouble(j)), lw = " " + deg(lo.getDouble(j));
                float ww = k.width(hl, n ? 14 : 16, 700) + k.width(lw, n ? 14 : 16, 500);
                float ly = ty + 4 + is + (n ? 16 : 19);
                float a = k.text(hl, cx + (cw - ww) / 2, ly, n ? 14 : 16, 700, Ink.INK, -1);
                k.text(lw, cx + (cw - ww) / 2 + a, ly, n ? 14 : 16, 500, Ink.MID, -1);
                if (!n) k.text(I18n.f("rain_pct", p.optInt(j)), cx + cw / 2, ly + 19, 13, 500, Ink.MID, 0);
            }
        } catch (Exception ignored) {
        }
    }

    /** The black card: the team's next match, or the quote of the day. Returns its height, 0 when there's nothing to show. */
    private float blackCard(float x, float y, float w, float h, boolean n) {
        if (prefs.card().equals("quote")) return quoteCard(x, y, w, h == 0 ? 150 : h, n);
        if (prefs.card().equals("upnext")) return agenda.any() ? agenda.upNextCard(x, y, w, h == 0 ? (n ? 130 : 170) : h, n) : 0;
        return teamCard(x, y, w, h, n);
    }

    private boolean hasCard() {
        if (prefs.card().equals("quote")) return quote != null && !quote.optString("q").isEmpty();
        if (prefs.card().equals("upnext")) return agenda.any();
        return !prefs.teamId().isEmpty() && team != null && (team.optJSONObject("next") != null || team.optJSONObject("last") != null);
    }

    private float quoteCard(float x, float y, float w, float h, boolean n) {
        if (quote == null || quote.optString("q").isEmpty()) return 0;
        k.rect(x, y, w, h, n ? 14 : 18, Ink.INK);
        float px = n ? 14 : 20, tw = w - px * 2;
        float yy = y + (n ? 22 : 30);
        k.text(k.fit(I18n.t("quote").toUpperCase(I18n.locale()), n ? 11 : 13, 700, tw), x + px, yy, n ? 11 : 13, 700, Color.WHITE, -1, false, 0.12f);
        String a = quote.optString("a");
        float as = n ? 12 : 15;
        float base = y + h - (n ? 14 : 18);
        float top = yy + (n ? 10 : 14);
        float avail = (a.isEmpty() ? base : base - as - (n ? 8 : 12)) - top;
        String q = "\u201C" + quote.optString("q") + "\u201D";
        // the largest size the whole quote fits at
        float size = n ? 22 : 30, min = n ? 12 : 14;
        while (size > min && k.paraHeight(q, tw, size, 500, 99, 1.15f, true) > avail) size -= 1;
        k.para(q, x + px, top, tw, size, 500, Color.WHITE, Math.max(1, (int) (avail / (size * 1.15f))), 1.15f, true);
        if (!a.isEmpty()) k.text(k.fit("\u2014 " + a, as, 600, tw), x + px, base, as, 600, 0xFFDDDDDD, -1);
        return h;
    }

    /** Draws the team card; returns its height, or 0 when no team is chosen. h = 0 means "as tall as it needs". */
    private float teamCard(float x, float y, float w, float h, boolean n) {
        if (prefs.teamId().isEmpty() || team == null) return 0;
        JSONObject nx = team.optJSONObject("next"), ls = team.optJSONObject("last");
        if (nx == null && ls == null) return 0;
        float px = n ? 14 : 20;
        if (h == 0) h = n ? 112 : 160;
        k.rect(x, y, w, h, n ? 14 : 18, Ink.INK);
        float logoS = w < 330 ? 0 : Math.min(n ? 60 : 84, h - (n ? 36 : 40));
        if (logo != null && logoS > 0) k.picture(logo, x + w - px - logoS, y + (h - logoS) / 2, logoS, logoS);
        float tw = w - px * 2 - (logo != null && logoS > 0 ? logoS + 10 : 0);
        float yy = y + (n ? 22 : 30);
        String name = prefs.teamShort().isEmpty() ? prefs.teamName() : prefs.teamShort();
        k.text(k.fit((nx == null ? name : name + " · " + I18n.t("next_match")).toUpperCase(I18n.locale()), n ? 11 : 13, 700, tw), x + px, yy, n ? 11 : 13, 700, Color.WHITE, -1, false, 0.12f);
        if (nx != null) {
            yy += n ? 26 : 36;
            String opp = nx.optString("opp");
            k.text(k.fit(opp, n ? 22 : 30, 800, tw), x + px, yy, n ? 22 : 30, 800, Color.WHITE, -1);
            yy += n ? 20 : 26;
            String when = (nx.optBoolean("home") ? I18n.t("home") : I18n.t("away")) + " · " + dateShort(nx.optLong("t")) + " · " + hm(nx.optLong("t"));
            if (nx.optBoolean("live")) when = I18n.t("live") + " · " + when;
            k.text(k.fit(when, n ? 14 : 17, 500, tw), x + px, yy, n ? 14 : 17, 500, Color.WHITE, -1);
        }
        if (ls != null) {
            yy += n ? 18 : 26;
            int us = parse(ls.optString("us")), them = parse(ls.optString("them"));
            String res = us > them ? I18n.t("won") : us < them ? I18n.t("lost") : I18n.t("drew");
            String l = I18n.t("last") + ": " + res + " " + ls.optString("us") + "–" + ls.optString("them") + " " + I18n.t("vs") + " " + ls.optString("opp");
            k.text(k.fit(l, n ? 12 : 15, 500, tw), x + px, yy, n ? 12 : 15, 500, 0xFFDDDDDD, -1);
        }
        return h;
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void holidayCard(float x, float y, float w, float h) {
        k.rect(x, y, w, h, 18, Ink.TILE);
        List<String[]> hol = holidays();
        k.text(I18n.t("next_holiday").toUpperCase(I18n.locale()), x + 20, y + 32, 13, 700, Ink.INK, -1, false, 0.12f);
        if (hol.isEmpty()) return;
        LocalDate d = LocalDate.parse(hol.get(0)[0]);
        k.para(hol.get(0)[1], x + 20, y + 44, w - 40, 26, 800, Ink.INK, 2, 1.1f, false);
        k.text(dateShort(d.atStartOfDay(zone()).toInstant().toEpochMilli()), x + 20, y + h - 22, 17, 500, Ink.INK, -1);
    }

    // ---- Briefing
    private void drawBriefing() {
        boolean n = nomad();
        ZonedDateTime now = now();
        float pad = n ? 22 : 34, top = n ? 16 : 24;
        // top strip
        float sy = top + (n ? 34 : 42);
        String time = now.format(DateTimeFormatter.ofPattern(prefs.h24() ? "HH:mm" : "h:mm a", I18n.locale()));
        float a = k.text(time, pad, sy, n ? 36 : 48, 600, Ink.INK, -1, false, -0.02f);
        k.text(dateLong(now), pad + a + (n ? 14 : 18), sy - 2, n ? 17 : 22, 600, Ink.INK, -1);
        if (wx != null) {
            try {
                JSONObject cur = wx.getJSONObject("current");
                int code = cur.getInt("weather_code");
                String words = wxWords(code) + (prefs.hasCity() ? " · " + prefs.cityName() : "");
                float ww = k.width(words, n ? 14 : 18, 500);
                float tx = W() - pad - ww;
                k.text(words, tx, sy - 4, n ? 14 : 18, 500, Ink.MID, -1);
                String t = deg(cur.getDouble("temperature_2m"));
                float tw = k.width(t, n ? 24 : 30, 300);
                k.text(t, tx - 10 - tw, sy - 2, n ? 24 : 30, 300, Ink.INK, -1);
                float is = n ? 40 : 52;
                k.icon(wxIcon(code, cur.optInt("is_day", 1) == 1), tx - 14 - tw - is, sy - is * 0.78f, is);
            } catch (Exception ignored) {
            }
        }
        float ry = sy + (n ? 12 : 16);
        k.hline(pad, W() - pad, ry, 3, Ink.INK);

        float mkW = n ? 270 : 370, gap = n ? 22 : 30;
        float y0 = ry + (n ? 14 : 20), bottom = H() - (n ? 14 : 22);
        if (portrait()) {
            // headlines on top, markets in two columns underneath
            int count = 0;
            for (String id : prefs.list("markets")) if (mk != null && mk.has(id)) count++;
            int rows = Math.max(1, (Math.min(10, count) + 1) / 2);
            float mh = (n ? 24 : 30) + rows * (n ? 62 : 80) + (rows - 1) * (n ? 6 : 9) + (n ? 16 : 20);
            newsColumn(pad, y0, W() - pad * 2, bottom - y0 - mh - gap, n);
            k.hline(pad, W() - pad, bottom - mh - gap / 2, 1.5f, Ink.INK);
            marketsColumn(pad, bottom - mh, W() - pad * 2, mh, n, 2);
            return;
        }
        float lw = W() - pad * 2 - mkW - gap;
        newsColumn(pad, y0, lw, bottom - y0, n);
        marketsColumn(pad + lw + gap, y0, mkW, bottom - y0, n, 1);
    }

    /** Where the headlines were last drawn (x, y, width, height in units), each with its article's address. */
    private final List<float[]> linkBox = new ArrayList<>();
    private final List<String> linkUrl = new ArrayList<>();

    private void link(JSONObject it, float x, float y, float w, float h) {
        String url = it.optString("url");
        if (url.isEmpty()) return;
        linkBox.add(new float[]{x, y, w, h});
        linkUrl.add(url);
    }

    /** The address of the article whose headline is at x, y in units, or null. */
    String articleAt(float x, float y) {
        if (page != BRIEFING || !prefs.links()) return null;
        for (int i = 0; i < linkBox.size(); i++) {
            float[] b = linkBox.get(i);
            if (x >= b[0] && x <= b[0] + b[2] && y >= b[1] && y <= b[1] + b[3]) return linkUrl.get(i);
        }
        return null;
    }

    private void newsColumn(float x, float y, float w, float h, boolean n) {
        linkBox.clear();
        linkUrl.clear();
        JSONArray items = news == null ? null : news.optJSONArray("items");
        if (items == null || items.length() == 0) {
            k.text(k.fit(prefs.list("sources").isEmpty() ? I18n.t("no_sources") : I18n.t("loading"), 20, 500, w), x, y + 30, 20, 500, Ink.MID, -1);
            return;
        }
        float yy = y, end = y + h;
        int i = 0;
        try {
            JSONObject lead = items.getJSONObject(i++);
            yy += kicker(lead, x, yy, w, n);
            yy += k.para(lead.getString("title"), x, yy + 4, w, n ? 36 : 50, 600, Ink.INK, 3, 1.02f, true) + 4;
            String desc = lead.optString("desc");
            if (!desc.isEmpty() && !desc.equals(lead.getString("title")))
                yy += k.para(desc, x, yy + (n ? 6 : 10), w, n ? 16 : 20, 400, 0xFF222222, n ? 2 : 3, 1.3f, false) + (n ? 6 : 10);
            link(lead, x, y, w, yy - y);
            yy += n ? 14 : 18;
            k.hline(x, x + w, yy, 1.5f, Ink.INK);
            yy += n ? 12 : 16;
            // four secondary stories in two columns
            float cg = n ? 18 : 26, cw = (w - cg) / 2, hs = n ? 20 : 25;
            for (int row = 0; row < 2 && i + 1 < items.length(); row++) {
                float rowH = 0;
                for (int col = 0; col < 2; col++) {
                    JSONObject it = items.getJSONObject(i++);
                    float cx = x + col * (cw + cg);
                    float kh = kicker(it, cx, yy, cw, n);
                    float ph = k.para(it.getString("title"), cx, yy + kh + 2, cw, hs, 600, Ink.INK, 3, 1.08f, true);
                    link(it, cx, yy, cw, kh + 2 + ph);
                    rowH = Math.max(rowH, kh + 2 + ph);
                }
                yy += rowH + (n ? 12 : 16);
            }
            // then one line each until the column is full
            float ls = n ? 15 : 17;
            while (i < items.length()) {
                JSONObject it = items.getJSONObject(i++);
                float lineH = ls * 1.3f + (n ? 10 : 14);
                if (yy + lineH > end) break;
                k.hline(x, x + w, yy, 1, Ink.RULE);
                String tag = it.optString("src").toUpperCase(I18n.locale());
                float tw = k.text(tag, x, yy + (n ? 6 : 8) + ls, n ? 11 : 12, 800, 0xFF333333, -1, false, 0.1f);
                k.text(k.fit(it.getString("title"), ls, 500, w - tw - 10), x + tw + 10, yy + (n ? 6 : 8) + ls, ls, 500, Ink.INK, -1);
                link(it, x, yy, w, lineH);
                yy += lineH;
            }
        } catch (Exception ignored) {
        }
    }

    private float kicker(JSONObject it, float x, float y, float w, boolean n) {
        String s = it.optString("src");
        long t = it.optLong("t");
        if (t > 0) s += " · " + hm(t);
        float size = n ? 11 : 13;
        k.text(k.fit(s.toUpperCase(I18n.locale()), size, 800, w), x, y + size, size, 800, 0xFF333333, -1, false, 0.12f);
        return size + 4;
    }

    private void marketsColumn(float x, float y, float w, float h, boolean n, int cols) {
        k.text(I18n.t("markets"), x, y + (n ? 14 : 17), n ? 14 : 17, 800, Ink.INK, -1);
        k.text(I18n.t("past_month"), x + w, y + (n ? 14 : 17), n ? 12 : 14, 500, Ink.MID, 1);
        List<String> ids = new ArrayList<>();
        for (String id : prefs.list("markets")) if (mk != null && mk.has(id) && ids.size() < 10) ids.add(id);
        float y0 = y + (n ? 24 : 30), foot = n ? 16 : 20;
        float avail = h - (y0 - y) - foot;
        if (ids.isEmpty()) {
            k.text(I18n.t("loading"), x, y0 + 30, 16, 500, Ink.MID, -1);
        } else {
            float g = n ? 6 : 9, cg = n ? 10 : 14;
            int rows = (ids.size() + cols - 1) / cols;
            int fit = Math.max(1, (int) ((avail + g) / ((n ? 52 : 64) + g)));
            if (rows > fit) {
                rows = fit;
                ids = ids.subList(0, Math.min(ids.size(), fit * cols));
            }
            float th = Math.min(n ? 74 : 92, (avail - g * (rows - 1)) / rows);
            float tw = (w - cg * (cols - 1)) / cols;
            for (int i = 0; i < ids.size(); i++) tile(ids.get(i), x + (i % cols) * (tw + cg), y0 + (i / cols) * (th + g), tw, th, n);
        }
        k.text(k.fit(statusLine(), n ? 11 : 13, 500, w), x + w, y + h, n ? 11 : 13, 500, Ink.MID, 1);
    }

    private void tile(String id, float x, float y, float w, float h, boolean n) {
        try {
            String[] m = Catalog.market(id);
            JSONObject o = mk.getJSONObject(id);
            double price = o.getDouble("price"), prev = o.getDouble("prev");
            boolean bp = m[4].equals("bp");
            double ch = bp ? (price - prev) * 100 : (price / prev - 1) * 100;
            k.rect(x, y, w, h, n ? 12 : 16, Ink.TILE);
            float px = n ? 10 : 14, spW = n ? 92 : 128, spH = Math.min(n ? 34 : 44, h - 16);
            float name = n ? 12 : 15, val = Math.min(n ? 20 : 26, h * 0.34f);
            float ty = y + (h - (name + val + 6)) / 2 + name;
            k.text(k.fit(I18n.market(m[3]), name, 600, w - spW - px * 3), x + px, ty, name, 600, Ink.INK, -1);
            String v = bp ? String.format(I18n.locale(), "%.2f%%", price) : num(price);
            float vw = k.text(v, x + px, ty + val + 4, val, 700, Ink.INK, -1);
            String c = (ch < 0 ? "▼ " : "▲ ") + (bp ? Math.round(Math.abs(ch)) + "bp" : String.format(I18n.locale(), "%.2f%%", Math.abs(ch)));
            float cs = n ? 11 : 14;
            float cw = k.width(c, cs, 700) + 16;
            float cx = x + px + vw + 6, cy = ty + val + 4 - cs * 0.78f - 3;
            if (cx + cw < x + w - spW - px) {
                if (ch < 0) {
                    k.rect(cx, cy, cw, cs + 6, (cs + 6) / 2, Ink.INK);
                    k.text(c, cx + 8, cy + cs + 1, cs, 700, Color.WHITE, -1);
                } else {
                    k.frame(cx, cy, cw, cs + 6, (cs + 6) / 2, 1.5f, Ink.INK);
                    k.text(c, cx + 8, cy + cs + 1, cs, 700, Ink.INK, -1);
                }
            }
            JSONArray pts = o.getJSONArray("pts");
            if (pts.length() >= 2) {
                double lo = 1e18, hi = -1e18;
                for (int i = 0; i < pts.length(); i++) { lo = Math.min(lo, pts.getDouble(i)); hi = Math.max(hi, pts.getDouble(i)); }
                float sx0 = x + w - px - spW, sy0 = y + (h - spH) / 2, s = k.s;
                Path p = k.path(), a = k.path();
                float lx = 0, lyy = 0;
                for (int i = 0; i < pts.length(); i++) {
                    float xx = sx0 + i * spW / (pts.length() - 1);
                    float yy = (float) (sy0 + 3 + (hi - pts.getDouble(i)) / (hi - lo == 0 ? 1 : hi - lo) * (spH - 6));
                    if (i == 0) { p.moveTo(xx * s, yy * s); a.moveTo(xx * s, yy * s); } else { p.lineTo(xx * s, yy * s); a.lineTo(xx * s, yy * s); }
                    lx = xx;
                    lyy = yy;
                }
                a.lineTo((sx0 + spW) * s, (sy0 + spH) * s);
                a.lineTo(sx0 * s, (sy0 + spH) * s);
                a.close();
                k.fillPath(a, 0xFFD0D0D0);
                k.strokePath(p, n ? 1.8f : 2.2f, Ink.INK);
                k.circle(lx, lyy, n ? 2.8f : 3.5f, Ink.INK);
            }
        } catch (Exception ignored) {
        }
    }

    static String num(double v) {
        NumberFormat f = NumberFormat.getInstance(I18n.locale());
        double a = Math.abs(v);
        f.setMaximumFractionDigits(a >= 10000 ? 0 : a >= 1000 ? 1 : a >= 10 ? 2 : 4);
        f.setMinimumFractionDigits(a >= 10000 ? 0 : a >= 1000 ? 1 : 2);
        return f.format(v);
    }

    // ---- Pictures
    private void drawPictures() {
        if (photo != null) {
            k.picture(photo, 0, 0, W(), H());
        } else {
            k.text(k.fit(photoNote == null ? I18n.t("no_photos") : photoNote, nomad() ? 20 : 26, 600, W() * 0.8f), W() / 2, H() * 0.46f, nomad() ? 20 : 26, 600, Ink.MID, 0);
        }
        if (prefs.clockTag()) {
            boolean n = nomad();
            String t = now().format(DateTimeFormatter.ofPattern(prefs.h24() ? "HH:mm" : "h:mm a", I18n.locale()));
            float ts = n ? 26 : 34;
            float tw = k.width(t, ts, 600);
            String temp = null;
            Bitmap ic = null;
            try {
                JSONObject cur = wx.getJSONObject("current");
                temp = deg(cur.getDouble("temperature_2m"));
                ic = wxIcon(cur.getInt("weather_code"), cur.optInt("is_day", 1) == 1);
            } catch (Exception ignored) {
            }
            float is = n ? 32 : 40, gs = n ? 18 : 22;
            float w = (n ? 28 : 36) + tw + (temp != null ? 10 + is + 6 + k.width(temp, gs, 500) : 0);
            float h = n ? 46 : 58, x = n ? 20 : 28, y = H() - h - (n ? 20 : 28);
            k.rect(x, y, w, h, n ? 12 : 16, Color.WHITE);
            float tx = x + (n ? 14 : 18);
            k.text(t, tx, y + h / 2 + ts * 0.36f, ts, 600, Ink.INK, -1);
            if (temp != null) {
                k.icon(ic, tx + tw + 10, y + (h - is) / 2, is);
                k.text(temp, tx + tw + 10 + is + 6, y + h / 2 + gs * 0.36f, gs, 500, Ink.INK, -1);
            }
        }
    }

    // ---- menu
    static final String[] MENU = {"settings", "refresh", "close"};

    private void drawMenu() {
        boolean n = nomad();
        float h = n ? 64 : 80, y = H() - h;
        k.rect(0, y, W(), h, 0, Color.WHITE);
        k.hline(0, W(), y, 3, Ink.INK);
        float bx = W() - (n ? 20 : 30);
        for (int i = MENU.length - 1; i >= 0; i--) {
            String l = I18n.t(MENU[i]);
            float bw = k.width(l, n ? 17 : 21, 700) + (n ? 36 : 48);
            bx -= bw;
            menuBox[i] = new float[]{bx, y + (n ? 12 : 15), bw, h - (n ? 24 : 30)};
            if (i == 0) k.rect(bx, menuBox[i][1], bw, menuBox[i][3], 12, Ink.INK);
            else k.frame(bx, menuBox[i][1], bw, menuBox[i][3], 12, 2, Ink.INK);
            k.text(l, bx + bw / 2, y + h / 2 + (n ? 6 : 8), n ? 17 : 21, 700, i == 0 ? Color.WHITE : Ink.INK, 0);
            bx -= n ? 10 : 14;
        }
        float x = n ? 20 : 30;
        for (int pg : pages()) {
            String name = I18n.t(pg == TODAY ? "today" : pg == AGENDA ? "agenda" : pg == BRIEFING ? "briefing" : "pictures");
            boolean on = pg == page;
            float w = k.width(name, n ? 15 : 18, on ? 800 : 500);
            k.text(name, x, y + h / 2 + (n ? 5 : 7), n ? 15 : 18, on ? 800 : 500, on ? Ink.INK : Ink.MID, -1);
            if (on) k.hline(x, x + w, y + h / 2 + (n ? 10 : 13), 2.5f, Ink.INK);
            x += w + (n ? 20 : 28);
        }
        // the hint only if it fits whole; a cut-off "Swipe left…" says nothing
        if (k.width(I18n.t("swipe_hint"), n ? 12 : 14, 500) <= bx - x - 10)
            k.text(I18n.t("swipe_hint"), x + 6, y + h / 2 + (n ? 4 : 5), n ? 12 : 14, 500, Ink.MID, -1);
    }

    final float[][] menuBox = new float[3][];

    /** Which menu button (index into MENU) is at x, y in units, or -1. */
    int menuHit(float x, float y) {
        for (int i = 0; i < menuBox.length; i++) {
            float[] b = menuBox[i];
            if (b != null && x >= b[0] - 6 && x <= b[0] + b[2] + 6 && y >= b[1] - 10 && y <= b[1] + b[3] + 10) return i;
        }
        return -1;
    }

    boolean inMenuBar(float y) {
        return y > H() - (nomad() ? 64 : 80);
    }
}
