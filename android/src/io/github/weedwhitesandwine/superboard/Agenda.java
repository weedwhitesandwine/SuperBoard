package io.github.weedwhitesandwine.superboard;

import android.graphics.Color;

import org.json.JSONObject;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The Agenda page (what's next, today hour by hour, the coming days, four weeks) and the calendar bits of Today. */
final class Agenda {
    private final BoardView b;
    private final Ink k;
    private final Prefs prefs;
    List<Calendars.Ev> evs = new ArrayList<>();
    List<Calendars.Cal> cals = new ArrayList<>();

    Agenda(BoardView b, Ink k, Prefs p) {
        this.b = b;
        this.k = k;
        prefs = p;
    }

    void reload(Fetch f) {
        holSet = null;
        cals = Calendars.list(prefs);
        evs = Calendars.read(f, prefs);
        // in time order across all calendars (all-day first on a day); everything below counts on it
        ZoneId z = b.zone();
        evs.sort((x, y) -> {
            int c = Long.compare(startMs(x, z), startMs(y, z));
            if (c != 0) return c;
            if (x.allDay != y.allDay) return x.allDay ? -1 : 1;
            return Long.compare(x.end, y.end);
        });
    }

    boolean any() {
        return !cals.isEmpty();
    }

    // ---------------------------------------------------------------- what's next
    static final class Next {
        String cap;
        Calendars.Ev ev;
        List<Calendars.Ev> then = new ArrayList<>();
    }

    /**
     * What the black card shows. Everything that has a claim on it takes turns, one a minute: every event
     * happening now, the next timed event today (several if they start together) and every all-day event today.
     * In the 15 minutes before the next event starts, it holds the card alone. With nothing left today, the next
     * busy day's all-day events and its first timed event take turns.
     */
    Next next() {
        ZoneId z = b.zone();
        long now = System.currentTimeMillis();
        LocalDate today = LocalDate.now(z);
        Next n = new Next();
        List<Calendars.Ev> timedToday = new ArrayList<>(), nowL = new ArrayList<>(), allToday = new ArrayList<>();
        for (Calendars.Ev e : evs) {
            if (e.allDay) {
                if (e.on(today, z)) allToday.add(e);
                continue;
            }
            if (e.startDay(z).equals(today)) timedToday.add(e);
            if (e.start <= now && e.end > now) nowL.add(e);
        }
        long first = Long.MAX_VALUE;
        for (Calendars.Ev e : timedToday) if (e.start > now) first = Math.min(first, e.start);
        List<Calendars.Ev> cands = new ArrayList<>();
        List<String> caps = new ArrayList<>();
        boolean hold = first != Long.MAX_VALUE && first - now <= 15 * 60_000L;
        if (!hold) for (Calendars.Ev e : nowL) { cands.add(e); caps.add(I18n.f("now_until", b.hm(e.end))); }
        for (Calendars.Ev e : timedToday) if (e.start == first) { cands.add(e); caps.add(I18n.f("next_in", inTime(e.start - now))); }
        if (!hold) for (Calendars.Ev e : allToday) { cands.add(e); caps.add(I18n.t("today_allday")); }
        if (cands.isEmpty()) {
            // nothing left today: the next day that has anything, its all-day events and its first timed one
            LocalDate day = null;
            for (Calendars.Ev e : evs) {
                LocalDate d = e.startDay(z);
                if (d.isAfter(today) && (day == null || d.isBefore(day))) day = d;
            }
            long firstThen = Long.MAX_VALUE;
            for (Calendars.Ev e : evs) if (!e.allDay && e.startDay(z).equals(day)) firstThen = Math.min(firstThen, e.start);
            for (Calendars.Ev e : evs) {
                if (day == null || !e.startDay(z).equals(day)) continue;
                if (e.allDay) {
                    cands.add(e);
                    caps.add(I18n.f("next_on", dayWord(day, today)));
                } else if (e.start == firstThen) {
                    cands.add(e);
                    caps.add(I18n.f("next_on", dayWord(day, today) + " " + b.hm(e.start)));
                }
            }
        }
        if (cands.isEmpty()) return n;
        int i = (int) ((now / 60_000) % cands.size());
        n.ev = cands.get(i);
        n.cap = caps.get(i) + (cands.size() > 1 ? " · " + (i + 1) + "/" + cands.size() : "");
        if (!n.ev.allDay)
            for (Calendars.Ev e : timedToday) if (e.start > n.ev.start && e.start > now && n.then.size() < 2) n.then.add(e);
        return n;
    }

    /** The line under the card's title: when and where, but not "All day" when the heading already says it. */
    private String detail(Next nx) {
        boolean said = nx.ev.allDay && !nx.ev.multiDay() && nx.cap.startsWith(I18n.t("today_allday"));
        String sp = said ? "" : span(nx.ev), w = nx.ev.where;
        String out = sp.isEmpty() ? w : w.isEmpty() ? sp : sp + " · " + w;
        if (out.isEmpty())   // say which calendar it's from rather than leave the line blank
            for (Calendars.Cal c : cals) if (c.id.equals(nx.ev.cal)) out = c.name;
        return out;
    }

    private static long startMs(Calendars.Ev e, ZoneId z) {
        return e.allDay ? e.day.atStartOfDay(z).toInstant().toEpochMilli() : e.start;
    }

    static String inTime(long ms) {
        long m = (ms + 59_999) / 60_000;
        if (m < 60) return I18n.f("in_min", m);
        return m % 60 == 0 ? I18n.f("in_h", m / 60) : I18n.f("in_hm", m / 60, m % 60);
    }

    String dayWord(LocalDate d, LocalDate today) {
        if (d.equals(today.plusDays(1))) return I18n.t("tomorrow");
        return b.dateShort(d.atStartOfDay(b.zone()).toInstant().toEpochMilli());
    }

    String span(Calendars.Ev e) {
        if (e.allDay) return e.multiDay() ? I18n.f("until_d", b.dateShort(e.dayEnd.minusDays(1).atStartOfDay(b.zone()).toInstant().toEpochMilli())) : I18n.t("all_day");
        return e.end > e.start ? b.hm(e.start) + "–" + b.hm(e.end) : b.hm(e.start);
    }

    // ---------------------------------------------------------------- the page
    void draw() {
        boolean n = b.nomad();
        float f = n ? 0.78f : 1f, W = b.W(), H = b.H(), pad = 34 * f;
        ZonedDateTime now = b.now();
        if (b.portrait()) {
            header(now, f, true);
            float top = 404 * f, bot = H - 28 * f, gap = 20 * f, L = (W - 2 * pad - gap) / 2, rx = pad + L + gap, rw = W - pad - rx, hh = (bot - top - gap * 0.8f) / 2;
            nextCard(pad, 230 * f, W - 2 * pad, 156 * f, f, true);
            timeline(pad, top, L, bot - top, f);
            coming(rx, top, rw, hh, f);
            weeks(rx, top + hh + gap * 0.8f, rw, hh, f);
        } else {
            header(now, f, false);
            float top = 160 * f, bot = H - 28 * f, gap = 22 * f, L = (W - 2 * pad - gap) * 0.457f, rx = pad + L + gap, rw = W - pad - rx;
            float hh = (bot - top - gap * 0.8f) / 2, nh = 188 * f;
            nextCard(pad, top, L, nh, f, false);
            timeline(pad, top + nh + gap * 0.8f, L, bot - top - nh - gap * 0.8f, f);
            coming(rx, top, rw, hh, f);
            weeks(rx, top + hh + gap * 0.8f, rw, hh, f);
        }
        k.text(b.statusLine(), W - pad, H - (n ? 6 : 9), n ? 11 : 13, 500, Ink.MID, 1);
    }

    private void header(ZonedDateTime now, float f, boolean port) {
        float W = b.W(), pad = 34 * f;
        String time = now.format(DateTimeFormatter.ofPattern(prefs.h24() ? "HH:mm" : "h:mm", I18n.locale()));
        String am = prefs.h24() ? "" : now.format(DateTimeFormatter.ofPattern("a", I18n.locale()));
        String wxLine = "", temp = "", words = "";
        JSONObject wx = b.weather();
        if (wx != null) {
            try {
                JSONObject cur = wx.getJSONObject("current");
                temp = BoardView.deg(cur.getDouble("temperature_2m"));
                words = BoardView.wxWords(cur.getInt("weather_code"));
                wxLine = temp + "  " + words;
            } catch (Exception ignored) {
            }
        }
        String week = I18n.f("week_n", now.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
        String date = b.dateLong(now);
        if (!port) {
            float ts = 100 * f, base = 14 * f + ts * 0.74f, amS = 24 * f;
            float amW = am.isEmpty() ? 0 : k.width(am, amS, 600) + 6 * f;
            float tw = k.text(time, W - pad - amW + 3, base, ts, 300, Ink.INK, 1, false, -0.03f);
            if (!am.isEmpty()) k.text(am, W - pad - amW + 6 * f, base, amS, 600, Ink.INK, -1);
            if (!wxLine.isEmpty()) k.text(wxLine, W - pad, 134 * f, 17 * f, 500, Ink.MID, 1);
            float avail = W - pad * 2 - tw - amW - 30 * f, size = 58 * f;
            while (size > 28 * f && k.width(date, size, 800) > avail) size -= 2;
            k.text(k.fit(date, size, 800, avail), pad, 76 * f, size, 800, Ink.INK, -1, false, -0.01f);
            float x = pad + 2 + k.text(week, pad + 2, 116 * f, 17 * f, 500, Ink.MID, -1);
            legend(x, 116 * f, f, W - pad - x - 260 * f);
        } else {
            float ts = 116 * f, base = 14 * f + ts * 0.74f, amS = 26 * f;
            float tw = k.text(time, pad - 4 * f, base, ts, 300, Ink.INK, -1, false, -0.03f);
            if (!am.isEmpty()) k.text(am, pad - 4 * f + tw + 8 * f, base, amS, 600, Ink.INK, -1);
            if (!temp.isEmpty()) {
                k.text(temp, W - pad, 92 * f, 44 * f, 300, Ink.INK, 1);
                k.text(k.fit(words, 17 * f, 500, W * 0.4f), W - pad, 122 * f, 17 * f, 500, Ink.MID, 1);
            }
            k.text(week, W - pad, (temp.isEmpty() ? 92 : 144) * f, 17 * f, 500, Ink.MID, 1);
            k.text(k.fit(date, 34 * f, 800, W - pad * 2), pad, 178 * f, 34 * f, 800, Ink.INK, -1);
            legend(pad - 18 * f, 212 * f, f, W - pad * 2);
        }
    }

    /** Each calendar's mark and name, when there's more than one. */
    private void legend(float x, float base, float f, float max) {
        if (cals.size() < 2) return;
        float sz = 13 * f, end = x + max;
        x += 18 * f;
        for (Calendars.Cal c : cals) {
            float nw = k.width(c.name, 15 * f, 500);
            if (x + sz + 6 * f + nw > end) break;
            k.mark(c.mark, x, base - sz + 1, sz);
            x += sz + 6 * f;
            x += k.text(c.name, x, base, 15 * f, 500, Ink.MID, -1) + 16 * f;
        }
    }

    // ---------------------------------------------------------------- the black "next" card
    private void nextCard(float x, float y, float w, float h, float f, boolean wide) {
        k.rect(x, y, w, h, 18 * f, Ink.INK);
        float px = 24 * f, py = (wide ? 16 : 20) * f;
        Next nx = next();
        if (nx.ev == null) {
            float cy = y + Math.max(py, (h - 13 * f - 14 * f - 56 * f) / 2) + 13 * f;
            k.text(I18n.t("up_next").toUpperCase(I18n.locale()), x + px, cy, 15 * f, 700, Color.WHITE, -1, false, 0.12f);
            k.para(I18n.t("nothing_soon"), x + px, cy + 14 * f, w - px * 2, 28 * f, 700, Color.WHITE, 2, 1.1f, false);
            return;
        }
        float tw = wide && !nx.then.isEmpty() ? w * 0.6f : w - px * 2;
        float ts = 42 * f;
        while (ts > 26 * f && k.width(nx.ev.title, ts, 800) > tw) ts -= 2;
        // the words sit in the middle of the card when it is taller than they need
        boolean thenLine = !wide && !nx.then.isEmpty();
        float need = 13 * f + 8 * f + ts * 0.8f + 30 * f + (thenLine ? 28 * f : 0) + 6 * f;
        float top = y + Math.max(py, (h - need) / 2);
        float cy = top + 13 * f;
        k.text(k.fit(nx.cap.toUpperCase(I18n.locale()), 15 * f, 700, tw), x + px, cy, 15 * f, 700, Color.WHITE, -1, false, 0.12f);
        float ty = cy + 8 * f + ts * 0.8f;
        k.text(k.fit(nx.ev.title, ts, 800, tw), x + px, ty, ts, 800, Color.WHITE, -1);
        String detail = detail(nx);
        float dy = ty + 30 * f;
        k.text(k.fit(detail, 20 * f, 500, tw), x + px, dy, 20 * f, 500, Color.WHITE, -1);
        if (nx.then.isEmpty()) return;
        if (!wide) {
            StringBuilder s = new StringBuilder();
            for (Calendars.Ev e : nx.then) s.append(s.length() == 0 ? "" : " · ").append(I18n.f("at_time", e.title, b.hm(e.start)));
            k.text(k.fit(I18n.f("then", s.toString()), 16 * f, 500, tw), x + px, Math.min(dy + 28 * f, y + h - 16 * f), 16 * f, 500, 0xFFBBBBBB, -1);
        } else {
            float rx = x + w - px, ry = top + 15 * f, cw = w - tw - px * 3;
            k.text(I18n.t("then_word"), rx, ry, 18 * f, 500, 0xFFCCCCCC, 1);
            for (Calendars.Ev e : nx.then) {
                ry += 27 * f;
                float t = k.text(b.hm(e.start), rx, ry, 18 * f, 700, Color.WHITE, 1);
                k.text(k.fit(e.title, 18 * f, 500, cw - t - 8 * f), rx - t - 8 * f, ry, 18 * f, 500, 0xFFCCCCCC, 1);
            }
        }
    }

    // ---------------------------------------------------------------- today, hour by hour
    private void timeline(float x, float y, float w, float h, float f) {
        k.frame(x, y, w, h, 18 * f, 2, Ink.INK);
        ZoneId z = b.zone();
        LocalDate today = LocalDate.now(z);
        long now = System.currentTimeMillis();
        List<Calendars.Ev> timed = new ArrayList<>(), allDay = new ArrayList<>();
        for (Calendars.Ev e : evs) {
            if (!e.on(today, z)) continue;
            if (e.allDay) allDay.add(e);
            else timed.add(e);
        }
        k.text(I18n.t("today"), x + 18 * f, y + 30 * f, 21 * f, 800, Ink.INK, -1);
        int left = 0;
        for (Calendars.Ev e : timed) if (e.end > now || e.start > now) left++;
        int total = timed.size() + allDay.size();
        String sum = total == 0 ? I18n.t("nothing_today") : I18n.events(total) + (left > 0 && left < timed.size() ? " · " + I18n.f("left_today", left) : "");
        k.text(k.fit(sum, 15 * f, 500, w * 0.6f), x + w - 18 * f, y + 30 * f, 15 * f, 500, Ink.MID, 1);
        float top = y + 50 * f;
        if (!allDay.isEmpty()) {
            float ax = x + 18 * f, base = y + 58 * f, end = x + w - 18 * f;
            for (Calendars.Ev e : allDay) {
                float sz = 12 * f;
                if (ax + sz + 40 * f > end) break;
                k.mark(e.mark, ax, base - sz + 1, sz);
                ax += sz + 6 * f;
                ax += k.text(k.fit(e.title, 15 * f, 600, end - ax), ax, base, 15 * f, 600, Ink.INK, -1) + 14 * f;
            }
            top += 22 * f;
        }
        int h0 = 8, h1 = 21;
        for (Calendars.Ev e : timed) {
            ZonedDateTime s = Instant.ofEpochMilli(Math.max(e.start, today.atStartOfDay(z).toInstant().toEpochMilli())).atZone(z);
            ZonedDateTime en = Instant.ofEpochMilli(Math.min(e.end, today.plusDays(1).atStartOfDay(z).toInstant().toEpochMilli())).atZone(z);
            h0 = Math.min(h0, s.getHour());
            int eh = en.toLocalDate().isAfter(today) ? 24 : en.getHour() + (en.getMinute() > 0 ? 1 : 0);
            h1 = Math.max(h1, Math.min(24, eh));
        }
        float bot = y + h - 16 * f, ph = (bot - top) / (h1 - h0), gx = x + 48 * f, gr = x + w - 16 * f;
        int every = ph < 18 * f ? 2 : 1;
        for (int hr = h0; hr <= h1; hr++) {
            float yy = top + (hr - h0) * ph;
            if ((hr - h0) % every == 0) k.text(String.format(I18n.locale(), "%02d", hr % 24), x + 14 * f, yy + 5 * f, 14 * f, 600, 0xFF666666, -1);
            k.hline(gx, gr, yy, 1, 0xFFD4D4D4);
        }
        long day0 = today.atStartOfDay(z).toInstant().toEpochMilli();
        // side by side where events overlap
        List<float[]> placed = new ArrayList<>();   // {start, end, column, group}
        List<List<Integer>> groups = new ArrayList<>();
        float groupEnd = -1;
        for (int i = 0; i < timed.size(); i++) {
            Calendars.Ev e = timed.get(i);
            float a = Math.max(h0, (e.start - day0) / 3600000f), bb = Math.min(h1, (e.end - day0) / 3600000f);
            bb = Math.max(bb, a + 30 * f / ph);
            if (bb > h1) { a = Math.max(h0, a - (bb - h1)); bb = h1; }   // keep a short late event inside the frame
            if (a >= groupEnd) groups.add(new ArrayList<>());
            groups.get(groups.size() - 1).add(i);
            groupEnd = Math.max(groupEnd, bb);
            placed.add(new float[]{a, bb, 0, groups.size() - 1});
        }
        for (List<Integer> g : groups) {
            List<Float> colEnd = new ArrayList<>();
            for (int i : g) {
                float[] p = placed.get(i);
                int c = 0;
                while (c < colEnd.size() && colEnd.get(c) > p[0]) c++;
                if (c == colEnd.size()) colEnd.add(p[1]);
                else colEnd.set(c, p[1]);
                p[2] = c;
            }
            for (int i : g) placed.get(i)[3] = colEnd.size();   // reuse: how many columns in this group
        }
        Calendars.Ev upcoming = null;
        for (Calendars.Ev e : timed) if (e.start > now || e.end > now) { upcoming = e; break; }
        float bx0 = gx + 10 * f, bw0 = gr - 10 * f - bx0;
        for (int i = 0; i < timed.size(); i++) {
            Calendars.Ev e = timed.get(i);
            float[] p = placed.get(i);
            float cw = bw0 / p[3], bx = bx0 + cw * p[2] + (p[2] > 0 ? 3 * f : 0), bwid = cw - (p[3] > 1 ? 3 * f : 0);
            float by = top + (p[0] - h0) * ph + 1, bh = (p[1] - p[0]) * ph - 2;
            block(e, bx, by, bwid, bh, f, e.end <= now, e == upcoming);
        }
        float nowH = (now - day0) / 3600000f;
        if (nowH >= h0 && nowH <= h1) {
            float ny = top + (nowH - h0) * ph;
            k.circle(gx, ny, 6 * f, Ink.INK);
            k.hline(gx, gr, ny - 1.5f, 3, Ink.INK);
        }
    }

    private void block(Calendars.Ev e, float x, float y, float w, float h, float f, boolean past, boolean next) {
        float r = 9 * f;
        int text = past ? Ink.SOFT : Ink.INK;
        if (e.mark == 0) k.rect(x, y, w, h, r, past ? 0xFFE6E6E6 : 0xFFCFCFCF);
        else if (e.mark == 1) {
            k.rect(x, y, w, h, r, Color.WHITE);
            k.frame(x, y, w, h, r, 2, past ? 0xFFBBBBBB : Ink.INK);
        } else {
            k.stripes(x, y, w, h, r, Color.WHITE, past ? 0xFFEEEEEE : 0xFFDDDDDD, 12 * f, 5 * f);
            k.frame(x, y, w, h, r, 1.5f, past ? 0xFFCCCCCC : 0xFF888888);
        }
        if (next) k.frame(x - 3, y - 3, w + 6, h + 6, r + 3, 3, Ink.INK);
        float ts = 17 * f, base = y + Math.min(h / 2 + ts * 0.36f, 4 * f + ts);
        String tm = b.hm(e.start) + "–" + b.hm(e.end);
        float tw = k.text(k.fit(e.title, ts, 700, w - 24 * f), x + 12 * f, base, ts, 700, text, -1);
        if (x + 12 * f + tw + 10 * f + k.width(tm, 15 * f, 500) < x + w - 8 * f)
            k.text(tm, x + 12 * f + tw + 10 * f, base, 15 * f, 500, past ? Ink.SOFT : Ink.MID, -1);
    }

    // ---------------------------------------------------------------- the coming days
    private void coming(float x, float y, float w, float h, float f) {
        k.frame(x, y, w, h, 18 * f, 2, Ink.INK);
        float px = 18 * f;
        k.text(I18n.t("coming_up"), x + px, y + 30 * f, 21 * f, 800, Ink.INK, -1);
        ZoneId z = b.zone();
        LocalDate today = LocalDate.now(z);
        List<String[]> hols = b.holidays();
        List<LocalDate> days = new ArrayList<>();
        List<List<Object>> items = new ArrayList<>();
        for (int i = 1; i <= Calendars.DAYS_AHEAD && days.size() < 5; i++) {
            LocalDate d = today.plusDays(i);
            List<Object> it = new ArrayList<>();
            for (Calendars.Ev e : evs) if (e.allDay && e.day.equals(d)) it.add(e);
            for (Calendars.Ev e : evs) if (!e.allDay && e.startDay(z).equals(d)) it.add(e);
            for (String[] hd : hols) if (hd[0].equals(d.toString())) it.add(hd[1]);
            if (it.isEmpty()) continue;
            days.add(d);
            items.add(it);
        }
        float top = y + 44 * f, avail = y + h - 8 * f - top, rowH = 26 * f, minDay = 50 * f;
        if (days.isEmpty()) {
            k.para(I18n.t("nothing_soon"), x + px, top + 20 * f, w - px * 2, 18 * f, 500, Ink.MID, 3, 1.3f, false);
            return;
        }
        List<Float> hs = new ArrayList<>();
        float used = 0;
        for (List<Object> it : items) {
            int rows = Math.min(it.size(), 4);
            float dh = Math.max(minDay, rows * rowH + 12 * f);
            if (used + dh > avail && !hs.isEmpty()) break;
            hs.add(dh);
            used += dh;
        }
        float extra = Math.min(30 * f, (avail - used) / hs.size()), dy = top + extra / 2;
        float nx = x + px, ex = x + w - px, cx0 = nx + 58 * f;
        for (int i = 0; i < hs.size(); i++) {
            LocalDate d = days.get(i);
            float dh = hs.get(i) + extra;
            if (i > 0) k.hline(nx, ex, dy - extra / 2, 1.5f, 0xFFCCCCCC);
            k.text(String.valueOf(d.getDayOfMonth()), nx, dy + 28 * f, 28 * f, 800, Ink.INK, -1);
            k.text(d.getDayOfWeek().getDisplayName(TextStyle.SHORT, I18n.locale()), nx, dy + 44 * f, 12 * f, 600, 0xFF555555, -1);
            float ry = dy + 23 * f;
            List<Object> it = items.get(i);
            int shown = 0;
            for (Object o : it) {
                if (shown == 4) break;
                if (shown == 3 && it.size() > 4) {
                    k.text(I18n.f("n_more", it.size() - 3), cx0, ry, 16 * f, 600, Ink.MID, -1);
                    break;
                }
                float right = ex;
                if (o instanceof String) {
                    right -= pill(I18n.t("holiday"), ex, ry, f, false) + 8 * f;
                    k.text(k.fit((String) o, 18 * f, 500, right - cx0), cx0, ry, 18 * f, 500, 0xFF555555, -1);
                } else {
                    Calendars.Ev e = (Calendars.Ev) o;
                    if (e.allDay) right -= pill(I18n.t("all_day"), ex, ry, f, true) + 8 * f;
                    else right -= k.text(b.hm(e.start), ex, ry, 18 * f, 800, Ink.INK, 1) + 8 * f;
                    float sz = 13 * f;
                    k.mark(e.mark, cx0, ry - sz + 1, sz);
                    String t = e.multiDay() ? e.title + ", " + span(e) : e.title;
                    k.text(k.fit(t, 18 * f, 500, right - cx0 - sz - 10 * f), cx0 + sz + 10 * f, ry, 18 * f, 500, Ink.INK, -1);
                }
                ry += rowH;
                shown++;
            }
            dy += dh;
        }
    }

    /** A small rounded label, right-aligned at x; returns its width. */
    private float pill(String s, float right, float base, float f, boolean filled) {
        float ts = 14 * f, pw = k.width(s, ts, 700) + 20 * f, ph = 22 * f, top = base - ts * 0.78f - 4 * f;
        if (filled) k.rect(right - pw, top, pw, ph, ph / 2, Ink.INK);
        else k.frame(right - pw, top, pw, ph, ph / 2, 2, Ink.INK);
        k.text(s, right - pw / 2, top + ph / 2 + ts * 0.36f, ts, 700, filled ? Color.WHITE : Ink.INK, 0);
        return pw;
    }

    // ---------------------------------------------------------------- four weeks
    private void weeks(float x, float y, float w, float h, float f) {
        k.rect(x, y, w, h, 18 * f, Ink.TILE);
        ZoneId z = b.zone();
        LocalDate today = LocalDate.now(z);
        DayOfWeek first = WeekFields.of(b.weekLocale()).getFirstDayOfWeek();
        LocalDate start = today.with(TemporalAdjusters.previousOrSame(first));
        float px = 18 * f;
        k.text(I18n.t("four_weeks"), x + px, y + 30 * f, 21 * f, 800, Ink.INK, -1);
        k.text(String.valueOf(today.getYear()), x + w - px, y + 30 * f, 16 * f, 500, Ink.MID, 1);
        float cw = (w - px * 2) / 7, hy = y + 54 * f;
        for (int i = 0; i < 7; i++)
            k.text(first.plus(i).getDisplayName(TextStyle.NARROW, I18n.locale()), x + px + cw * i + cw / 2, hy, 13 * f, 700, 0xFF444444, 0);
        grid(x + px, hy + 8 * f, cw, (y + h - 8 * f - hy - 8 * f) / 4, 4, start, today, f, 20 * f, true);
    }

    /** Day numbers with today ringed, then each day's marks. */
    void grid(float gx, float gy, float cw, float rh, int rows, LocalDate start, LocalDate today, float f, float ds, boolean monthNames) {
        for (int i = 0; i < rows * 7; i++) {
            LocalDate d = start.plusDays(i);
            float cx = gx + cw * (i % 7) + cw / 2, cy = gy + rh * (i / 7) + rh * 0.42f + ds * 0.36f;
            boolean isToday = d.equals(today), past = d.isBefore(today);
            String label = monthNames && d.getDayOfMonth() == 1 && i > 0 ? d.getMonth().getDisplayName(TextStyle.SHORT, I18n.locale()) : String.valueOf(d.getDayOfMonth());
            if (isToday) {
                k.circle(cx, cy - ds * 0.36f, Math.min(rh * 0.42f, Math.min(cw * 0.42f, ds * 0.85f)), Ink.INK);
                k.text(label, cx, cy, ds, 800, Color.WHITE, 0);
            } else {
                k.text(label, cx, cy, label.length() > 2 ? ds * 0.8f : ds, label.length() > 2 ? 700 : 500, past ? Ink.SOFT : Ink.INK, 0);
                dayMarks(d, cx, cy + 9 * f, cw, f, past);
            }
        }
    }

    private Set<LocalDate> holSet;
    private String holDay = "";

    /** Under a day: a bar for a trip of several days, else up to three dots for events and a ring for a public holiday. */
    void dayMarks(LocalDate d, float cx, float my, float cw, float f, boolean past) {
        ZoneId z = b.zone();
        String key = LocalDate.now(z).toString();
        if (holSet == null || !key.equals(holDay)) {
            holSet = new HashSet<>();
            for (String[] hd : b.holidays()) holSet.add(LocalDate.parse(hd[0]));
            holDay = key;
        }
        int ink = past ? Ink.SOFT : Ink.INK;
        for (Calendars.Ev e : evs) {
            if (!e.multiDay() || !e.on(d, z)) continue;
            float l = d.equals(e.day) ? cx - cw * 0.22f : cx - cw / 2, r = d.equals(e.dayEnd.minusDays(1)) ? cx + cw * 0.22f : cx + cw / 2;
            k.rect(l, my - 1, r - l, 5 * f, 2.5f * f, ink);
            return;
        }
        int count = 0;
        for (Calendars.Ev e : evs) if (!e.multiDay() && e.on(d, z)) count++;
        if (holSet.contains(d)) {
            k.ring(cx - (count > 0 ? 7 * f : 0), my + 1.5f * f, 3.2f * f, 1.5f, ink);
            if (count > 0) k.circle(cx + 7 * f, my + 1.5f * f, 3 * f, ink);
            return;
        }
        count = Math.min(count, 3);
        for (int j = 0; j < count; j++) k.circle(cx + (j - (count - 1) / 2f) * 10 * f, my + 1.5f * f, 3 * f, ink);
    }

    void dropHolidays() {
        holSet = null;
    }

    // ---------------------------------------------------------------- the Today page's black card
    float upNextCard(float x, float y, float w, float h, boolean n) {
        k.rect(x, y, w, h, n ? 14 : 18, Ink.INK);
        float px = n ? 14 : 20, tw = w - px * 2, yy = y + (n ? 22 : 30);
        Next nx = next();
        String cap = nx.ev == null ? I18n.t("up_next") : nx.cap;
        k.text(k.fit(cap.toUpperCase(I18n.locale()), n ? 11 : 13, 700, tw), x + px, yy, n ? 11 : 13, 700, Color.WHITE, -1, false, 0.12f);
        if (nx.ev == null) {
            k.para(I18n.t("nothing_soon"), x + px, yy + (n ? 10 : 14), tw, n ? 18 : 24, 700, Color.WHITE, 3, 1.15f, false);
            return h;
        }
        List<Calendars.Ev> rows = new ArrayList<>();
        rows.add(nx.ev);
        rows.addAll(nx.then);
        if (rows.size() < 3) {   // fill up with what's still to come: the rest of today, then the next days
            ZoneId z = b.zone();
            LocalDate today = LocalDate.now(z);
            long now = System.currentTimeMillis();
            for (Calendars.Ev e : evs) {
                if (rows.size() >= 3) break;
                boolean ahead = e.allDay ? e.startDay(z).isAfter(today) : e.start > now;
                if (rows.contains(e) || !ahead || startMs(e, z) < startMs(nx.ev, z)) continue;
                rows.add(e);
            }
        }
        // the first event gets the full width (its day and time are in the caption and the line under it),
        // two lines if the card has room; the others follow one line each
        float big = n ? 22 : 28, small = n ? 15 : 20, rowH = n ? 22 : 28, lineH = big * 1.2f, detailH = small * 1.3f;
        float top = yy + (n ? 8 : 12), bottom = y + h - (n ? 10 : 14);
        int more = rows.size() - 1;
        while (more > 0 && bottom - top - lineH - detailH - more * rowH < 0) more--;
        int lines = bottom - top - detailH - more * rowH >= lineH * 2 ? 2 : 1;
        Calendars.Ev first = rows.get(0);
        float th = k.para(first.title, x + px, top, tw, big, 800, Color.WHITE, lines, 1.05f, false);
        String detail = detail(nx);
        yy = top + th + small * 0.95f;
        k.text(k.fit(detail, small, 500, tw), x + px, yy, small, 500, 0xFFCCCCCC, -1);
        LocalDate today = LocalDate.now(b.zone());
        for (int i = 1; i <= more; i++) {
            Calendars.Ev e = rows.get(i);
            yy += rowH;
            LocalDate sd = e.startDay(b.zone());
            String when = e.allDay ? I18n.t("all_day") : b.hm(e.start);
            if (!sd.equals(today)) when = dayWord(sd, today) + (e.allDay ? "" : " " + b.hm(e.start));
            float ww = k.text(when, x + w - px, yy, small, 700, Color.WHITE, 1);
            k.text(k.fit(e.title, small, 500, tw - ww - 12), x + px, yy, small, 500, 0xFFCCCCCC, -1);
        }
        return h;
    }
}
